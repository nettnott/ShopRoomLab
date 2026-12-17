package com.example.shoproomlab.console

import android.util.Log
import com.example.shoproomlab.data.database.AppDatabase
import com.example.shoproomlab.data.entity.Category
import com.example.shoproomlab.data.entity.Product
import com.example.shoproomlab.data.entity.ProductStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.system.measureTimeMillis
import androidx.room.withTransaction

class Console(private val db: AppDatabase) {
    private val tag = "ROOM_LAB"

    suspend fun run(script: List<String>) {
        for (line in script) {
            Log.d(tag, "> $line")
            try {
                execute(line)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка: ${e.message}")
            }
        }
    }

    private suspend fun execute(line: String) {
        val parts = line.trim().split(" ")
        if (parts.isEmpty()) return
        when (parts[0]) {
            "add" -> handleAdd(parts)
            "addmany" -> handleAddMany(parts)
            "update" -> handleUpdate(parts)
            "delete" -> handleDelete(parts)
            "list" -> handleList(parts)
            "find" -> handleFind(parts)
            "stat" -> handleStat()
            "join" -> handleJoin()
            "flow" -> handleFlow()
            "compare" -> handleCompare()
            else -> Log.d(tag, "Неизвестная команда")
        }
    }

    private suspend fun handleAdd(parts: List<String>) {
        if (parts.size < 2) { Log.d(tag, "add: не хватает аргументов"); return }
        when (parts[1]) {
            "category" -> {
                val title = parts.drop(2).joinToString(" ")
                if (title.isBlank()) { Log.d(tag, "Пустое имя категории"); return }
                val id = db.categoryDao().insert(Category(title = title))
                Log.d(tag, "Категория добавлена, id=$id")
            }
            "product" -> {
                if (parts.size < 7) { Log.d(tag, "product: нужно 5 аргументов"); return }
                val categoryId = parts[2].toLongOrNull() ?: run { Log.d(tag, "categoryId — не число"); return }
                val name = parts[3]
                val price = parts[4].toDoubleOrNull() ?: run { Log.d(tag, "price — не число"); return }
                val quantity = parts[5].toIntOrNull() ?: run { Log.d(tag, "quantity — не число"); return }
                val status = try { ProductStatus.valueOf(parts[6]) } catch (e: Exception) {
                    Log.d(tag, "Неверный статус"); return
                }
                val id = db.productDao().insert(
                    Product(categoryId = categoryId, name = name, price = price, quantity = quantity, status = status)
                )
                Log.d(tag, "Товар добавлен, id=$id")
            }
            else -> Log.d(tag, "add: неизвестный тип (${parts[1]})")
        }
    }

    private suspend fun handleAddMany(parts: List<String>) {
        val categoryId = parts.getOrNull(1)?.toLongOrNull() ?: run { Log.d(tag, "addmany: нужен categoryId"); return }
        val items = listOf(
            Product(categoryId = categoryId, name = "Хлеб", price = 50.0, quantity = 20, status = ProductStatus.IN_STOCK),
            Product(categoryId = categoryId, name = "Молоко", price = 80.0, quantity = 15, status = ProductStatus.IN_STOCK),
            Product(categoryId = categoryId, name = "Сыр", price = 350.0, quantity = 0, status = ProductStatus.OUT_OF_STOCK)
        )
        db.withTransaction { db.productDao().insertAll(items) }
        Log.d(tag, "Транзакция: добавлено ${items.size} товаров")
    }

    private suspend fun handleUpdate(parts: List<String>) {
        if (parts.size < 4) { Log.d(tag, "update: нужно update product <id> <price>"); return }
        val id = parts[2].toLongOrNull() ?: run { Log.d(tag, "id — не число"); return }
        val newPrice = parts[3].toDoubleOrNull() ?: run { Log.d(tag, "price — не число"); return }
        val existing = db.productDao().getById(id)
        if (existing == null) { Log.d(tag, "Товар id=$id не найден"); return }
        db.productDao().update(existing.copy(price = newPrice))
        Log.d(tag, "Товар id=$id обновлён, новая цена=$newPrice")
    }

