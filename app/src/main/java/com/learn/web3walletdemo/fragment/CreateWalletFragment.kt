package com.learn.web3walletdemo.fragment

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import com.learn.web3walletdemo.R
import com.learn.web3walletdemo.databinding.FragmentCreateWalletBinding
import com.learn.web3walletdemo.utils.Web3Service
import com.learn.web3walletdemo.utils.SecurityManager

/**
 * 1. CreateWalletFragment (创建钱包页面)
 */
class CreateWalletFragment : Fragment() {

    private var _binding: FragmentCreateWalletBinding? = null
    private val binding get() = _binding!!

    private lateinit var securityManager: SecurityManager
    private lateinit var web3Service: Web3Service

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateWalletBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        securityManager = SecurityManager(requireContext())
        web3Service = Web3Service()

        setupClickListeners()
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun setupClickListeners() {
        binding.btnCreateNew.setOnClickListener {
            createNewWallet()
        }

        binding.btnImportMnemonic.setOnClickListener {
            replaceFragment(ImportMnemonicFragment())
        }

        binding.btnImportPrivateKey.setOnClickListener {
            replaceFragment(ImportPrivateKeyFragment())
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun createNewWallet() {
        val password = "default_password"

        try {
            val walletInfo = web3Service.createNewWallet()

            val encryptedPrivateKey = securityManager.encryptData(walletInfo.privateKey)
            securityManager.saveWalletData(
                walletInfo.address,
                encryptedPrivateKey,
                null
            )

            val backupFragment = BackupPrivateKeyFragment().apply {
                arguments = Bundle().apply {
                    putString("privateKey", walletInfo.privateKey)
                    putString("address", walletInfo.address)
                }
            }
            replaceFragment(backupFragment)

        } catch (e: Exception) {
            Log.e("aaaa", e.message.toString())
            showError("创建钱包失败: ${e.message}")
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_LONG)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}