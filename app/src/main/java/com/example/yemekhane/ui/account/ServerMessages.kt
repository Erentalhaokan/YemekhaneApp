package com.example.yemekhane.ui.account

import androidx.annotation.StringRes
import com.example.yemekhane.R
import com.example.yemekhane.data.ServerException

/** Sunucu hatasının kullanıcıya gösterilen açıklaması. */
@get:StringRes
internal val ServerException.userMessage: Int
    get() = when (reason) {
        ServerException.Reason.NOT_CONFIGURED -> R.string.server_not_configured
        ServerException.Reason.OFFLINE -> R.string.server_offline
        ServerException.Reason.WRONG_CREDENTIALS -> R.string.login_incorrect
        ServerException.Reason.TOO_MANY_ATTEMPTS -> R.string.login_too_many
        ServerException.Reason.WRONG_ROLE -> R.string.login_wrong_role
        ServerException.Reason.DENIED -> R.string.server_denied
        ServerException.Reason.CHANGED -> R.string.server_changed
        ServerException.Reason.FAILED -> R.string.server_failed
    }