    private suspend fun handleDelete(parts: List<String>) {
        if (parts.size < 3) { Log.d(tag, "delete: нужно delete product <id>"); return }
        val id = parts[2].toLongOrNull() ?: run { Log.d(tag, "id — не число"); return }
        val existing = db.productDao().getById(id)
        if (existing == null) { Log.d(tag, "Товар id=$id не найден"); return }
        db.productDao().delete(existing)
        Log.d(tag, "Товар id=$id удалён")
    }

    private suspend fun handleList(parts: List<String>) {
        val type = parts.getOrNull(1) ?: "product"
        when (type) {
            "category" -> {
                val list = db.categoryDao().getAll()
                Log.d(tag, "Категории (${list.size}):")
                list.forEach { Log.d(tag, "  $it") }
            }
            "product" -> {
                val all = db.productDao().getAll()
                val filtered = all.filter { it.status == ProductStatus.IN_STOCK }
                val sorted = filtered.sortedByDescending { it.price }
                val mapped = sorted.map { "[${it.name}] ${it.price}₽ × ${it.quantity} шт (${it.status})" }
                Log.d(tag, "Товары в наличии, по убыванию цены (${mapped.size}):")
                mapped.forEach { Log.d(tag, "  $it") }
            }
            else -> Log.d(tag, "list: неизвестный тип")
        }
    }

    private suspend fun handleFind(parts: List<String>) {
        if (parts.size < 3) { Log.d(tag, "find: нужно find <categoryId> <minPrice>"); return }
        val categoryId = parts[1].toLongOrNull() ?: run { Log.d(tag, "categoryId — не число"); return }
        val minPrice = parts[2].toDoubleOrNull() ?: run { Log.d(tag, "minPrice — не число"); return }
        val result = db.productDao().findExpensiveInCategory(categoryId, minPrice)
        Log.d(tag, "Товары дороже $minPrice в категории $categoryId (${result.size}):")
        result.forEach { Log.d(tag, "  $it") }
    }

    private suspend fun handleStat() {
        val total = db.productDao().totalStockCost() ?: 0.0
        val count = db.productDao().count()
        val catCount = db.categoryDao().count()
        Log.d(tag, "Статистика: категорий=$catCount, товаров=$count, суммарная стоимость склада=$total ₽")
    }

    private suspend fun handleJoin() {
        val list = db.productDao().getProductsWithCategory()
        Log.d(tag, "JOIN: товары + категории (${list.size}):")
        list.forEach { Log.d(tag, "  [${it.categoryName}] ${it.productName} — ${it.price}₽, шт: ${it.quantity}") }
    }

    private suspend fun handleFlow() {
        val list = withTimeoutOrNull(1000) { db.productDao().getAllFlow().first() } ?: emptyList()
        Log.d(tag, "Flow: получили ${list.size} товаров")
    }

    private suspend fun handleCompare() {
        Log.d(tag, "=== ЭТАП 7: сравнение способов find на 1000+ записях ===")

        val catId = db.categoryDao().insert(Category(title = "Полигон"))
        Log.d(tag, "Категория-полигон id=$catId")

        val bulk = (1..1200).map { i ->
            Product(
                categoryId = catId,
                name = "Товар_$i",
                price = (i * 10.0),
                quantity = i % 100,
                status = if (i % 3 == 0) ProductStatus.DISCOUNTED else ProductStatus.IN_STOCK
            )
        }
        db.productDao().insertBulk(bulk)
        Log.d(tag, "Вставлено ${bulk.size} товаров")

        val threshold = 5000.0

        val time1 = measureTimeMillis {
            val all = db.productDao().getAll()
            val result = all.filter { it.categoryId == catId && it.price > threshold }
            Log.d(tag, "Способ 1 (лямбда): найдено ${result.size} товаров")
        }
        Log.d(tag, "Способ 1 время: ${time1} мс")

        val time2 = measureTimeMillis {
            val result = db.productDao().findExpensiveInCategory(catId, threshold)
            Log.d(tag, "Способ 2 (@Query): найдено ${result.size} товаров")
        }
        Log.d(tag, "Способ 2 время: ${time2} мс")

        Log.d(tag, "Вывод: @Query быстрее, т.к. фильтрация идёт в базе, а не в памяти")
    }
}