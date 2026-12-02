package com.example.yemekhane.ui.account

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.yemekhane.R
import com.example.yemekhane.data.DemoRole
import com.example.yemekhane.data.DemoSession
import com.example.yemekhane.databinding.FragmentStudentLoginBinding

class StudentLoginFragment : Fragment(R.layout.fragment_student_login) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentStudentLoginBinding.bind(view)
        val role = if (arguments?.getBoolean("staff") == true) DemoRole.STAFF else DemoRole.STUDENT
        if (role == DemoRole.STAFF) {
            binding.loginTitle.setText(R.string.staff_login)
            binding.loginNumberLayout.hint = getString(R.string.staff_number)
        }
        binding.demoHint.text = getString(R.string.demo_credentials, role.number, role.password)
        binding.backButton.setOnClickListener { findNavController().popBackStack() }
        binding.loginButton.setOnClickListener {
            val number = binding.loginNumber.text.toString().trim()
            val password = binding.loginPassword.text.toString()
            binding.loginNumberLayout.error = if (number.isEmpty()) getString(R.string.login_missing) else null
            binding.loginPasswordLayout.error = if (password.isEmpty()) getString(R.string.login_missing) else null
            if (number.isEmpty() || password.isEmpty()) return@setOnClickListener

            if (!DemoSession(requireContext()).signIn(role, number, password)) {
                binding.loginPasswordLayout.error = getString(R.string.login_incorrect)
                return@setOnClickListener
            }

            requireContext().getSystemService(InputMethodManager::class.java)
                .hideSoftInputFromWindow(view.windowToken, 0)
            findNavController().popBackStack()
        }
    }
}
