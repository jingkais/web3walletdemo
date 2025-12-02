package com.learn.web3walletdemo.fragment

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.learn.web3walletdemo.MainActivity
import com.learn.web3walletdemo.R
import com.learn.web3walletdemo.databinding.FragmentBackupPrivateKeyBinding
import com.learn.web3walletdemo.ui.wallet.WalletFragment

/**
 * 备份私钥页面
 */
class BackupPrivateKeyFragment : Fragment() {

    private var _binding: FragmentBackupPrivateKeyBinding? = null
    private val binding get() = _binding!!

    private lateinit var privateKey: String
    private lateinit var address: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBackupPrivateKeyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        privateKey = arguments?.getString("privateKey") ?: ""
        address = arguments?.getString("address") ?: ""

        setupUI()
    }

    private fun setupUI() {
        binding.tvPrivateKey.text = privateKey
        binding.tvAddress.text = address

        binding.btnContinue.setOnClickListener {
            (requireActivity() as MainActivity).showBottomNavigation()
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, WalletFragment())
                .commit()
        }

        binding.btnCopyPrivateKey.setOnClickListener {
            copyToClipboard(privateKey)
            showMessage("私钥已复制到剪贴板")
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("私钥", text)
        clipboard.setPrimaryClip(clip)
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}