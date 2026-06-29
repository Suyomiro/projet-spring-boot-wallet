package com.exam.badwalletapi.controller;

import com.exam.badwalletapi.dto.BalanceResponse;
import com.exam.badwalletapi.dto.CreateWalletRequest;
import com.exam.badwalletapi.dto.DepositRequest;
import com.exam.badwalletapi.dto.PaymentRequest;
import com.exam.badwalletapi.dto.PayFacturesRequest;
import com.exam.badwalletapi.dto.TransactionResponse;
import com.exam.badwalletapi.dto.TransferRequest;
import com.exam.badwalletapi.dto.WalletResponse;
import com.exam.badwalletapi.dto.WithdrawRequest;
import com.exam.badwalletapi.service.TransactionService;
import com.exam.badwalletapi.service.WalletService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;
    private final TransactionService transactionService;

    @PostMapping
    public WalletResponse create(@Valid @RequestBody CreateWalletRequest request) {
        return walletService.createWallet(request);
    }

    @GetMapping
    public Page<WalletResponse> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return walletService.getWallets(PageRequest.of(page, size));
    }

    @GetMapping("/{phoneNumber}")
    public WalletResponse get(@PathVariable String phoneNumber) {
        return walletService.getWalletByPhoneNumber(phoneNumber);
    }

    @GetMapping("/{phoneNumber}/balance")
    public BalanceResponse balance(@PathVariable String phoneNumber) {
        return walletService.getBalance(phoneNumber);
    }

    @PostMapping("/{id}/deposit")
    public WalletResponse deposit(@PathVariable Long id, @Valid @RequestBody DepositRequest request) {
        return walletService.deposit(id, request);
    }

    @PostMapping("/withdraw")
    public WalletResponse withdraw(@Valid @RequestBody WithdrawRequest request) {
        return walletService.withdraw(request);
    }

    @PostMapping("/transfer")
    public void transfer(@Valid @RequestBody TransferRequest request) {
        walletService.transfer(request);
    }

    @PostMapping("/pay")
    public WalletResponse pay(@Valid @RequestBody PaymentRequest request) {
        return walletService.pay(request);
    }

    @PostMapping("/pay-factures")
    public WalletResponse payFactures(@Valid @RequestBody PayFacturesRequest request) {
        return walletService.payFactures(request);
    }

    @GetMapping("/{phone}/transactions")
    public List<TransactionResponse> history(@PathVariable String phone) {
        return transactionService.history(phone);
    }

    @PostMapping("/seed")
    public Page<WalletResponse> seed(@RequestParam int numWallets, @RequestParam int eventsPerWallet) {
        return walletService.seed(numWallets, eventsPerWallet);
    }
}
