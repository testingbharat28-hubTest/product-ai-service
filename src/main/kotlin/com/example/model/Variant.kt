package com.example.model

import java.time.OffsetDateTime


data class Variant(
    val id: Long,
    val productId: Long,
    val sku: String,
    val title: String?,
    val option1: String?,
    val option2: String?,
    val available: Boolean,
    val price: Double,
    val createdAt: OffsetDateTime
)

