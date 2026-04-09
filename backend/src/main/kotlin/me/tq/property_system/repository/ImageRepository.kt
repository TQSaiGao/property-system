package me.tq.property_system.repository

import org.jooq.DSLContext
import org.springframework.stereotype.Repository

@Repository
class ImageRepository(private val dsl: DSLContext) {

    fun create(filename: String, url: String, size: Long?, contentType: String?): Long =
        dsl.resultQuery(
            "INSERT INTO images (filename, url, size, content_type) VALUES (?, ?, ?, ?) RETURNING id",
            filename, url, size, contentType
        ).fetchOne(0, Long::class.java)!!

    fun findUrlById(id: Long): String? =
        dsl.resultQuery("SELECT url FROM images WHERE id = ?", id)
            .fetchOne(0, String::class.java)
}
