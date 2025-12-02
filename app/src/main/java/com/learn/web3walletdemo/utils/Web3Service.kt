package com.learn.web3walletdemo.utils


import com.learn.web3walletdemo.model.NetworkInfo
import com.learn.web3walletdemo.model.WalletInfo
import com.learn.web3walletdemo.model.Web3Exception
import org.web3j.crypto.Credentials
import org.web3j.crypto.MnemonicUtils
import org.web3j.crypto.WalletFile
import org.web3j.protocol.Web3j
import org.web3j.protocol.core.DefaultBlockParameterName
import org.web3j.protocol.core.methods.response.EthGetBalance
import org.web3j.protocol.http.HttpService
import org.web3j.utils.Convert
import org.web3j.utils.Numeric
import java.math.BigDecimal
import java.math.BigInteger
import java.security.SecureRandom

class Web3Service {

    companion object {
        // 多个可靠的公共 RPC 节点（自动故障转移）
        private val SEPOLIA_NODES = listOf(
            "https://ethereum-sepolia-rpc.publicnode.com",  // 公共节点，无需API密钥
            "https://rpc.sepolia.org",                      // Sepolia官方RPC
            "https://sepolia.drpc.org",                     // 备用RPC节点
            "https://rpc2.sepolia.org"                      // 另一个备用节点
        )

        private val MAINNET_NODES = listOf(
            "https://eth.llamarpc.com",                     // 主网公共节点
            "https://rpc.ankr.com/eth",                     // Ankr提供的节点
            "https://ethereum.publicnode.com"               // 以太坊公共节点
        )

        // 区块链网络ID定义
        const val SEPOLIA_CHAIN_ID = 11155111L              // Sepolia测试网链ID
        const val MAINNET_CHAIN_ID = 1L                     // 以太坊主网链ID
    }

    // 当前使用的RPC节点URL
    private var currentRpcUrl = SEPOLIA_NODES[0]
    // Web3j实例，用于与以太坊节点通信
    private var web3j: Web3j = Web3j.build(HttpService(currentRpcUrl))
    // 当前连接的区块链网络ID
    private var currentChainId: Long = SEPOLIA_CHAIN_ID
    // 标识当前是否连接主网
    private var isMainnet: Boolean = false

    /**
     * 创建新钱包 - 生成新的以太坊钱包地址和私钥
     * @return WalletInfo 包含地址、私钥等钱包信息
     */
    fun createNewWallet(): WalletInfo {
        return try {
            // 使用安全随机数生成器生成私钥
            val secureRandom = SecureRandom()
            val privateKeyBytes = ByteArray(32) // 256位私钥
            secureRandom.nextBytes(privateKeyBytes)

            // 将字节数组转换为十六进制字符串（去掉0x前缀）
            val privateKey = Numeric.toHexStringNoPrefix(privateKeyBytes)
            // 从私钥创建凭证对象，可以获取地址等信息
            val credentials = Credentials.create(privateKey)

            // 返回钱包信息对象
            WalletInfo(
                address = credentials.address,      // 以太坊地址
                mnemonic = null,                    // 新创建的钱包没有助记词
                privateKey = privateKey,            // 原始私钥
                walletFile = null                   // 不生成钱包文件
            )
        } catch (e: Exception) {
            // 如果标准方法失败，使用备用方法生成私钥
            val fallbackPrivateKey = generateFallbackPrivateKey()
            val credentials = Credentials.create(fallbackPrivateKey)

            WalletInfo(
                address = credentials.address,
                mnemonic = null,
                privateKey = fallbackPrivateKey,
                walletFile = null
            )
        }
    }

