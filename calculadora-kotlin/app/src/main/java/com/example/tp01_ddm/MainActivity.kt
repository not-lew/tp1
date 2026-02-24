package com.example.tp01_ddm

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private var bufferDados: String = ""
    private lateinit var painelSaida: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        painelSaida = findViewById(R.id.tv_display)

        // Inicialização de componentes e listeners
        configurarAjustesSistema()
        mapearComponentesNumericos()
        vincularOperadores()
        estabelecerComandosEspeciais()
    }

    // --- MÉTODOS EMBARALHADOS ---

    private fun aplicarSimbolo(caractere: String) {
        bufferDados += caractere
        painelSaida.text = bufferDados
    }

    private fun vincularOperadores() {
        findViewById<Button>(R.id.btn_mais).setOnClickListener { aplicarSimbolo("+") }
        findViewById<Button>(R.id.btn_menos).setOnClickListener { aplicarSimbolo("-") }
        findViewById<Button>(R.id.btn_multiplica).setOnClickListener { aplicarSimbolo("*") }
        findViewById<Button>(R.id.btn_divide).setOnClickListener { aplicarSimbolo("/") }

        findViewById<Button>(R.id.btn_ponto).setOnClickListener {
            if (bufferDados.isNotEmpty() && bufferDados.last() !in listOf('+', '-', '*', '/')) {
                aplicarSimbolo(".")
            }
        }
    }

    private fun processarEquacao() {
        try {
            val elementosStr = bufferDados.split(Regex("[-+*/]")).map { it.trim() }
            val valoresNumericos = elementosStr.map { it.toDouble() }.toMutableList()
            val sinaisOperacao = bufferDados.filter { it in "+-*/" }.map { it.toString() }.toMutableList()

            // Ordem de precedência: Multiplicação e Divisão
            while (sinaisOperacao.contains("*") || sinaisOperacao.contains("/")) {
                var pos = sinaisOperacao.indexOf("*")
                if (pos == -1) pos = sinaisOperacao.indexOf("/")

                val v1 = valoresNumericos[pos]
                val v2 = valoresNumericos[pos + 1]

                val parcial = if (sinaisOperacao[pos] == "*") v1 * v2 else v1 / v2

                valoresNumericos[pos] = parcial
                valoresNumericos.removeAt(pos + 1)
                sinaisOperacao.removeAt(pos)
            }

            // Ordem de precedência: Soma e Subtração
            while (sinaisOperacao.contains("+") || sinaisOperacao.contains("-")) {
                var pos = sinaisOperacao.indexOf("+")
                if (pos == -1) pos = sinaisOperacao.indexOf("-")

                val v1 = valoresNumericos[pos]
                val v2 = valoresNumericos[pos + 1]

                val parcial = if (sinaisOperacao[pos] == "+") v1 + v2 else v1 - v2

                valoresNumericos[pos] = parcial
                valoresNumericos.removeAt(pos + 1)
                sinaisOperacao.removeAt(pos)
            }

            bufferDados = valoresNumericos[0].toString()
            painelSaida.text = bufferDados
        } catch (e: Exception) {
            painelSaida.text = "Erro"
            bufferDados = ""
        }
    }

    private fun estabelecerComandosEspeciais() {
        val gatilhoC = findViewById<Button>(R.id.btn_c)
        val gatilhoEqual = findViewById<Button>(R.id.btn_igual)
        val gatilhoDel = findViewById<Button>(R.id.btn_apagar)

        gatilhoC.setOnClickListener {
            bufferDados = ""
            painelSaida.text = "0"
        }

        gatilhoDel.setOnClickListener {
            if (bufferDados.isNotEmpty()) {
                bufferDados = bufferDados.dropLast(1)
                painelSaida.text = if (bufferDados.isEmpty()) "0" else bufferDados
            }
        }

        gatilhoEqual.setOnClickListener {
            if (bufferDados.isNotEmpty()) processarEquacao()
        }
    }

    private fun mapearComponentesNumericos() {
        val ids = listOf(
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9
        )

        ids.forEachIndexed { index, id ->
            findViewById<Button>(id).setOnClickListener {
                bufferDados += index.toString()
                painelSaida.text = bufferDados
            }
        }
    }

    private fun configurarAjustesSistema() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { visual, metrica ->
            val barras = metrica.getInsets(WindowInsetsCompat.Type.systemBars())
            visual.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            metrica
        }
    }
}