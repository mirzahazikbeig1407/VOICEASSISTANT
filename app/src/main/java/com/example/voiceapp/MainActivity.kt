package com.example.voiceapp
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    // NEW ENDPOINT
    private val url = "https://api.openai.com/v1/chat/completions"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var query by remember { mutableStateOf("") }
            var responseText by remember { mutableStateOf("") }

            val queue: RequestQueue = Volley.newRequestQueue(this)

            Surface(
                modifier = Modifier.fillMaxSize()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {

                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                        },
                        label = {
                            Text("Enter your query")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {

                            if (query.isNotEmpty()) {

                                responseText = "Please wait..."

                                // NEW JSON BODY
                                val jsonObject = JSONObject()

                                jsonObject.put("model", "gpt-3.5-turbo")

                                val messages = JSONArray()

                                val message = JSONObject()
                                message.put("role", "user")
                                message.put("content", query)

                                messages.put(message)

                                jsonObject.put("messages", messages)

                                val request = object : JsonObjectRequest(
                                    Request.Method.POST,
                                    url,
                                    jsonObject,

                                    Response.Listener { response ->

                                        try {

                                            // NEW RESPONSE PARSING
                                            val answer = response
                                                .getJSONArray("choices")
                                                .getJSONObject(0)
                                                .getJSONObject("message")
                                                .getString("content")

                                            responseText = answer

                                        } catch (e: Exception) {

                                            responseText = "Parsing Error"

                                            Log.e("PARSE_ERROR", e.toString())
                                        }
                                    },

                                    Response.ErrorListener { error ->

                                        responseText = "API Error"

                                        Log.e("API_ERROR", error.toString())
                                    }

                                ) {

                                    override fun getHeaders(): MutableMap<String, String> {

                                        val headers = HashMap<String, String>()

                                        headers["Content-Type"] =
                                            "application/json"

                                        headers["Authorization"] =
                                            "Bearer"
                                        return headers
                                    }
                                }

                                request.retryPolicy = object : RetryPolicy {

                                    override fun getCurrentTimeout(): Int {
                                        return 50000
                                    }

                                    override fun getCurrentRetryCount(): Int {
                                        return 50000
                                    }

                                    override fun retry(error: VolleyError?) {

                                    }
                                }

                                queue.add(request)

                            } else {

                                Toast.makeText(
                                    this@MainActivity,
                                    "Please enter query",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text("Send")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Response:",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = responseText)
                }
            }
        }
    }
}