    /**
     * 通过助记词创建/导入钱包
     * @param mnemonic 助记词字符串
     * @param password 用于加密的钱包密码
     * @return WalletInfo 钱包信息
     */
    fun createWalletFromMnemonic(mnemonic: String, password: String): WalletInfo {
        return try {
            // 验证助记词格式
            val cleanedMnemonic = mnemonic.trim()
            if (cleanedMnemonic.isEmpty()) {
                throw Web3Exception("助记词不能为空")
            }

            // 分割助记词并验证长度
            val words = cleanedMnemonic.split("\\s+".toRegex())
            if (words.size !in listOf(12, 15, 18, 21, 24)) {
                throw Web3Exception("助记词应为12、15、18、21或24个单词")
            }

            // 使用 Web3j 从助记词生成种子（基于BIP39标准）
            val seed = MnemonicUtils.generateSeed(cleanedMnemonic, password)

            // 从种子生成确定性钱包（简化版本）
            // 注意：这是一个简化实现，实际应用中应该使用完整的 BIP44 路径
            val privateKey = generatePrivateKeyFromSeed(seed)
            val credentials = Credentials.create(privateKey)

            WalletInfo(
                address = credentials.address,
                mnemonic = cleanedMnemonic,     // 保存原始助记词
                privateKey = privateKey,        // 派生出的私钥
                walletFile = null
            )
        } catch (e: Exception) {
            throw Web3Exception("通过助记词创建钱包失败: ${e.message ?: "未知错误"}")
        }
    }

    /**
     * 从种子生成私钥（简化实现）
     * @param seed BIP39种子字节数组
     * @return 十六进制私钥字符串
     */
    private fun generatePrivateKeyFromSeed(seed: ByteArray): String {
        // 这是一个简化实现
        // 实际应用中应该使用完整的 HD 钱包派生路径（BIP44）
        val secureRandom = SecureRandom(seed)
        val privateKeyBytes = ByteArray(32)
        secureRandom.nextBytes(privateKeyBytes)
        return Numeric.toHexStringNoPrefix(privateKeyBytes)
    }

    /**
     * 导入私钥钱包
     * @param privateKey 原始私钥字符串
     * @return WalletInfo 钱包信息
     */
    fun importWalletFromPrivateKey(privateKey: String): WalletInfo {
        return try {
            var cleanKey = privateKey.trim()

            // 移除可能的0x前缀
            if (cleanKey.startsWith("0x")) {
                cleanKey = cleanKey.substring(2)
            }

            // 验证私钥长度（64个十六进制字符 = 32字节）
            if (cleanKey.length != 64) {
                throw Web3Exception("私钥必须是64个十六进制字符")
            }

            // 验证私钥只包含有效的十六进制字符
            if (!cleanKey.matches(Regex("[0-9a-fA-F]+"))) {
                throw Web3Exception("私钥包含无效字符")
            }

            // 从私钥创建凭证对象
            val credentials = Credentials.create(cleanKey)

            WalletInfo(
                address = credentials.address,
                mnemonic = null,
                privateKey = cleanKey,      // 使用清理后的私钥
                walletFile = null
            )
        } catch (e: Exception) {
            throw Web3Exception("导入钱包失败: ${e.message ?: "未知错误"}")
        }
    }

    /**
     * 备用私钥生成方法 - 当标准方法失败时使用
     * @return 随机生成的私钥字符串
     */
    private fun generateFallbackPrivateKey(): String {
        val random = java.util.Random()
        val sb = StringBuilder()
        val hexChars = "0123456789abcdef"
        // 生成64个十六进制字符（32字节）
        repeat(64) {
            sb.append(hexChars[random.nextInt(hexChars.length)])
        }
        return sb.toString()
    }

    /**
     * 查询余额 - 获取指定地址的ETH余额（单位：Wei）
     * @param address 要查询的以太坊地址
     * @return BigInteger 余额（Wei单位）
     */
    suspend fun getBalance(address: String): BigInteger {
        // 首先验证地址格式
        if (!isValidEthereumAddress(address)) {
            return BigInteger.ZERO
        }

        // 根据当前网络选择节点列表
        val nodes = if (isMainnet) MAINNET_NODES else SEPOLIA_NODES
        var lastException: Exception? = null

        // 尝试所有可用节点，实现故障转移
        for (node in nodes) {
            try {
                // 为每个节点创建新的Web3j实例
                val tempWeb3j = Web3j.build(HttpService(node))
                // 查询最新区块的余额
                val ethGetBalance: EthGetBalance = tempWeb3j.ethGetBalance(address, DefaultBlockParameterName.LATEST).send()

                // 如果成功，更新当前使用的节点
                currentRpcUrl = node
                web3j = tempWeb3j

                // 返回余额（单位：Wei）
                return ethGetBalance.balance
            } catch (e: Exception) {
                lastException = e
                // 继续尝试下一个节点
            }
        }

        // 所有节点都失败，记录错误并返回0
        println("所有RPC节点都失败，最后错误: ${lastException?.message}")
        return BigInteger.ZERO
    }

