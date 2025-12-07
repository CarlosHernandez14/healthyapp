package com.example.healthyapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import com.example.healthyapp.data.remote.dto.LoginRequest
import com.example.healthyapp.data.remote.dto.TokenResponse
import com.example.healthyapp.data.remote.api.ApiClient
import com.example.healthyapp.util.TokenStore
import android.content.Intent
import com.example.healthyapp.ui.patients.PatientsActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etUser: EditText
    private lateinit var etPass: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etUser = findViewById(R.id.etUser)
        etPass = findViewById(R.id.etPass)
        btnLogin = findViewById(R.id.btnLogin)
        tvResult = findViewById(R.id.tvResult)

        // Valores por defecto para probar rápido:
        etUser.setText("admin")
        etPass.setText("admin123")

        btnLogin.setOnClickListener {
            doLogin(etUser.text.toString(), etPass.text.toString())
        }
    }

    private fun doLogin(username: String, password: String) {
        tvResult.text = "Autenticando..."
        val call: Call<TokenResponse> = ApiClient.api.login(LoginRequest(username, password))
        call.enqueue(object : Callback<TokenResponse> {
            override fun onResponse(call: Call<TokenResponse>, response: Response<TokenResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        TokenStore.save(this@MainActivity, body.access, body.refresh)
                        TokenStore.setUsername(this@MainActivity, username)
                        tvResult.text = "Login OK. Token guardado."
                        startActivity(Intent(this@MainActivity, PatientsActivity::class.java))
                        finish()
                    } else {
                        tvResult.text = "Respuesta vacía del servidor."
                    }
                } else {
                    // Avoid calling errorBody()?.string() on main thread in production; okay for quick debug.
                    tvResult.text = "Error ${response.code()}: ${response.errorBody()?.string()}"
                }
            }

            override fun onFailure(call: Call<TokenResponse>, t: Throwable) {
                tvResult.text = "Fallo de red: ${t.localizedMessage}"
            }
        })
    }
}
