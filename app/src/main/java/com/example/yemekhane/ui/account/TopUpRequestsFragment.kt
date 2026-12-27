package com.example.yemekhane.ui.account

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yemekhane.R
import com.example.yemekhane.data.CafeteriaServer
import com.example.yemekhane.data.Campus
import com.example.yemekhane.data.FirebaseServer
import com.example.yemekhane.data.ServerException
import com.example.yemekhane.data.TopUpRequest
import com.example.yemekhane.data.uiLocale
import com.example.yemekhane.databinding.FragmentTopUpRequestsBinding
import com.example.yemekhane.databinding.ItemTopUpRequestBinding
import com.example.yemekhane.ui.common.hide
import com.example.yemekhane.ui.common.showLoading
import com.example.yemekhane.ui.common.showMessage
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

/**
 * Yetkilinin bekleyen yükleme taleplerine karar verdiği ekran. Liste cihazda saklanmaz, her açılışta sunucudan gelir;
 * yetkili olmayan bir hesaba sunucu listeyi de kararı da vermez.
 */
class TopUpRequestsFragment : Fragment(R.layout.fragment_top_up_requests) {
    private var binding: FragmentTopUpRequestsBinding? = null
    private lateinit var server: CafeteriaServer
    private val adapter = RequestAdapter { request, approve -> confirm(request, approve) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val form = FragmentTopUpRequestsBinding.bind(view).also { binding = it }
        server = FirebaseServer.of(requireContext())
        form.backButton.setOnClickListener { findNavController().popBackStack() }
        form.requestsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        form.requestsRecyclerView.adapter = adapter
        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) { load() }
        }
    }

    private suspend fun load() {
        val form = binding ?: return
        if (adapter.itemCount == 0) form.requestsState.showLoading()
        try {
            val requests = server.pendingTopUps()
            adapter.submitList(requests)
            if (requests.isEmpty()) {
                form.requestsState.showMessage(
                    R.drawable.ic_wallet, R.string.requests_empty_title, R.string.requests_empty_text, R.string.refresh
                ) { reload() }
            } else {
                form.requestsState.hide()
            }
        } catch (error: ServerException) {
            adapter.submitList(emptyList())
            form.requestsState.showMessage(
                R.drawable.ic_cloud_off, R.string.state_error_title, error.userMessage, R.string.state_retry
            ) { reload() }
        }
    }

    private fun reload() {
        viewLifecycleOwner.lifecycleScope.launch { load() }
    }

    private fun confirm(request: TopUpRequest, approve: Boolean) {
        val amount = requireContext().formatLira(request.amountKurus)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (approve) R.string.request_approve_title else R.string.request_reject_title)
            .setMessage(getString(if (approve) R.string.request_approve_text else R.string.request_reject_text, request.number, amount))
            .setPositiveButton(if (approve) R.string.request_approve else R.string.request_reject) { _, _ -> decide(request, approve) }
            .setNegativeButton(R.string.rating_cancel, null)
            .show()
    }

    private fun decide(request: TopUpRequest, approve: Boolean) {
        val form = binding ?: return
        adapter.enabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            val message = try {
                server.decideTopUp(request, approve)
                if (approve) R.string.request_approved else R.string.request_rejected
            } catch (error: ServerException) {
                error.userMessage
            }
            Snackbar.make(form.root, message, Snackbar.LENGTH_LONG).show()
            load()
            adapter.enabled = true
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}

private class RequestAdapter(private val onDecision: (TopUpRequest, Boolean) -> Unit) :
    ListAdapter<TopUpRequest, RequestAdapter.Holder>(diff) {

    class Holder(val binding: ItemTopUpRequestBinding) : RecyclerView.ViewHolder(binding.root)

    /** Karar sunucuya giderken ikinci dokunuş kabul edilmez. */
    var enabled = true
        set(value) {
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemTopUpRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val request = getItem(position)
        val context = holder.binding.root.context
        val amount = context.formatLira(request.amountKurus)
        holder.binding.requestNumber.text = context.getString(R.string.student_number_format, request.number)
        holder.binding.requestAmount.text = amount
        holder.binding.requestDate.text = request.createdAt.atZone(Campus.timeZone)
            .format(DateTimeFormatter.ofPattern(context.getString(R.string.updated_at_pattern), context.uiLocale))
        holder.binding.requestApprove.isEnabled = enabled
        holder.binding.requestReject.isEnabled = enabled
        holder.binding.requestApprove.contentDescription = context.getString(R.string.request_approve_cd, request.number, amount)
        holder.binding.requestReject.contentDescription = context.getString(R.string.request_reject_cd, request.number, amount)
        holder.binding.requestApprove.setOnClickListener { onDecision(request, true) }
        holder.binding.requestReject.setOnClickListener { onDecision(request, false) }
    }

    private companion object {
        val diff = object : DiffUtil.ItemCallback<TopUpRequest>() {
            override fun areItemsTheSame(a: TopUpRequest, b: TopUpRequest) = a.uid == b.uid
            override fun areContentsTheSame(a: TopUpRequest, b: TopUpRequest) = a == b
        }
    }
}
