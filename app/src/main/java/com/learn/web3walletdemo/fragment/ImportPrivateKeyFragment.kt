package com.learn.web3walletdemo.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import com.learn.web3walletdemo.MainActivity
import com.learn.web3walletdemo.R
import com.learn.web3walletdemo.databinding.FragmentImportPrivateKeyBinding
import com.learn.web3walletdemo.ui.wallet.WalletFragment
import com.learn.web3walletdemo.utils.Web3Service
import com.learn.web3walletdemo.utils.SecurityManager

/**
 * 导入私钥页面
 */
class ImportPrivateKeyFragment : Fragment() {

    private var _binding: FragmentImportPrivateKeyBinding? = null
    private val binding get() = _binding!!

    private lateinit var securityManager: SecurityManager
    private lateinit var web3Service: Web3Service

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImportPrivateKeyBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        securityManager = SecurityManager(requireContext())
        web3Service = Web3Service()

        binding.btnImport.setOnClickListener {
            importWalletFromPrivateKey()
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun importWalletFromPrivateKey() {
        val privateKey = binding.etPrivateKey.text.toString().trim()

        if (privateKey.isEmpty()) {
            showError("请输入私钥")
            return
        }

        try {
            val credentials = web3Service.importWalletFromPrivateKey(privateKey)

            val encryptedPrivateKey = securityManager.encryptData(privateKey)

            securityManager.saveWalletData(
                credentials.address,
                encryptedPrivateKey,
                null
            )

            (requireActivity() as MainActivity).showBottomNavigation()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, com.learn.web3walletdemo.ui.wallet.WalletFragment())
                .commit()

            showMessage("钱包导入成功")

        } catch (e: Exception) {
            showError("导入钱包失败: ${e.message}")
        }
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}