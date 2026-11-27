package com.rianda.tehkota.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.rianda.tehkota.databinding.ActivityLoginBinding
import com.rianda.tehkota.ui.kasir.KasirActivity
import com.rianda.tehkota.ui.owner.OwnerActivity
import com.rianda.tehkota.utils.ViewModelFactory
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val pin = binding.etPin.text?.toString() ?: ""
            authViewModel.onPinChanged(pin)
            authViewModel.loginWithCurrentPin()
        }

        // Quick login shortcuts for testing/demo
        binding.btnQuickKasir.setOnClickListener {
            binding.etPin.setText("1234")
            authViewModel.onPinChanged("1234")
            authViewModel.loginWithCurrentPin()
        }

        binding.btnQuickOwner.setOnClickListener {
            binding.etPin.setText("9999")
            authViewModel.onPinChanged("9999")
            authViewModel.loginWithCurrentPin()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                authViewModel.uiState.collect { state ->
                    when (state) {
                        is AuthUiState.Idle -> {
                            binding.tvErrorMessage.visibility = View.GONE
                            binding.btnLogin.isEnabled = true
                            binding.btnLogin.text = "MASUK SISTEM"
                        }
                        is AuthUiState.Loading -> {
                            binding.tvErrorMessage.visibility = View.GONE
                            binding.btnLogin.isEnabled = false
                            binding.btnLogin.text = "MEMVERIFIKASI PIN..."
                        }
                        is AuthUiState.Success -> {
                            binding.btnLogin.isEnabled = true
                            binding.btnLogin.text = "MASUK SISTEM"
                            binding.tvErrorMessage.visibility = View.GONE

                            Toast.makeText(
                                this@LoginActivity,
                                "Login Berhasil sebagai ${state.user.nama} (${state.role})",
                                Toast.LENGTH_SHORT
                            ).show()

                            // Role-Based Navigation
                            when (state.role.trim()) {
                                "Kasir" -> {
                                    val intent = Intent(this@LoginActivity, KasirActivity::class.java).apply {
                                        putExtra("EXTRA_USER_ID", state.user.id_user)
                                        putExtra("EXTRA_USER_NAME", state.user.nama)
                                        putExtra("EXTRA_USER_ROLE", state.user.role)
                                        putExtra("EXTRA_OUTLET_ID", state.user.id_outlet)
                                    }
                                    startActivity(intent)
                                }
                                "Owner" -> {
                                    val intent = Intent(this@LoginActivity, OwnerActivity::class.java).apply {
                                        putExtra("EXTRA_USER_ID", state.user.id_user)
                                        putExtra("EXTRA_USER_NAME", state.user.nama)
                                        putExtra("EXTRA_USER_ROLE", state.user.role)
                                        putExtra("EXTRA_OUTLET_ID", state.user.id_outlet)
                                    }
                                    startActivity(intent)
                                }
                                else -> {
                                    binding.tvErrorMessage.text = "Role tidak dikenali: ${state.role}"
                                    binding.tvErrorMessage.visibility = View.VISIBLE
                                }
                            }
                            authViewModel.resetState()
                        }
                        is AuthUiState.Error -> {
                            binding.btnLogin.isEnabled = true
                            binding.btnLogin.text = "MASUK SISTEM"
                            binding.tvErrorMessage.text = state.message
                            binding.tvErrorMessage.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }
}
