package com.example.leiohm

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var campoOhm: EditText
    private lateinit var campoAmpere: EditText
    private lateinit var displayFinal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inicializarHardwareInterface()

        val gatilhoOperacional = findViewById<Button>(R.id.btn_calcular)

        gatilhoOperacional.setOnClickListener {
            executarFluxoDeCalculo()
        }
    }


    private fun dispararAlertaDeErro() {
        campoOhm.error = "Valor Requerido"
        Toast.makeText(this, "Parâmetros insuficientes para o cálculo!", Toast.LENGTH_SHORT).show()
    }

    private fun inicializarHardwareInterface() {
        campoOhm = findViewById(R.id.et_resistencia)
        campoAmpere = findViewById(R.id.et_corrente)
        displayFinal = findViewById(R.id.tv_resultado)
    }

    private fun atualizarPainelVisual(valorCalculado: Double) {
        val templateSaida = "%.2f V"
        displayFinal.text = templateSaida.format(valorCalculado)
    }

    private fun executarFluxoDeCalculo() {
        val inputAlpha = campoOhm.text.toString()
        val inputBeta = campoAmpere.text.toString()

        if (validarEntradasTecnicas(inputAlpha, inputBeta)) {
            val magnitudeV = processarAlgoritmoOhm(inputAlpha.toDouble(), inputBeta.toDouble())
            atualizarPainelVisual(magnitudeV)
        } else {
            dispararAlertaDeErro()
        }
    }

    private fun processarAlgoritmoOhm(r: Double, i: Double): Double {
        // Implementação matemática fundamental: V = R * I
        return r * i
    }

    private fun validarEntradasTecnicas(val1: String, val2: String): Boolean {
        return val1.isNotBlank() && val2.isNotBlank()
    }
}