package com.example.yemekhane.ui.account

import android.content.Context
import android.database.SQLException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yemekhane.R
import com.example.yemekhane.data.Account
import com.example.yemekhane.data.AccountRepository
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.Role
import com.example.yemekhane.data.ServerException
import com.example.yemekhane.data.TopUp
import com.example.yemekhane.data.TopUpStatus
import com.example.yemekhane.data.toLira
import com.example.yemekhane.data.uiLocale
import com.example.yemekhane.databinding.FragmentAccountBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

/** Bakiye ve işlemler sunucudan okunur; internet yokken son bilinen değer, saatiyle birlikte gösterilir. */
class AccountFragment : Fragment() {

    private var _binding: FragmentAccountBinding? = null
    private val binding get() = _binding!!
    private lateinit var accounts: AccountRepository
    private val transactions = TransactionAdapter()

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
        accounts = AccountRepository(requireContext())
        binding.transactionsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.transactionsRecyclerView.adapter = transactions

        binding.studentLogin.setOnClickListener { findNavController().navigate(R.id.studentLoginFragment) }
        binding.staffLogin.setOnClickListener {
            findNavController().navigate(R.id.studentLoginFragment, bundleOf("staff" to true))
        }
        binding.menuManagement.setOnClickListener { findNavController().navigate(R.id.menuManagementFragment) }
        binding.topUpRequests.setOnClickListener { findNavController().navigate(R.id.topUpRequestsFragment) }
        binding.topUpButton.setOnClickListener { askTopUp() }
        binding.refreshBalance.setOnClickListener { viewLifecycleOwner.lifecycleScope.launch { refresh() } }
        binding.signOut.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch { update { accounts.signOut(); null } }
        }

        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Önce bu cihazdaki kopya, ardından sunucudaki güncel hâli.
                if (update { accounts.cached() }) refresh()
            }
        }
    }

    private suspend fun refresh() {
        binding.refreshBalance.isEnabled = false
        update { accounts.refresh() }
        binding.refreshBalance.isEnabled = true
    }

    /** İşlemi çalıştırıp sonucu gösterir; başarısızsa ekrandaki son bilgiyi bozmadan nedenini yazar. */
    private suspend fun update(action: suspend () -> Account?): Boolean {
        try {
            render(action())
            return true
        } catch (error: ServerException) {
            // Red ya da yarım kalan bir işlem yerel kopyayı değiştirmiş olabilir.
            render(cachedOrNull(), error)
        } catch (_: SQLException) {
            Snackbar.make(binding.root, R.string.server_failed, Snackbar.LENGTH_LONG).show()
        }
        return false
    }

    private suspend fun cachedOrNull(): Account? = try {
        accounts.cached()
    } catch (_: SQLException) {
        null
    }

    private fun render(account: Account?, error: ServerException? = null) {
        val sections = accountSections(account?.role)
        binding.loginPrompt.isVisible = sections.loginPrompt
        binding.staffLogin.isVisible = sections.loginPrompt
        binding.walletCard.isVisible = sections.wallet
        binding.transactionsTitle.isVisible = sections.wallet
        binding.transactionsRecyclerView.isVisible = sections.wallet
        binding.menuManagement.isVisible = sections.management
        binding.topUpRequests.isVisible = sections.management
        binding.signOut.isVisible = sections.signOut
        binding.sessionStatus.isVisible = sections.management
        if (account == null) {
            transactions.submitList(emptyList())
            return
        }
        binding.sessionStatus.text = getString(R.string.staff_session, account.number)
        if (account.role != Role.STUDENT) return

        binding.studentNumber.text = getString(R.string.student_number_format, account.number)
        binding.balanceAmount.text = account.balanceKurus?.let { requireContext().formatLira(it) } ?: getString(R.string.widget_empty_value)
        val updated = account.updatedAt.atZone(Campus.timeZone)
            .format(DateTimeFormatter.ofPattern(getString(R.string.updated_at_pattern), requireContext().uiLocale))
        binding.balanceStatus.text =
            if (error == null) getString(R.string.balance_updated, updated) else getString(R.string.balance_stale, getString(error.userMessage), updated)
        binding.topUpStatus.isVisible = account.topUp != null
        binding.topUpStatus.text = account.topUp?.let { topUpText(it) }
        // Sunucu bekleyen talep varken yenisini kabul etmez; bakiyesi açılmamış hesaba yükleme yapılamaz.
        binding.topUpButton.isEnabled = account.balanceKurus != null && account.topUp?.status != TopUpStatus.PENDING
        transactions.submitList(account.transactions)
    }

    private fun topUpText(topUp: TopUp) = getString(
        when (topUp.status) {
            TopUpStatus.PENDING -> R.string.topup_pending
            TopUpStatus.APPROVED -> R.string.topup_approved
            TopUpStatus.REJECTED -> R.string.topup_rejected
        },
        requireContext().formatLira(topUp.amountKurus)
    )

    /** Öğrenci yalnızca talep açar; bakiye, yetkili onaylayınca sunucuda artar. Gerçek ödeme alınmaz. */
    private fun askTopUp() {
        val labels = TopUp.OPTIONS_KURUS.map { requireContext().formatLira(it) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.topup_title)
            .setItems(labels) { _, which ->
                binding.topUpButton.isEnabled = false
                viewLifecycleOwner.lifecycleScope.launch {
                    val sent = update { accounts.requestTopUp(TopUp.OPTIONS_KURUS[which]) }
                    if (sent) Snackbar.make(binding.root, getString(R.string.topup_sent, labels[which]), Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton(R.string.rating_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

internal fun Context.formatLira(kurus: Long): String = String.format(uiLocale, getString(R.string.widget_price_format), kurus.toLira())
