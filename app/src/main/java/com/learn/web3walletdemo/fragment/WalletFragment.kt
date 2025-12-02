package com.learn.web3walletdemo.ui.wallet

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.learn.web3walletdemo.R
import com.learn.web3walletdemo.databinding.FragmentWalletBinding
import com.learn.web3walletdemo.utils.Web3Service
import com.learn.web3walletdemo.utils.SecurityManager
import kotlinx.coroutines.launch
import org.web3j.utils.Convert
import java.math.BigDecimal

/**
 * 钱包主界面
 */
class WalletFragment : Fragment() {

    private var _binding: FragmentWalletBinding? = null
    private val binding get() = _binding!!

    private lateinit var securityManager: SecurityManager
    private lateinit var web3Service: Web3Service
    private var currentAddress: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWalletBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        securityManager = SecurityManager(requireContext())
        web3Service = Web3Service()

        setupUI()
        loadWalletData()
        setupClickListeners()
    }

    private fun setupUI() {
        currentAddress = securityManager.getCurrentWallet()
        currentAddress?.let { address ->
            binding.tvAddress.text = formatAddress(address)
        }
    }

    private fun loadWalletData() {
        currentAddress?.let { address ->
            lifecycleScope.launch {
                try {
                    val balance = web3Service.getBalance(address)
                    val etherBalance = Convert.fromWei(BigDecimal(balance), Convert.Unit.ETHER)

                    binding.tvBalance.text = "${etherBalance.setScale(4, BigDecimal.ROUND_HALF_UP)} ETH"
                    binding.tvBalanceFiat.text = "≈ $${(etherBalance.toDouble() * 1800).format(2)}"

                } catch (e: Exception) {
                    showError("获取余额失败: ${e.message}")
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnCopyAddress.setOnClickListener {
            currentAddress?.let { address ->
                copyToClipboard(address)
                showMessage("地址已复制到剪贴板")
            }
        }

        binding.btnSend.setOnClickListener {
            showMessage("发送功能开发中...")
        }

        binding.btnReceive.setOnClickListener {
            showMessage("接收功能开发中...")
        }
    }

    private fun formatAddress(address: String): String {
        return if (address.length > 12) {
            "${address.substring(0, 6)}...${address.substring(address.length - 6)}"
        } else {
            address
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("钱包地址", text)
        clipboard.setPrimaryClip(clip)
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun Double.format(digits: Int) = "%.${digits}f".format(this)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}