package com.example.repository

import com.example.model.Variant
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import java.sql.ResultSet
import java.time.OffsetDateTime

@Service

class VariantRepository(
    private val jdbcClient: JdbcClient,
    private val jdbcTemplate: JdbcTemplate
) {

    private fun mapRow(rs: ResultSet, rowNum: Int): Variant =
        Variant(
            id = rs.getLong("id"),
            productId = rs.getLong("product_id"),
            sku = rs.getString("sku"),
            title = rs.getString("title"),
            option1 = rs.getString("option_1"),
            option2 = rs.getString("option_2"),
            available = rs.getBoolean("available"),
            price = rs.getDouble("price"),
            createdAt = rs.getObject("created_at", OffsetDateTime::class.java),
        )

    fun findAllByProduct(productId: Long): List<Variant> =
        jdbcClient.sql("SELECT * FROM product_variants WHERE product_id = :product_id")
            .param(productId)
            .query(this::mapRow)
            .list()

    fun findById(id: Long): Variant? =
        jdbcClient.sql("SELECT * FROM product_variants WHERE id = :id")
            .param(id)
            .query(this::mapRow)
            .single()

    fun save(variant: Variant): Variant {
        val id = jdbcClient.sql(
            """
            INSERT INTO product_variants (product_id, sku, title, option_1, option_2, available, price_cents, created_at)
            VALUES (:product_id, :sku, :title, :option_1, :option_2, :available, :price_cents, :created_at)
            RETURNING id
            """
        )
            .param("product_id", variant.productId)
            .param("sku", variant.sku)
            .param("title", variant.title)
            .param("option_1", variant.option1)
            .param("option_2", variant.option2)
            .param("available", variant.available)
            .param("price", variant.price)
            .param("created_at", variant.createdAt)
            .query { rs, _ -> rs.getLong("id") }
            .single()

        return variant.copy(id = id)
    }

    fun saveAllBatch(variants: List<Variant>) {
        val sql = """
            INSERT INTO product_variants
            (id, product_id, sku, title, option_1, option_2, available, price, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """

        jdbcTemplate.batchUpdate(
            sql,
            variants,
            100 // batch size
        ) { ps, variants ->
            ps.setLong(1, variants.id)
            ps.setLong(2, variants.productId)
            ps.setString(3, variants.sku)
            ps.setString(4, variants.title)
            ps.setString(5, variants.option1)
            ps.setString(6, variants.option2)
            ps.setBoolean(7, variants.available)
            ps.setDouble(8, variants.price)
            ps.setObject(9, variants.createdAt)
        }
    }

//    fun update(variant: Variant): Int =
//        jdbcClient.sql(
//            """
//            UPDATE product_variants
//            SET sku = :sku, title = :title, option_1 = :option_1, option_2 = :option_2,
//                available = :available, price_cents = :price_cents
//            WHERE id = :id
//            """
//        )
//            .param("id", variant.id)
//            .param("sku", variant.sku)
//            .param("title", variant.title)
//            .param("option_1", variant.option_1)
//            .param("option_2", variant.option_2)
//            .param("available", variant.available)
//            .param("price_cents", variant.price_cents)
//            .update()

    fun deleteById1(id: Long): Int =
        jdbcClient.sql("DELETE FROM product_variants WHERE id = :id")
            .param(id)
            .update()

    fun deleteAll(){
        jdbcClient.sql("TRUNCATE product_variants").update()
    }
}
