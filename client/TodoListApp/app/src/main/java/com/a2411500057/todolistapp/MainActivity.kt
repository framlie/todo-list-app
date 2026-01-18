package com.a2411500057.todolistapp

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.net.URLEncoder


class MainActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnAdd: Button
    private lateinit var listView: ListView

    private val todoList = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>

    private val BASE_URL = "http://10.0.2.2/todo_app/api/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        btnAdd = findViewById(R.id.btnAdd)
        listView = findViewById(R.id.listView)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, todoList)
        listView.adapter = adapter

        fetchTodo()

        btnAdd.setOnClickListener {
            addTodo()
        }
    }

    // 🔽 GET DATA
    private fun fetchTodo() {
        Thread {
            try {
                val url = URL(BASE_URL + "get_todo.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connect()

                val response = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(response)
                val data = json.getJSONArray("data")

                todoList.clear()
                for (i in 0 until data.length()) {
                    val obj = data.getJSONObject(i)
                    val title = obj.getString("title")
                    val desc = obj.getString("description")
                    todoList.add("$title - $desc")
                }

                runOnUiThread {
                    adapter.notifyDataSetChanged()
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }

    // 🔼 POST DATA
    private fun addTodo() {
        val title = etTitle.text.toString()
        val desc = etDescription.text.toString()

        if (title.isEmpty()) {
            Toast.makeText(this, "Judul tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        Thread {
            try {
                val url = URL(BASE_URL + "add_todo.php")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true

                val postData =
                    "title=" + URLEncoder.encode(title, "UTF-8") +
                            "&description=" + URLEncoder.encode(desc, "UTF-8")

                conn.outputStream.write(postData.toByteArray())
                conn.outputStream.flush()

                val response = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(response)

                runOnUiThread {
                    Toast.makeText(
                        this,
                        json.getString("message"),
                        Toast.LENGTH_SHORT
                    ).show()

                    etTitle.text.clear()
                    etDescription.text.clear()
                    fetchTodo() // refresh list
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}