package com.example.job

import com.example.service.ProductService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class ProductImportJob (
    private val productService: ProductService
) {

    @Scheduled(initialDelay = 0)
    fun scheduledProductSync() {
        println("Running scheduled product sync...")
        productService.syncProducts()
    }







}