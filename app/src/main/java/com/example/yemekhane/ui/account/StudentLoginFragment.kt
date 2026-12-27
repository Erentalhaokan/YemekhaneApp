package com.example.yemekhane.ui.account

import android.database.SQLException
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yemekhane.R
import com.example.yemekhane.data.AccountRepository
import com.example.yemekhane.data.Role
import com.example.yemekhane.data.ServerException
import com.example.yemekhane.databinding.FragmentStudentLoginBinding
import kotlinx.coroutines.launch

/** Öğrenci ve yetkili girişi. Numara, parola ve rol sunucuda doğrulanır; uygulamada kayıtlı parola yoktur. */
class StudentLoginFragment : Fragment(R.layout.fragment_student_login) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentStudentLoginBinding.bind(view)
        val role = if (arguments?.getBoolean("staff") == true) Role.STAFF else Role.STUDENT
        if (role == Role.STAFF) {
            binding.loginTitle.setText(R.string.staff_login)
            binding.loginNumberLayout.hint = getString(R.string.staff_number)
        }
        binding.backButton.setOnClickListener { findNavController().popBackStack() }
        binding.loginButton.setOnClickListener {
            val number = binding.loginNumber.text.toString().trim()
            val password = binding.loginPassword.text.toString()
            binding.loginNumberLayout.error = if (number.isEmpty()) getString(R.string.login_missing) else null
            binding.loginPasswordLayout.error = if (password.isEmpty()) getString(R.string.login_missing) else null
            if (number.isEmpty() || password.isEmpty()) return@setOnClickListener

            requireContext().getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(view.windowToken, 0)
            signIn(binding, role, number, password)
        }
    }

    private fun signIn(binding: FragmentStudentLoginBinding, role: Role, number: String, password: String) {
        binding.loginButton.isEnabled = false
        binding.loginProgress.isVisible = true
        viewLifecycleOwner.lifecycleScope.launch {
            val error = try {
                AccountRepository(requireContext()).signIn(role, number, password)
                null
            } catch (error: ServerException) {
                error.userMessage
            } catch (_: SQLException) {
                R.string.server_failed
            }
            if (error == null) {
                findNavController().popBackStack()
            } else {
                binding.loginButton.isEnabled = true
                binding.loginProgress.isVisible = false
                binding.loginPasswordLayout.error = getString(error)
            }
        }
    }
}
