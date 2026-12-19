package com.example.yemekhane.ui.account

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yemekhane.R
import com.example.yemekhane.data.AccountRepository
import com.example.yemekhane.data.DemoRole
import com.example.yemekhane.data.DemoSession
import com.example.yemekhane.data.uiLocale
import com.example.yemekhane.databinding.FragmentAccountBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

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

        binding.topUpButton.setOnClickListener { askTopUp() }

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
        val sections = accountSections(role)
        binding.loginPrompt.isVisible = sections.loginPrompt
        binding.staffLogin.isVisible = sections.loginPrompt
        binding.walletCard.isVisible = sections.wallet
        binding.transactionsTitle.isVisible = sections.wallet
        binding.transactionsRecyclerView.isVisible = sections.wallet
        binding.studentNumber.text = sections.studentNumber?.let { getString(R.string.student_number_format, it) }
        binding.menuManagement.isVisible = sections.menuManagement
        binding.signOut.isVisible = sections.signOut
        binding.sessionStatus.isVisible = sections.signOut
        binding.sessionStatus.setText(if (role == DemoRole.STAFF) R.string.staff_session else R.string.student_session)
    }

    /** Deneme yüklemesi: gerçek ödeme alınmaz, tutar yalnızca bu oturumdaki bakiyeye eklenir. */
    private fun askTopUp() {
        val amounts = AccountRepository.TOP_UP_OPTIONS
        val labels = amounts.map { formatLira(it) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.topup_title)
            .setItems(labels) { _, which ->
                AccountRepository.addTopUp(amounts[which])
                refreshBalance()
                binding.transactionsRecyclerView.adapter?.notifyItemInserted(0)
                binding.transactionsRecyclerView.scrollToPosition(0)
                Snackbar.make(binding.root, getString(R.string.topup_done, labels[which]), Snackbar.LENGTH_LONG).show()
            }
            .setNegativeButton(R.string.rating_cancel, null)
            .show()
    }

    private fun formatLira(amount: Double) =
        String.format(requireContext().uiLocale, getString(R.string.widget_price_format), amount)

    private fun refreshBalance() {
        binding.balanceAmount.text = formatLira(AccountRepository.currentBalance)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
