package com.example.controller

import com.example.dto.ProductAddRequest
import com.example.dto.ProductEditRequest
import com.example.model.Product
import com.example.repository.ProductRepository
import com.example.service.ProductService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
@RequestMapping("/products")
class ProductController(
    private val productRepository: ProductRepository,
    private val productService: ProductService
) {

    @GetMapping
    fun index(model: Model): String {
        return "products/index"
    }

    @GetMapping("/table")
    fun table(model: Model): String {
        val products = productRepository.findAll()
        model.addAttribute("products", products)
        return "products/_table :: table"
    }

    @PostMapping
    fun add(@ModelAttribute product: ProductAddRequest, model: Model): String {
        productService.save(product)
        model.addAttribute("products", productRepository.findAll())
        return "products/_table :: table"
    }

    @GetMapping("/search")
    fun searchPage(): String {
        return "products/search"
    }

    @GetMapping("/search/results")
    fun searchResults(@RequestParam query: String, model: Model): String {
        val products = if (query.isBlank()) {
            productRepository.findAll()
        } else {
            productRepository.searchByTitle(query)
        }
        model.addAttribute("products", products)
        return "products/_table :: table"
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long, model: Model): String {
        productRepository.deleteById(id)
        model.addAttribute("products", productRepository.findAll())
        return "products/_table :: table"
    }


    @GetMapping("/{id}/edit")
    fun editPage(@PathVariable id: Long, model: Model): String {
        val product = productRepository.findById(id)
            ?: throw IllegalArgumentException("Product not found")
        model.addAttribute("product", product)
        return "products/edit"
    }

    @PostMapping("/{id}/edit")
    fun update(
        @PathVariable id: Long,
        @ModelAttribute request: ProductEditRequest
    ): String {
        val existing = productRepository.findById(id)
            ?: throw IllegalArgumentException("Product not found")

        val updated = existing.copy(
            title = request.title,
            vendor = request.vendor,
            productType = request.productType,
            updatedAt = java.time.OffsetDateTime.now()
        )

        productRepository.update(updated)
        return "redirect:/products"
    }
}