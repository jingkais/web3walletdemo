package com.learn.web3walletdemo.model

/**
 * 网络信息数据类
 * @property name 网络名称
 * @property rpcUrl RPC节点URL
 * @property chainId 区块链网络ID
 * @property symbol 代币符号
 * @property explorerUrl 区块浏览器URL
 */
data class NetworkInfo(
    val name: String,
    val rpcUrl: String,
    val chainId: Long,
    val symbol: String,
    val explorerUrl: String
)