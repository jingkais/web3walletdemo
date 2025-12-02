package com.learn.web3walletdemo.utils

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.annotation.RequiresApi
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * 安全管理器 - 处理敏感数据的加密存储和检索
 * 使用Android Keystore系统保护加密密钥
 */
class SecurityManager(private val context: Context) {

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"  // Android密钥库提供者
        private const val KEY_ALIAS = "Web3Wallet_Key"          // 密钥别名
        private const val SHARED_PREFS_NAME = "encrypted_web3_prefs" // 加密共享偏好名称
        private const val TRANSFORMATION = "AES/GCM/NoPadding"  // 加密算法和模式
        private const val IV_LENGTH = 12                        // 初始化向量长度（字节）
    }

    // Android密钥库实例
    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
        load(null) // 加载密钥库
    }

    // 主密钥，用于加密共享偏好设置
    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM) // 使用AES256-GCM加密方案
            .build()
    }

    // 加密的共享偏好设置实例
    private val encryptedPrefs by lazy {
        EncryptedSharedPreferences.create(
            context,
            SHARED_PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,    // 键加密方案
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM   // 值加密方案
        )
    }

    /**
     * 获取或创建加密密钥 - 使用Android Keystore保护密钥
     * @return SecretKey 加密密钥
     */
    @RequiresApi(Build.VERSION_CODES.M)
    private fun getOrCreateSecretKey(): SecretKey {
        // 检查密钥是否已存在
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            // 创建新的密钥生成器
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )

            // 配置密钥生成参数
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT // 密钥用途
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)       // 使用GCM分组模式
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE) // 无填充
                .setKeySize(256)                                   // 256位密钥
                .build()

            keyGenerator.init(keyGenParameterSpec)
            keyGenerator.generateKey() // 生成密钥
        }

        // 返回已存在的密钥
        return keyStore.getKey(KEY_ALIAS, null) as SecretKey
    }

    /**
     * 加密数据 - 使用AES-GCM加密算法
     * @param plaintext 要加密的明文
     * @return String Base64编码的加密数据
     */
    @RequiresApi(Build.VERSION_CODES.M)
    fun encryptData(plaintext: String): String {
        // 获取密码器实例
        val cipher = Cipher.getInstance(TRANSFORMATION)
        // 初始化为加密模式
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())

        val iv = cipher.iv // 获取初始化向量
        val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8)) // 执行加密

        // 组合IV和加密数据
        val combined = ByteArray(iv.size + encrypted.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)              // 复制IV到前面
        System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size) // 复制加密数据到后面

        // 返回Base64编码的字符串
        return Base64.encodeToString(combined, Base64.DEFAULT)
    }

    /**
     * 解密数据 - 使用AES-GCM解密算法
     * @param encryptedData Base64编码的加密数据
     * @return String 解密后的明文
     */
    @RequiresApi(Build.VERSION_CODES.M)
    fun decryptData(encryptedData: String): String {
        // 解码Base64字符串
        val combined = Base64.decode(encryptedData, Base64.DEFAULT)

        // 分离IV和加密数据
        val iv = ByteArray(IV_LENGTH)
        val encrypted = ByteArray(combined.size - IV_LENGTH)

        System.arraycopy(combined, 0, iv, 0, IV_LENGTH)            // 提取IV
        System.arraycopy(combined, IV_LENGTH, encrypted, 0, encrypted.size) // 提取加密数据

        // 获取密码器实例
        val cipher = Cipher.getInstance(TRANSFORMATION)
        // 配置GCM参数（128位认证标签）
        val spec = GCMParameterSpec(128, iv)
        // 初始化为解密模式
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), spec)

        // 执行解密
        val decrypted = cipher.doFinal(encrypted)
        return String(decrypted, Charsets.UTF_8)
    }

    /**
     * 安全存储字符串 - 使用加密的共享偏好设置
     * @param key 键
     * @param value 值
     */
    fun securePutString(key: String, value: String) {
        encryptedPrefs.edit().putString(key, value).apply()
    }

    /**
     * 安全获取字符串 - 从加密的共享偏好设置中读取
     * @param key 键
     * @param defaultValue 默认值
     * @return String 获取的值或默认值
     */
    fun secureGetString(key: String, defaultValue: String = ""): String {
        return encryptedPrefs.getString(key, defaultValue) ?: defaultValue
    }

    /**
     * 保存钱包数据 - 存储加密的钱包信息
     * @param walletAddress 钱包地址
     * @param encryptedPrivateKey 加密的私钥
     * @param encryptedMnemonic 加密的助记词（可为空）
     */
    fun saveWalletData(walletAddress: String, encryptedPrivateKey: String, encryptedMnemonic: String?) {
        // 使用地址作为键的一部分存储私钥
        securePutString("wallet_${walletAddress}_private", encryptedPrivateKey)
        // 如果存在助记词，也存储
        encryptedMnemonic?.let {
            securePutString("wallet_${walletAddress}_mnemonic", it)
        }
        // 设置当前钱包
        securePutString("current_wallet", walletAddress)

        // 更新钱包列表
        val wallets = getWalletList().toMutableSet()
        wallets.add(walletAddress)
        securePutString("wallet_list", wallets.joinToString(","))
    }

    /**
     * 获取钱包私钥 - 解密并返回私钥
     * @param walletAddress 钱包地址
     * @return String? 解密后的私钥，如果不存在则返回null
     */
    @RequiresApi(Build.VERSION_CODES.M)
    fun getWalletPrivateKey(walletAddress: String): String? {
        val encrypted = secureGetString("wallet_${walletAddress}_private")
        return if (encrypted.isNotEmpty()) decryptData(encrypted) else null
    }

    /**
     * 获取钱包列表 - 返回所有已保存的钱包地址
     * @return Set<String> 钱包地址集合
     */
    fun getWalletList(): Set<String> {
        val listStr = secureGetString("wallet_list")
        return if (listStr.isEmpty()) emptySet() else listStr.split(",").toSet()
    }

    /**
     * 获取当前钱包地址
     * @return String? 当前钱包地址，如果不存在则返回null
     */
    fun getCurrentWallet(): String? {
        val address = secureGetString("current_wallet")
        return if (address.isNotEmpty()) address else null
    }

    /**
     * 检查是否存在钱包
     * @return Boolean 是否存在至少一个钱包
     */
    fun hasWallets(): Boolean {
        return getWalletList().isNotEmpty()
    }

    /**
     * 清除所有数据 - 删除所有存储的钱包信息
     */
    fun clearAllData() {
        encryptedPrefs.edit().clear().apply()
    }
}