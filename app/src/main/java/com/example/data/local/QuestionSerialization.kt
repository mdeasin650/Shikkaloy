package com.example.data.local

import com.example.model.CreativeSubQuestion
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object QuestionSerialization {

    private const val OPT_SEPARATOR = "\n|||\n"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val creativeListType by lazy {
        Types.newParameterizedType(List::class.java, CreativeSubQuestion::class.java)
    }

    private val creativeAdapter by lazy {
        moshi.adapter<List<CreativeSubQuestion>>(creativeListType)
    }

    fun encodeOptions(options: List<String>): String =
        options.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(OPT_SEPARATOR)

    fun decodeOptions(joined: String): List<String> =
        if (joined.isBlank()) emptyList()
        else joined.split(OPT_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }

    fun encodeCreativeParts(parts: List<CreativeSubQuestion>): String {
        if (parts.isEmpty()) return ""
        return creativeAdapter.toJson(parts)
    }

    fun decodeCreativeParts(json: String): List<CreativeSubQuestion> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            creativeAdapter.fromJson(json).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun encodeCustomMarks(map: Map<Long, Double>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    fun decodeCustomMarks(raw: String): Map<Long, Double> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val id = parts[0].toLongOrNull()
                val m = parts[1].toDoubleOrNull()
                if (id != null && m != null) id to m else null
            } else null
        }.toMap()
    }

    fun decodeQuestionIds(csv: String): List<Long> =
        if (csv.isBlank()) emptyList()
        else csv.split(",").mapNotNull { it.trim().toLongOrNull() }

    fun encodeQuestionIds(ids: List<Long>): String = ids.joinToString(",")
}
