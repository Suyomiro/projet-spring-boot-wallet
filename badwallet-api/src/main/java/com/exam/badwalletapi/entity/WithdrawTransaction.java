package com.exam.badwalletapi.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("WITHDRAW")
public class WithdrawTransaction extends Transaction {
}
