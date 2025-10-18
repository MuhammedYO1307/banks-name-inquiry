package com.cuditest.model

import kotlinx.serialization.Serializable

@Serializable
data class Bank(
    val name: String,
    val code: String,
    val slug: String? = null,
    val iconUrl: String? = null
)