    /**
     * 获取格式化的余额 - 将Wei转换为ETH并格式化显示
     * @param address 以太坊地址
     * @return String 格式化后的余额字符串（如 "1.500000 ETH"）
     */
    suspend fun getFormattedBalance(address: String): String {
        return try {
            val balanceWei = getBalance(address)
            if (balanceWei == BigInteger.ZERO) {
                "0 ETH"
            } else {
                // 将Wei转换为ETH
                val balanceEth = Convert.fromWei(BigDecimal(balanceWei), Convert.Unit.ETHER)
                // 保留6位小数并格式化显示
                "${balanceEth.setScale(6, BigDecimal.ROUND_HALF_UP)} ETH"
            }
        } catch (e: Exception) {
            "0 ETH" // 发生错误时返回0
        }
    }

    /**
     * 获取美元估值 - 计算余额的美元价值（使用固定汇率）
     * @param address 以太坊地址
     * @return String 美元价值字符串（如 "$2700.00"）
     */
    suspend fun getBalanceInUSD(address: String): String {
        return try {
            val balanceWei = getBalance(address)
            if (balanceWei == BigInteger.ZERO) {
                "$0.00"
            } else {
                // 将Wei转换为ETH
                val balanceEth = Convert.fromWei(BigDecimal(balanceWei), Convert.Unit.ETHER)
                // 使用固定汇率计算美元价值（实际应用中应该使用实时汇率）
                val usdValue = balanceEth.toDouble() * 1800.0
                // 格式化美元金额
                "$${String.format("%.2f", usdValue)}"
            }
        } catch (e: Exception) {
            "$0.00" // 发生错误时返回$0.00
        }
    }

    /**
     * 验证以太坊地址格式
     * @param address 要验证的地址字符串
     * @return Boolean 是否为有效的以太坊地址格式
     */
    fun isValidEthereumAddress(address: String): Boolean {
        // 正则表达式验证：以0x开头，后跟40个十六进制字符
        return address.matches(Regex("^0x[a-fA-F0-9]{40}$"))
    }

    /**
     * 切换网络 - 在主网和测试网之间切换
     * @param useMainnet 是否切换到主网
     */
    fun switchNetwork(useMainnet: Boolean) {
        isMainnet = useMainnet
        currentChainId = if (useMainnet) MAINNET_CHAIN_ID else SEPOLIA_CHAIN_ID
        currentRpcUrl = if (useMainnet) MAINNET_NODES[0] else SEPOLIA_NODES[0]
        // 重新创建Web3j实例连接到新网络
        web3j = Web3j.build(HttpService(currentRpcUrl))
    }

    /**
     * 获取当前网络信息
     * @return NetworkInfo 包含网络名称、RPC URL、链ID等信息
     */
    fun getCurrentNetworkInfo(): NetworkInfo {
        return if (isMainnet) {
            NetworkInfo(
                name = "Ethereum Mainnet",          // 主网名称
                rpcUrl = currentRpcUrl,             // 当前RPC URL
                chainId = MAINNET_CHAIN_ID,         // 主网链ID
                symbol = "ETH",                     // 代币符号
                explorerUrl = "https://etherscan.io" // 区块浏览器URL
            )
        } else {
            NetworkInfo(
                name = "Sepolia Testnet",           // 测试网名称
                rpcUrl = currentRpcUrl,
                chainId = SEPOLIA_CHAIN_ID,         // 测试网链ID
                symbol = "ETH",
                explorerUrl = "https://sepolia.etherscan.io" // 测试网区块浏览器
            )
        }
    }

    /**
     * 测试网络连接 - 检查当前节点是否可用
     * @return Boolean 连接是否成功
     */
    suspend fun testNetworkConnection(): Boolean {
        return try {
            // 使用零地址进行简单的余额查询来测试连接
            val testAddress = "0x0000000000000000000000000000000000000000"
            web3j.ethGetBalance(testAddress, DefaultBlockParameterName.LATEST).send()
            true // 如果没有异常，说明连接成功
        } catch (e: Exception) {
            false // 发生异常，连接失败
        }
    }
}





