package com.exam.badwalletapi.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PAYMENT")
public class PaymentTransaction extends Transaction {
}
