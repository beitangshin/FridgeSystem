package com.fridgesystem.ui.common

enum class AppLanguage {
    ZH,
    EN;

    fun toggle(): AppLanguage = if (this == ZH) EN else ZH
}
