package com.exam.badwalletapi.service.impl;

import com.exam.badwalletapi.dto.BalanceResponse;
import com.exam.badwalletapi.dto.CreateFacturesProxyRequest;
import com.exam.badwalletapi.dto.CreateWalletRequest;
import com.exam.badwalletapi.dto.DepositRequest;
import com.exam.badwalletapi.dto.PaymentRequest;
import com.exam.badwalletapi.dto.PayFacturesRequest;
import com.exam.badwalletapi.dto.TransferRequest;
import com.exam.badwalletapi.dto.WalletResponse;
import com.exam.badwalletapi.dto.WithdrawRequest;
import com.exam.badwalletapi.entity.Transaction;
import com.exam.badwalletapi.entity.Wallet;
import com.exam.badwalletapi.exception.InsufficientBalanceException;
import com.exam.badwalletapi.exception.WalletNotFoundException;
import com.exam.badwalletapi.factory.DepositStrategyFactory;
import com.exam.badwalletapi.factory.TransactionFactory;
import com.exam.badwalletapi.mapper.WalletMapper;
import com.exam.badwalletapi.proxy.PaymentProxy;
import com.exam.badwalletapi.repository.TransactionRepository;
import com.exam.badwalletapi.repository.WalletRepository;
import com.exam.badwalletapi.service.PaymentService;
import com.exam.badwalletapi.service.WalletService;
import com.exam.badwalletapi.util.MoneyUtils;
import feign.FeignException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final WalletMapper walletMapper;
    private final DepositStrategyFactory depositStrategyFactory;
    private final TransactionFactory transactionFactory;
    private final PaymentProxy paymentProxy;
    private final PaymentService paymentService;

    @Override
    @Transactional
    public WalletResponse createWallet(CreateWalletRequest request) {
        if (walletRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new IllegalArgumentException("Ce numero de telephone existe deja");
        }
        if (walletRepository.existsByCode(request.code())) {
            throw new IllegalArgumentException("Ce code wallet existe deja");
        }

        Wallet wallet = Wallet.builder()
                .phoneNumber(request.phoneNumber())
                .email(request.email())
                .balance(MoneyUtils.normalize(request.initialBalance()))
                .code(request.code())
                .currency(request.currency())
                .createdAt(LocalDateTime.now())
                .build();
        Wallet savedWallet = walletRepository.save(wallet);
        seedFacturesIfPaymentServiceIsAvailable(savedWallet.getCode());
        return walletMapper.toResponse(savedWallet);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WalletResponse> getWallets(Pageable pageable) {
        return walletRepository.findAll(pageable).map(walletMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletByPhoneNumber(String phoneNumber) {
        return walletMapper.toResponse(findByPhone(phoneNumber));
    }

    @Override
    @Transactional(readOnly = true)
    public BalanceResponse getBalance(String phoneNumber) {
        return new BalanceResponse(findByPhone(phoneNumber).getBalance());
    }

    @Override
    @Transactional
    public WalletResponse deposit(Long walletId, DepositRequest request) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet introuvable avec id: " + walletId));
        Transaction transaction = depositStrategyFactory.getStrategy(request.paymentMethod())
                .deposit(wallet, MoneyUtils.normalize(request.amount()));
        walletRepository.save(wallet);
        transactionRepository.save(transaction);
        return walletMapper.toResponse(wallet);
    }

    @Override
    @Transactional
    public WalletResponse withdraw(WithdrawRequest request) {
        Wallet wallet = findByPhone(request.phoneNumber());
        BigDecimal amount = MoneyUtils.normalize(request.amount());
        BigDecimal fee = MoneyUtils.feeOnePercentMaxFiveThousand(amount);
        BigDecimal total = amount.add(fee);
        ensureSufficientBalance(wallet, total);

        wallet.setBalance(wallet.getBalance().subtract(total));
        Transaction transaction = transactionFactory.createWithdrawTransaction(
                wallet,
                total,
                "Retrait " + amount + " avec frais " + fee
        );
        walletRepository.save(wallet);
        transactionRepository.save(transaction);
        return walletMapper.toResponse(wallet);
    }

    @Override
    @Transactional
    public void transfer(TransferRequest request) {
        Wallet sender = findByPhone(request.senderPhone());
        Wallet receiver = findByPhone(request.receiverPhone());
        BigDecimal amount = MoneyUtils.normalize(request.amount());
        ensureSufficientBalance(sender, amount);

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));
        Transaction debit = transactionFactory.createTransferTransaction(sender, amount, "Transfert envoye vers " + receiver.getPhoneNumber());
        Transaction credit = transactionFactory.createTransferTransaction(receiver, amount, "Transfert recu de " + sender.getPhoneNumber());

        walletRepository.saveAll(List.of(sender, receiver));
        transactionRepository.saveAll(List.of(debit, credit));
    }

    @Override
    @Transactional
    public WalletResponse pay(PaymentRequest request) {
        return paymentService.pay(request);
    }

    @Override
    @Transactional
    public WalletResponse payFactures(PayFacturesRequest request) {
        return paymentService.payFactures(request);
    }

    @Override
    @Transactional
    public Page<WalletResponse> seed(int numWallets, int eventsPerWallet) {
        List<WalletResponse> responses = new ArrayList<>();
        for (int i = 1; i <= numWallets; i++) {
            String phone = "+221770000" + String.format("%03d", i);
            String code = "WLT-" + String.format("%04d", i);
            if (!walletRepository.existsByPhoneNumber(phone) && !walletRepository.existsByCode(code)) {
                WalletResponse created = createWallet(new CreateWalletRequest(
                        phone,
                        "client" + i + "@gmail.com",
                        BigDecimal.valueOf(25000L + (i * 1000L)),
                        code,
                        "XOF"
                ));
                Wallet wallet = findByPhone(created.phoneNumber());
                for (int event = 0; event < eventsPerWallet; event++) {
                    Transaction transaction = transactionFactory.createDepositTransaction(
                            wallet,
                            BigDecimal.valueOf(1000L + event),
                            "Transaction seed " + (event + 1)
                    );
                    wallet.setBalance(wallet.getBalance().add(transaction.getAmount()));
                    transactionRepository.save(transaction);
                }
                walletRepository.save(wallet);
                responses.add(walletMapper.toResponse(wallet));
            }
        }
        return new PageImpl<>(responses);
    }

    private Wallet findByPhone(String phoneNumber) {
        return walletRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new WalletNotFoundException("Wallet introuvable: " + phoneNumber));
    }

    private void ensureSufficientBalance(Wallet wallet, BigDecimal amount) {
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Solde insuffisant");
        }
    }

    private void seedFacturesIfPaymentServiceIsAvailable(String walletCode) {
        try {
            paymentProxy.seedFactures(new CreateFacturesProxyRequest(walletCode, 3));
        } catch (FeignException exception) {
            // Le wallet reste creable meme si payment-service n'est pas encore demarre.
        }
    }
}
