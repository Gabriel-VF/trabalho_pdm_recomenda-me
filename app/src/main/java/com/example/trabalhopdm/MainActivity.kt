package com.example.trabalhopdm

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.trabalhopdm.ui.theme.TrabalhoPDMTheme


/*
O usuario informa: nome do filme ou serie, humor do momento, tempo disponivel e preferencias.
A IA de entregar: uma avaliacao sem spoilers, explicando ritmo, atmosfera, temas, para quem e
indicado e se combina com o momento infomado
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val sufixoPrompt = "Use resenhas reais sobre o filme e as informacoes presentes para avaliar se a midia seria apropriada para este usuario e de sua opiniao. Use tags HTML para toda formatacao"
        var textosEt = ""
        var preferenciasCb = ""
        var opcaoSelecionaSpinner = ""

        fun definirPreferencias(
            cbComedia: CheckBox,
            cbAcao: CheckBox,
            cbDrama: CheckBox,
            cbPlotTwist: CheckBox,
            cbFamilyFriendly: CheckBox
        ) {
            var stringRetorno: String = ""


            if (cbComedia.isChecked) {
                stringRetorno += " comedia"
            }
            if (cbAcao.isChecked) {
                stringRetorno += " acao"
            }
            if (cbDrama.isChecked) {
                stringRetorno += " drama"
            }
            if (cbPlotTwist.isChecked) {
                stringRetorno += " plot twist/misterio"
            }
            if (cbFamilyFriendly.isChecked) {
                stringRetorno += " family friendly"
            }

            preferenciasCb = stringRetorno

        }

        fun getPrompt(etPreferencias: EditText, etTitulo: EditText, etHumor: EditText): String {
            println("Coletando titulo")
            var titulo: String = etTitulo.text.toString()
            println("Coletando humor")
            var humor: String = etHumor.text.toString()
            println("Coletando preferencias extras")
            var preferenciasExtras = etPreferencias.text.toString()
            println("Finalizando prompt")
            var prompt: String = """
            Um usuario quer saber sobre o filme/serie de titulo: $titulo
            Estas sao as preferecias do usuario para agora: $preferenciasCb
            O usuario tem este tempo disponivel: $opcaoSelecionaSpinner
            Humor atual do usuario: $humor
            Informacoes extras do usuario: $preferenciasExtras
            
            $sufixoPrompt
            
        """.trimIndent()

            println("Retornando prompt")
            return prompt
        }

        fun checarCamposObrigatorios(etTitulo: TextView, etHumor: TextView) : Boolean {
            var tudoCerto: Boolean = true
            if (etTitulo.text.toString().isBlank()) {
                etTitulo.setError("Campo obrigatorio")
                tudoCerto = false
            }
            if (etHumor.text.toString().isBlank()) {
                etHumor.setError("Campo obrigatorio")
                tudoCerto = false
            }
            return tudoCerto
        }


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
        setContentView(R.layout.main_activity)

        var cbComedia = findViewById<CheckBox>(R.id.cbComedia)
        var cbAcao = findViewById<CheckBox>(R.id.cbAcao)
        var cbDrama = findViewById<CheckBox>(R.id.cbDrama)
        var cbPlotTwist = findViewById<CheckBox>(R.id.cbPlotTwist)
        var cbFamilyFriendly = findViewById<CheckBox>(R.id.cbFamilyFriendly)
        var botaoPrompt = findViewById<Button>(R.id.btnPrompt)
        var etTitulo = findViewById<EditText>(R.id.etTitulo)
        var etHumor = findViewById<EditText>(R.id.etHumor)
        var etPreferencias = findViewById<EditText>(R.id.etPreferencias)

        var spTempo = findViewById<Spinner>(R.id.spTempo)

        spTempo.onItemSelectedListener
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.spTempo,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spTempo.adapter = adapter
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spTempo.adapter = adapter


        spTempo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                opcaoSelecionaSpinner = parent.getItemAtPosition(position) as String
            }


            override fun onNothingSelected(parent: AdapterView<*>) {
                // fazer nada
            }
        }


        botaoPrompt.setOnClickListener {
            if (checarCamposObrigatorios(etTitulo, etHumor)) {
                println("[MONTANDO PROMPT]")
                definirPreferencias(cbComedia, cbAcao, cbDrama, cbPlotTwist, cbFamilyFriendly)
                val prompt = getPrompt(etPreferencias, etTitulo, etHumor)
                println("[PROMPT MONTADO]")
                println("Prompt:\n$prompt")
                println("Mudando de intent...")
                val intent = Intent(this, ResultadoActivity::class.java)
                intent.putExtra("prompt", prompt)
                startActivity(intent)
            }
        }


    }

}
