package com.example.yemekhane.ui.account

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yemekhane.R
import com.example.yemekhane.data.AccountRepository
import com.example.yemekhane.data.DemoRole
import com.example.yemekhane.data.DemoSession
import com.example.yemekhane.databinding.FragmentAccountBinding
import java.util.Locale

class AccountFragment : Fragment() {

    private var _binding: FragmentAccountBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAccountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        refreshBalance()

        binding.transactionsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.transactionsRecyclerView.adapter =
            TransactionAdapter(AccountRepository.getTransactions())

        binding.topUpButton.setOnClickListener {
            // Beta sürümde gerçek ödeme altyapısı yok; bu sadece arayüzü göstermek içindir.
            Toast.makeText(
                requireContext(),
                "Bakiye yükleme özelliği yakında aktif olacak.",
                Toast.LENGTH_SHORT
            ).show()
        }

        val session = DemoSession(requireContext())
        binding.accountSettings.setOnClickListener { findNavController().navigate(R.id.settingsFragment) }
        binding.studentLogin.setOnClickListener {
            findNavController().navigate(R.id.studentLoginFragment)
        }
        binding.staffLogin.setOnClickListener {
            findNavController().navigate(R.id.studentLoginFragment, bundleOf("staff" to true))
        }
        binding.menuManagement.setOnClickListener {
            if (session.role == DemoRole.STAFF) findNavController().navigate(R.id.menuManagementFragment)
        }
        binding.signOut.setOnClickListener {
            session.signOut()
            renderSession(null)
        }
        renderSession(session.role)
    }

    override fun onResume() {
        super.onResume()
        renderSession(DemoSession(requireContext()).role)
    }

    private fun renderSession(role: DemoRole?) {
        binding.studentLogin.isVisible = role == null
        binding.staffLogin.isVisible = role == null
        binding.sessionStatus.isVisible = role != null
        binding.signOut.isVisible = role != null
        binding.menuManagement.isVisible = role == DemoRole.STAFF
        binding.sessionStatus.setText(if (role == DemoRole.STAFF) R.string.staff_session else R.string.student_session)
    }

    private fun refreshBalance() {
        binding.balanceAmount.text = String.format(
            Locale("tr"), "%.2f\u00A0₺", AccountRepository.currentBalance
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
