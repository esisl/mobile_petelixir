package ru.com.overnetextention.petelixir

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnSend: Button

    // URL вашего сервера. Замените IP, если он изменился.
    private val apiUrl = "http://87.117.11.73:8080/api/devices/1/telemetry"

    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        btnSend = findViewById(R.id.btnSendTelemetry)

        btnSend.setOnClickListener {
            sendTelemetry()
        }
    }

    private fun sendTelemetry() {
        tvStatus.text = "Статус: Отправка..."
        btnSend.isEnabled = false

        val jsonBody = """
            {
                "temperature": 26.5,
                "battery": 85
            }
        """.trimIndent()

        // ДОБАВЛЕНО: Вывод в Logcat перед отправкой
        Log.d("PetelixirDebug", "Отправка запроса на URL: $apiUrl")
        Log.d("PetelixirDebug", "Тело запроса: $jsonBody")

        val requestBody = jsonBody.toRequestBody(JSON)
        val request = Request.Builder()
            .url(apiUrl)
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                Log.e("PetelixirDebug", "Ошибка сети: ${e.message}", e) // ДОБАВЛЕНО
                runOnUiThread {
                    tvStatus.text = "Статус: Ошибка сети"
                    btnSend.isEnabled = true
                    Toast.makeText(this@MainActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: okhttp3.Call, response: Response) {
                Log.d("PetelixirDebug", "Ответ сервера: код ${response.code}, тело: ${response.body?.string()}") // ДОБАВЛЕНО
                runOnUiThread {
                    if (response.isSuccessful) {
                        tvStatus.text = "Статус: Успешно!"
                        Toast.makeText(this@MainActivity, "Данные сохранены", Toast.LENGTH_SHORT).show()
                    } else {
                        tvStatus.text = "Статус: Ошибка сервера (${response.code})"
                        Toast.makeText(this@MainActivity, "Ошибка: ${response.code}", Toast.LENGTH_LONG).show()
                    }
                    btnSend.isEnabled = true
                }
            }
        })
    }
    /*
    private fun sendTelemetry() {
        tvStatus.text = "Статус: Отправка..."
        btnSend.isEnabled = false

        // Формируем JSON-тело запроса
        val jsonBody = """
            {
                "temperature": 26.5,
                "battery": 85
            }
        """.trimIndent()

        val requestBody = jsonBody.toRequestBody(JSON)
        val request = Request.Builder()
            .url(apiUrl)
            .post(requestBody)
            .build()

        // Выполняем запрос асинхронно
        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                // Этот код выполнится в фоновом потоке, обновляем UI через runOnUiThread
                runOnUiThread {
                    tvStatus.text = "Статус: Ошибка сети"
                    btnSend.isEnabled = true
                    Toast.makeText(this@MainActivity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: okhttp3.Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        tvStatus.text = "Статус: Успешно отправлено!"
                        Toast.makeText(this@MainActivity, "Данные сохранены на сервере", Toast.LENGTH_SHORT).show()
                    } else {
                        tvStatus.text = "Статус: Ошибка сервера (${response.code})"
                        Toast.makeText(this@MainActivity, "Ошибка сервера: ${response.code}", Toast.LENGTH_LONG).show()
                    }
                    btnSend.isEnabled = true
                }
            }
        })
    }
     */
}