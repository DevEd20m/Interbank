package com.example.interbank.feature.accountdetail.presentation

/** Local copy — keeps feature:account-detail independent of feature:accounts. */
data class ErrorDialogConfig(
    val title: String? = null,
    val message: String,
    val buttonText: String
)
