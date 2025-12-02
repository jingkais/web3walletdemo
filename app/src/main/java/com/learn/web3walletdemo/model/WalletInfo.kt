package com.learn.web3walletdemo.model

import org.web3j.crypto.WalletFile
/**
 * 钱包信息数据类
 * @property address 以太坊地址
 * @property mnemonic 助记词（可为空）
 * @property privateKey 私钥
 * @property walletFile 钱包文件（可为空）
 */
data class WalletInfo(
    val address: String,
    val mnemonic: String?,
    val privateKey: String,
    val walletFile: WalletFile?
)