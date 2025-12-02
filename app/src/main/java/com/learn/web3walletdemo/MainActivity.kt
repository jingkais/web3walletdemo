package com.learn.web3walletdemo

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.learn.web3walletdemo.databinding.ActivityMainBinding
import com.learn.web3walletdemo.fragment.CreateWalletFragment
import com.learn.web3walletdemo.fragment.DAppFragment
import com.learn.web3walletdemo.fragment.TransactionFragment
import com.learn.web3walletdemo.fragment.SettingsFragment
import com.learn.web3walletdemo.ui.wallet.WalletFragment
import com.learn.web3walletdemo.utils.SecurityManager


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var securityManager: SecurityManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        securityManager = SecurityManager(this)

        setupBottomNavigation()
        checkWalletExists()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_wallet -> {
                    replaceFragment(WalletFragment())
                    true
                }
                R.id.nav_transaction -> {
                    replaceFragment(TransactionFragment())
                    true
                }
                R.id.nav_dapp -> {
                    replaceFragment(DAppFragment())
                    true
                }
                R.id.nav_settings -> {
                    replaceFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }

        if (securityManager.hasWallets()) {
            replaceFragment(WalletFragment())
        }
    }

    private fun checkWalletExists() {
        if (!securityManager.hasWallets()) {
            replaceFragment(CreateWalletFragment())
            binding.bottomNavigation.visibility = View.GONE
        } else {
            binding.bottomNavigation.visibility = View.VISIBLE
        }
    }

    private fun replaceFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun showBottomNavigation() {
        binding.bottomNavigation.visibility = View.VISIBLE
    }

    fun hideBottomNavigation() {
        binding.bottomNavigation.visibility = View.GONE
    }
}