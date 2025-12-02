package com.learn.web3walletdemo.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.math.BigInteger

@Parcelize
data class Transaction(
    val hash: String,
    val from: String,
    val to: String,
    val value: BigInteger,
    val gasPrice: BigInteger,
    val gasLimit: BigInteger,
    val nonce: BigInteger,
    val data: String = "",
    val status: TransactionStatus = TransactionStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis(),
    val blockNumber: BigInteger? = null
) : Parcelable

enum class TransactionStatus {
    PENDING, SUCCESS, FAILED
}