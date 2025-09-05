package com.example.controller

import com.example.dto.ProductAddRequest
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

    // Main page (renders header, button, empty #table area, add form)
    @GetMapping
    fun index(model: Model): String {
        return "products/index"
    }

    // Returns the table fragment (HTMX swaps this into #table)
    @GetMapping("/table")
    fun table(model: Model): String {
        val products = productRepository.findAll()
        model.addAttribute("products", products)
        return "products/_table :: table"
    }

    // Add new product via HTMX POST; returns updated table fragment
    @PostMapping
    fun add(@ModelAttribute product: ProductAddRequest, model: Model): String {
        productService.save(product)
        model.addAttribute("products", productRepository.findAll())
        return "products/_table :: table"
    }

    @GetMapping("/{id}/edit")
    fun editForm(@PathVariable id: Long, model: Model): String {
        val product = productRepository.findById(id)
        model.addAttribute("product", product)
        return "products/edit"
    }

    @PostMapping("/{id}/edit")
    fun edit(@PathVariable id: Long, @ModelAttribute product: ProductAddRequest): String {
        productService.update(id,product)
        return "redirect:/products"
    }

    // Delete via HTMX call, returns updated table
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long, model: Model): String {

        productRepository.deleteById(id)
        model.addAttribute("products", productRepository.findAll())
        return "products/_table :: table"
    }


    // Navigate to search page
    @GetMapping("/search")
    fun searchPage(): String {
        return "products/search"
    }

    // Live search results (returns only the table fragment)
    @GetMapping("/search/results")
    fun searchResults(@RequestParam query: String?, model: Model): String {
        val results = if (query.isNullOrBlank()) {
            productRepository.findAll()
        } else {
            productRepository.findByTitleLike(query)
        }
        model.addAttribute("products", results)
        return "products/_table :: table"
    }




}