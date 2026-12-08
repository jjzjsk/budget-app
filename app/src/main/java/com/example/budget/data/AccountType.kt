package com.example.budget.data

enum class AccountType(val label: String) {
    WECHAT("微信"),
    ALIPAY("支付宝"),
    ;

    companion object {
        fun fromName(value: String): AccountType =
            entries.firstOrNull { it.name == value } ?: WECHAT
    }
}
