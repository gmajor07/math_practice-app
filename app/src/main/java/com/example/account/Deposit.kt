package com.example.account

import com.google.firebase.Timestamp

data class Deposit(val amount: Double?, val timestamp: Timestamp?, val paymentMethod: String?)
