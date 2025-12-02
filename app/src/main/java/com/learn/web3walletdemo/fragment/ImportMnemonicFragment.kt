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
import com.learn.web3walletdemo.databinding.FragmentImportMnemonicBinding
import com.learn.web3walletdemo.ui.wallet.WalletFragment
import com.learn.web3walletdemo.utils.Web3Service
import com.learn.web3walletdemo.utils.SecurityManager


/**
 * 导入助记词页面
 */
class ImportMnemonicFragment : Fragment() {

    private var _binding: FragmentImportMnemonicBinding? = null
    private val binding get() = _binding!!

    private lateinit var securityManager: SecurityManager
    private lateinit var web3Service: Web3Service

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentImportMnemonicBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        securityManager = SecurityManager(requireContext())
        web3Service = Web3Service()

        binding.btnImport.setOnClickListener {
            importWalletFromMnemonic()
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun importWalletFromMnemonic() {
        val mnemonic = binding.etMnemonic.text.toString().trim()

        if (mnemonic.isEmpty()) {
            showError("请输入助记词")
            return
        }

        try {
            val password = "default_password"
            val walletInfo = web3Service.createWalletFromMnemonic(mnemonic, password)

            val encryptedPrivateKey = securityManager.encryptData(walletInfo.privateKey)
            val encryptedMnemonic = securityManager.encryptData(mnemonic)

            securityManager.saveWalletData(
                walletInfo.address,
                encryptedPrivateKey,
                encryptedMnemonic
            )

            (requireActivity() as MainActivity).showBottomNavigation()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WalletFragment())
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