package com.example.model

import java.time.OffsetDateTime


data class Product(
    var id: Long,
    var title: String?,
    var vendor: String?,
    var productType: String?,
    var createdAt: OffsetDateTime,
    var updatedAt: OffsetDateTime
)

