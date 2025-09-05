package com.example.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class ProductsResponse(
    val products: List<ProductApiResponse> = emptyList()
)
@JsonIgnoreProperties(ignoreUnknown = true)
data class ProductApiResponse(
    val id: Long,
    val title: String,
    val vendor: String? = null,
    @JsonProperty("product_type")
    val productType: String? = null,
    @JsonProperty("created_at")
    val createdAt: String,
    @JsonProperty("updated_at")
    val updatedAt: String,
    @JsonProperty("variants")
    val variants: List<VariantApiResponse> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class VariantApiResponse(
    val id: Long,
    val sku: String,
    val title: String? = null,
    @JsonProperty("option1")
    val option1: String? = null,
    @JsonProperty("option2")
    val option2: String? = null,
    val available: Boolean,
    val price: Double,
    @JsonProperty("created_at")
    val createdAt: String,
)
