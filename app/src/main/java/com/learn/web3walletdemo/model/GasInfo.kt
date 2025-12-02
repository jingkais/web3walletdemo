package com.learn.web3walletdemo.model

import java.math.BigInteger

data class GasInfo(
    val slow: BigInteger,
    val average: BigInteger,
    val fast: BigInteger,
    val baseFee: BigInteger
)