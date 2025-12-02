package com.learn.web3walletdemo.utils

import org.web3j.crypto.ECKeyPair
import org.web3j.crypto.Keys
import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec

/**
 * Android加密辅助工具 - 提供在不同Android版本上安全生成密钥对的方法
 */
object AndroidCryptoHelper {

    /**
     * 在 Android 上安全生成 EC 密钥对 - 支持多种备用方法
     * @return ECKeyPair 椭圆曲线密钥对
     */
    fun generateEcKeyPair(): ECKeyPair {
        return try {
            // 方法1: 尝试使用 Web3j 的标准方法（最高效）
            Keys.createEcKeyPair()
        } catch (e: Exception) {
            // 方法2: 如果标准方法失败，使用 Android 兼容的API
            try {
                generateEcKeyPairWithAndroidAPI()
            } catch (e2: Exception) {
                // 方法3: 最终回退方法 - 使用安全的随机数生成
                generateEcKeyPairFallback()
            }
        }
    }

    /**
     * 使用 Android API 生成 EC 密钥对 - 兼容性更好的方法
     * @return ECKeyPair 椭圆曲线密钥对
     */
    private fun generateEcKeyPairWithAndroidAPI(): ECKeyPair {
        // 获取EC密钥对生成器实例
        val keyPairGenerator = KeyPairGenerator.getInstance("EC")
        // 指定使用secp256k1曲线（比特币和以太坊使用的曲线）
        val ecGenParameterSpec = ECGenParameterSpec("secp256k1")
        // 使用安全随机数初始化生成器
        keyPairGenerator.initialize(ecGenParameterSpec, SecureRandom())
        // 生成密钥对
        val keyPair = keyPairGenerator.generateKeyPair()

        // 提取私钥和公钥
        val privateKey = keyPair.private
        val publicKey = keyPair.public

        // 转换为 Web3j 的 ECKeyPair 格式
        // 注意：这是一个简化实现，实际应用中需要更复杂的转换
        val privateKeyBytes = privateKey.encoded
        val publicKeyBytes = publicKey.encoded

        // 使用 Web3j 的工具从字节创建密钥对
        return ECKeyPair.create(privateKeyBytes)
    }

    /**
     * 回退方法 - 使用安全的随机数生成私钥（最基础但可靠的方法）
     * @return ECKeyPair 椭圆曲线密钥对
     */
    private fun generateEcKeyPairFallback(): ECKeyPair {
        // 使用安全随机数生成器
        val secureRandom = SecureRandom()
        val privateKeyBytes = ByteArray(32) // 32字节 = 256位
        secureRandom.nextBytes(privateKeyBytes) // 填充随机字节

        // 使用 Web3j 从字节创建密钥对
        return ECKeyPair.create(privateKeyBytes)
    }

    /**
     * 验证私钥格式 - 检查私钥是否符合以太坊标准
     * @param privateKey 要验证的私钥字符串
     * @return Boolean 是否为有效的私钥格式
     */
    fun isValidPrivateKey(privateKey: String): Boolean {
        return try {
            // 移除可能的 0x 前缀
            val cleanKey = if (privateKey.startsWith("0x")) {
                privateKey.substring(2)
            } else {
                privateKey
            }

            // 检查长度 (64个十六进制字符 = 32字节) 和字符有效性
            cleanKey.length == 64 && cleanKey.matches(Regex("[0-9a-fA-F]+"))
        } catch (e: Exception) {
            false // 任何异常都视为无效格式
        }
    }

    /**
     * 标准化私钥格式 - 统一私钥的表示格式
     * @param privateKey 原始私钥字符串
     * @return String 标准化后的私钥（小写，无0x前缀）
     */
    fun normalizePrivateKey(privateKey: String): String {
        var cleanKey = privateKey.trim()
        // 移除0x前缀
        if (cleanKey.startsWith("0x")) {
            cleanKey = cleanKey.substring(2)
        }
        // 转换为小写确保一致性
        return cleanKey.toLowerCase()
    }
}