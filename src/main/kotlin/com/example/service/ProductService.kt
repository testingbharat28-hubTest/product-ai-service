package com.example.service

import com.example.dto.ProductAddRequest
import com.example.dto.ProductApiResponse
import com.example.dto.ProductsResponse
import com.example.model.Product
import com.example.model.Variant
import com.example.repository.ProductRepository
import com.example.repository.VariantRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.OffsetDateTime
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import kotlin.random.Random

@Service
class ProductService(

    private val productRepository: ProductRepository,
    private val variantRepository: VariantRepository,

) {
    @Transactional
    fun syncProducts(){

        val apiUrl = "https://famme.no/products.json"

        val client = HttpClient.newBuilder().build()
        val request = HttpRequest.newBuilder()
            .uri(URI.create(apiUrl))
            .GET()
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() != 200) {
            throw RuntimeException("Failed to fetch products: ${response.statusCode()}")
        }

        val mapper = jacksonObjectMapper()

        val allProducts: List<ProductApiResponse> = mapper.readValue<ProductsResponse>(response.body()).products.take(50)

        val productList = arrayListOf<Product>()
        val variantList = arrayListOf<Variant>()

        if (allProducts.size > 0){
                productRepository.deleteAll()
        }


        allProducts.forEach { apiProduct ->
            // Prepare product
            val product = Product(
                id = apiProduct.id,
                title = apiProduct.title,
                vendor = apiProduct.vendor,
                productType = apiProduct.productType,
                createdAt = OffsetDateTime.parse(apiProduct.createdAt),
                updatedAt = OffsetDateTime.parse(apiProduct.updatedAt)
            )
            productList.add(product)

            // Add variants (temporarily with product ref, saved later)
            apiProduct.variants.forEach { variant ->
                val productVariant = Variant(
                    id = variant.id,
                    productId = product.id,
                    sku = variant.sku,
                    title = variant.title,
                    option1 = variant.option1,
                    option2 = variant.option2,
                    available = variant.available,
                    price = variant.price,
                    createdAt = OffsetDateTime.parse(apiProduct.createdAt),
                )
                variantList.add(productVariant)
            }
        }

        // Save in batch
        productRepository.saveAllBatch(productList)
        variantRepository.saveAllBatch(variantList)

        print("Synced ${allProducts.size} products with variants")


    }

    fun generateShopifyId(): Long = Random.nextLong(1_000_000_000L, 9_999_999_999L)

    fun save(product_req: ProductAddRequest) {
        val id = generateShopifyId()  // assign random ID

        var product = Product(
            id,
            product_req.title,
            product_req.vendor,
            product_req.productType,
            OffsetDateTime.now(),
            OffsetDateTime.now(),
        )

        print("New ${id} product created.")
        productRepository.save(product)
    }

    fun update(id: Long, productReq: ProductAddRequest) {
        // Optionally: check if product exists first
        val existingProduct = productRepository.findById(id)
            ?: throw RuntimeException("Product with id $id not found")

        val updatedProduct = Product(
            id = id,
            title = productReq.title,
            vendor = productReq.vendor,
            productType = productReq.productType,
            createdAt = existingProduct.createdAt,
            updatedAt = OffsetDateTime.now()
        )

        println("Updating product with id $id...")
        productRepository.update(updatedProduct)
    }

}