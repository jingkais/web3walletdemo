package com.learn.web3walletdemo.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.learn.web3walletdemo.MainActivity
import com.learn.web3walletdemo.R
import com.learn.web3walletdemo.databinding.FragmentSettingsBinding
import com.learn.web3walletdemo.fragment.CreateWalletFragment
import com.learn.web3walletdemo.utils.SecurityManager

/**
 * 设置
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var securityManager: SecurityManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        securityManager = SecurityManager(requireContext())

        binding.btnClearData.setOnClickListener {
            securityManager.clearAllData()
            showMessage("数据已清除")

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, CreateWalletFragment())
                .commit()

            (requireActivity() as MainActivity).hideBottomNavigation()
        }
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}