package com.example.yemekhane.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.example.yemekhane.databinding.ViewStateBinding

/** Yükleniyor, boş ve hata durumları için tek bileşen. */
internal fun ViewStateBinding.showLoading() {
    root.isVisible = true
    stateProgress.isVisible = true
    stateIcon.isVisible = false
    stateTitle.isVisible = false
    stateMessage.isVisible = false
    stateAction.isVisible = false
}

internal fun ViewStateBinding.showMessage(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes message: Int,
    @StringRes actionLabel: Int? = null,
    onAction: (() -> Unit)? = null
) {
    root.isVisible = true
    stateProgress.isVisible = false
    stateIcon.isVisible = true
    stateIcon.setImageResource(icon)
    stateTitle.isVisible = true
    stateTitle.setText(title)
    stateMessage.isVisible = true
    stateMessage.setText(message)
    stateAction.isVisible = actionLabel != null
    if (actionLabel != null) stateAction.setText(actionLabel)
    stateAction.setOnClickListener { onAction?.invoke() }
}

internal fun ViewStateBinding.hide() {
    root.isVisible = false
}
