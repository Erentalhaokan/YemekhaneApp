package com.example.yemekhane.ui.favorites

import android.database.SQLException
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yemekhane.R
import com.example.yemekhane.data.CafeteriaSync
import com.example.yemekhane.data.MenuRepository
import com.example.yemekhane.data.UserPreferences
import com.example.yemekhane.data.favoriteDays
import com.example.yemekhane.databinding.FragmentFavoritesBinding
import com.example.yemekhane.databinding.ItemFavoriteBinding
import com.example.yemekhane.ui.common.hide
import com.example.yemekhane.ui.common.showMessage
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

private data class FavoriteItem(val name: String, val days: List<String>)

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: UserPreferences
    private val adapter = FavoriteAdapter { name -> remove(name) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = UserPreferences(requireContext())
        binding.favoritesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.favoritesRecyclerView.adapter = adapter

        val owner = viewLifecycleOwner
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) { CafeteriaSync.version.collect { load() } }
        }
    }

    private suspend fun load() {
        val favorites = prefs.favorites
        val onMenu = try {
            favoriteDays(MenuRepository(requireContext()).getWeeklyMenu(), favorites)
        } catch (_: SQLException) {
            emptyMap() // menü okunamasa da favori listesi görünür kalır
        }
        // Menüde olanlar üstte, kendi içinde alfabetik.
        val items = favorites.map { name ->
            FavoriteItem(name, onMenu.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value.orEmpty())
        }.sortedWith(compareByDescending<FavoriteItem> { it.days.isNotEmpty() }.thenBy { it.name.lowercase() })

        adapter.submitList(items)
        binding.favoritesRecyclerView.scheduleLayoutAnimation()
        binding.favoritesSummary.text = getString(R.string.favorites_summary, items.size, items.count { it.days.isNotEmpty() })
        binding.favoritesSummary.isVisible = items.isNotEmpty()
        if (items.isEmpty()) {
            binding.favoritesState.showMessage(R.drawable.ic_heart_outline, R.string.favorites_empty_title, R.string.favorites_empty_text)
        } else {
            binding.favoritesState.hide()
        }
    }

    private fun remove(name: String) {
        prefs.toggleFavorite(name)
        viewLifecycleOwner.lifecycleScope.launch { load() }
        Snackbar.make(binding.root, getString(R.string.favorite_removed, name), Snackbar.LENGTH_LONG)
            .setAction(R.string.undo) {
                prefs.toggleFavorite(name)
                viewLifecycleOwner.lifecycleScope.launch { load() }
            }.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

private class FavoriteAdapter(private val onRemove: (String) -> Unit) :
    ListAdapter<FavoriteItem, FavoriteAdapter.Holder>(diff) {

    class Holder(val binding: ItemFavoriteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemFavoriteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        val context = holder.binding.root.context
        holder.binding.favoriteName.text = item.name
        val onMenu = item.days.isNotEmpty()
        holder.binding.favoriteStatus.text =
            if (onMenu) context.getString(R.string.favorites_on_menu, item.days.joinToString()) else context.getString(R.string.favorites_not_on_menu)
        holder.binding.favoriteStatus.setTextColor(ContextCompat.getColor(context, if (onMenu) R.color.secondary else R.color.text_secondary))
        holder.binding.favoriteRemove.contentDescription = context.getString(R.string.favorite_remove, item.name)
        holder.binding.favoriteRemove.setOnClickListener { onRemove(item.name) }
    }

    private companion object {
        val diff = object : DiffUtil.ItemCallback<FavoriteItem>() {
            override fun areItemsTheSame(a: FavoriteItem, b: FavoriteItem) = a.name == b.name
            override fun areContentsTheSame(a: FavoriteItem, b: FavoriteItem) = a == b
        }
    }
}
