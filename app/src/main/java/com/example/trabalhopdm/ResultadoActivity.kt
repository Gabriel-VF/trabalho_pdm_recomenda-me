package com.example.trabalhopdm

import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.text.htmlEncode
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.trabalhopdm.R.id
import com.example.trabalhopdm.ui.theme.TrabalhoPDMTheme
import com.google.firebase.Firebase
import com.google.firebase.ai.FirebaseAI
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.launch



class ResultadoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrabalhoPDMTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    // BakingScreen()
                }
            }
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_resultado)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val barraProgresso = findViewById<ProgressBar>(id.barra_progresso_id)
        barraProgresso.visibility = View.VISIBLE
        val textoCarregamento = findViewById<TextView>(id.tv_carregamento_id)
        val edtResposta = findViewById<TextView>(id.edt_respota_id)
        val intent = getIntent()
        var prompt = intent.getStringExtra("prompt").toString()

//        edtResposta.text = prompt

        lifecycleScope.launch {
            try {
                val modelo = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel("gemini-3.1-flash-lite")
                var resposta = modelo.generateContent(prompt)
                val respostaTexto = resposta.text?.trim().orEmpty()
                edtResposta.setText(Html.fromHtml(respostaTexto))
                barraProgresso.visibility = View.GONE
                textoCarregamento.text = "Respota recebida!"
            } catch (e: Exception) {
                barraProgresso.visibility = View.GONE
                textoCarregamento.text = "Ocorreu um erro"
                edtResposta.setText(e.message)
            }
        }

    }
}