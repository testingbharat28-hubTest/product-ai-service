package com.example.dto


data class ProductEditRequest(
    val title: String,
    val vendor: String?,
    val productType: String?
)