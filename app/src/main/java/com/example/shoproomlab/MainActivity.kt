package com.example.shoproomlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.shoproomlab.console.Console
import com.example.shoproomlab.data.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = AppDatabase.getInstance(applicationContext)

        val script = listOf(
            "add category Электроника",
            "add category Продукты",
            "add product 1 Смартфон 25000.0 5 IN_STOCK",
            "add product 1 Наушники 3500.0 10 IN_STOCK",
            "add product 2 Молоко 80.0 20 IN_STOCK",
            "addmany 2",
            "list category",
            "list product",
            "find 1 5000.0",
            "stat",
            "join",
            "flow",
            "update product 1 27000.0",
            "delete product 2",
            "list product",
            "stat",

            "add product",
            "add product abc Молоко 80.0 10 IN_STOCK",
            "update product 999 100.0",
            "delete product 999",
            "find 1",

            "compare"
        )

        lifecycleScope.launch(Dispatchers.IO) {
            Console(db).run(script)
        }
    }
}