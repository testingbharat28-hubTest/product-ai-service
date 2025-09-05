package com.example.repository

import com.example.model.Product
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.time.OffsetDateTime

@Repository
class ProductRepository(
    private val jdbcClient: JdbcClient,
    private val jdbcTemplate: JdbcTemplate
) {

    private fun mapRow(rs: ResultSet, rowNum: Int): Product =
        Product(
            id = rs.getLong("id"),
            title = rs.getString("title"),
            vendor = rs.getString("vendor"),
            productType = rs.getString("product_type"),
            createdAt = rs.getObject("created_at", OffsetDateTime::class.java),
            updatedAt = rs.getObject("updated_at", OffsetDateTime::class.java)
        )

    fun findAll(): List<Product> =
        jdbcClient.sql("SELECT * FROM products ORDER BY created_at DESC")
            .query(this::mapRow)
            .list()


    fun findById(productId: Long): Product? =
        jdbcClient.sql("SELECT * FROM products WHERE id = :id")
            .param("id",productId)
            .query(this::mapRow)
            .single()


    fun save(product: Product): Product {
        val id = jdbcClient.sql(
            """
            INSERT INTO products (title, vendor, product_type, created_at, updated_at)
            VALUES (:title, :vendor, :product_type, :created_at, :updated_at)
            RETURNING id
            """
        )
            .param("title", product.title)
            .param("vendor", product.vendor)
            .param("product_type", product.productType)
            .param("created_at", product.createdAt)
            .param("updated_at", product.updatedAt)
            .query { rs, _ -> rs.getLong("id") }
            .single()

        return product.copy(id = id)
    }


    fun saveAllBatch(products: List<Product>) {
        if (products.isEmpty()) return

        val sql = """
            INSERT INTO products (id, title, vendor, product_type, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?)
        """

        jdbcTemplate.batchUpdate(
            sql,
            products,
            100 // batch size
        ) { ps, product ->
            ps.setLong(1, product.id)
            ps.setString(2, product.title)
            ps.setString(3, product.vendor)
            ps.setString(4, product.productType)
            ps.setObject(5, product.createdAt)
            ps.setObject(6, product.updatedAt)
        }
    }

    fun update(product: Product): Int =
        jdbcClient.sql(
            """
                UPDATE products
                SET title = :title, vendor = :vendor, product_type = :product_type, updated_at = :updated_at
                WHERE id = :id
                """
            )
            .param("id", product.id)
            .param("title", product.title)
            .param("vendor", product.vendor)
            .param("product_type", product.productType)
            .param("updated_at", product.updatedAt) // <-- pass OffsetDateTime here
            .update()

    fun deleteById(id: Long): Int =
        jdbcClient.sql("DELETE FROM products WHERE id = :id")
            .param("id", id)   // <-- specify the parameter name
            .update()



    fun deleteAll(){
        jdbcClient.sql("TRUNCATE TABLE products CASCADE;").update()
    }


    fun findByTitleLike(keyword: String): List<Product> =
        jdbcClient.sql(
            """
            SELECT * FROM products
            WHERE LOWER(title) LIKE LOWER(:kw)
            ORDER BY created_at DESC
            """
            )
            .param("kw", "%$keyword%")
            .query(this::mapRow)
            .list()

}
