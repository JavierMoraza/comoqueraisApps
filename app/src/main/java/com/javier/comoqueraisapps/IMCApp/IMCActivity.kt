package com.javier.comoqueraisapps.IMCApp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button // Import sin usar en esta clase
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.slider.RangeSlider
import com.javier.comoqueraisapps.R
import java.text.DecimalFormat

class IMCActivity : AppCompatActivity() {

    // Variables de estado interno de la pantalla con valores iniciales por defecto
    private var isMaleSelected: Boolean = true
    private var isFemaleSelected: Boolean = false
    private var currentWeight: Int = 70
    private var currentAge: Int = 18
    private var curretnHeight: Int = 120 // (Errata en el nombre de la variable: 'curretnHeight')

    // Declaración de las vistas del XML mediante 'lateinit var' (se inicializan en initComponents)
    // En este ejercicio se usa el método tradicional findViewById en lugar de View Binding
    private lateinit var viewMale: CardView
    private lateinit var viewFemale: CardView
    private lateinit var tvHeight: TextView
    private lateinit var rsHeight: RangeSlider // Componente de Material Design para seleccionar rangos/valores
    private lateinit var tvWeight: TextView
    private lateinit var btnSubstractWeight: CardView
    private lateinit var btnAddWeight: CardView
    private lateinit var tvAge: TextView
    private lateinit var btnSubstractAge: CardView
    private lateinit var btnAddAge: CardView
    private lateinit var btnCalculate: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el diseño por detrás de las barras del sistema (hora, batería, gestos)
        enableEdgeToEdge()

        // Asocia esta Activity con su diseño XML (activity_imc.xml)
        setContentView(R.layout.activity_imc)

        // Aplica padding al contenedor raíz (R.id.main) para respetar los márgenes de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Vincula todas las vistas del XML con las variables Kotlin
        initComponents()
        // 2. Configura todos los eventos de interacción del usuario
        initListeners()
        // 3. Muestra en pantalla los valores iniciales de peso (70) y edad (18)
        setWeight()
        setAge()
    }

    // Busca cada componente por su ID en el layout XML
    private fun initComponents() {
        viewMale = findViewById<CardView>(R.id.viewMale)
        viewFemale = findViewById<CardView>(R.id.viewFemale)
        tvHeight = findViewById(R.id.tvHeight)
        rsHeight = findViewById(R.id.rsHeight)
        tvWeight = findViewById(R.id.tvWeight)
        btnSubstractWeight = findViewById(R.id.viewMenosPeso)
        btnAddWeight = findViewById(R.id.viewMasPeso)
        tvAge = findViewById(R.id.tvAge)
        btnSubstractAge = findViewById(R.id.viewMenosEdad)
        btnAddAge = findViewById(R.id.viewMasEdad)
        btnCalculate = findViewById(R.id.btnCalculate)
    }

    // Registra los listeners de clic y de cambio de valor en los controles
    private fun initListeners() {
        // Selección excluyente de sexo (Male / Female)
        viewMale.setOnClickListener { setComponentColorMale() }
        viewFemale.setOnClickListener { setComponentColorFemale() }

        // Listener específico de RangeSlider (Material Components):
        // Recibe 3 parámetros: (slider, value, fromUser).
        // Los que no se usan se sustituyen por guion bajo '_' (convención estándar en Kotlin).
        rsHeight.addOnChangeListener { _, value, _ ->
            // DecimalFormat("#") elimina los decimales del Float 'value' redondeándolo a entero
            val df = DecimalFormat("#")
            curretnHeight = df.format(value).toInt()
            tvHeight.text = "$curretnHeight cm"
        }

        // Botones de incremento y decremento de peso
        btnSubstractWeight.setOnClickListener {
            currentWeight--
            setWeight()
        }
        btnAddWeight.setOnClickListener {
            currentWeight++
            setWeight()
        }

        // Botones de incremento y decremento de edad
        btnSubstractAge.setOnClickListener {
            currentAge--
            setAge()
        }
        btnAddAge.setOnClickListener {
            currentAge++
            setAge()
        }

        // Al pulsar Calcular: obtiene el IMC, lo registra en Logcat y navega a la pantalla de resultado
        btnCalculate.setOnClickListener {
            val result = calculateIMC()
            Log.i("IMC", "EL IMC ES $result")
            navegateToResult(result)
        }
    }

    // Crea un Intent explícito y envía el resultado numérico (Double) hacia ResultActivity
    private fun navegateToResult(result: Double) {
        val intent = Intent(this, ResultActivity::class.java)
        // putExtra acepta directamente tipos primitivos como Double (en ResultActivity se leerá con getDoubleExtra)
        intent.putExtra("imc", result)
        startActivity(intent)
    }

    // Calcula la fórmula del IMC = peso (kg) / altura (m)^2 y la devuelve redondeada a 2 decimales
    private fun calculateIMC(): Double {
        val df = DecimalFormat("#.##")
        // Convierte la altura de centímetros a metros (/ 100) y la eleva al cuadrado con Math.pow(base, exponente)
        val imc = currentWeight / Math.pow(curretnHeight.toDouble() / 100, 2.0)
        // Formatea el número a máximo 2 decimales y lo convierte de nuevo a Double
        return df.format(imc).toDouble()
    }

    // Actualiza el TextView de la edad convirtiendo el Int a String
    private fun setAge() {
        tvAge.text = currentAge.toString()
    }

    // Actualiza el TextView del peso convirtiendo el Int a String
    private fun setWeight() {
        tvWeight.text = currentWeight.toString()
    }

    // Marca la tarjeta Male como seleccionada y desmarca Female cambiando su color de fondo
    fun setComponentColorMale() {
        if (!isMaleSelected) {
            // En CardView se usa setCardBackgroundColor() en lugar de setBackgroundColor()
            // para respetar las esquinas redondeadas (cardCornerRadius) y la sombra (cardElevation)
            viewMale.setCardBackgroundColor(getColor(R.color.background_component_selected))
            viewFemale.setCardBackgroundColor(getColor(R.color.background_component))
            isMaleSelected = true
            isFemaleSelected = false
        }
    }

    // Marca la tarjeta Female como seleccionada y desmarca Male
    fun setComponentColorFemale() {
        if (!isFemaleSelected) {
            viewFemale.setCardBackgroundColor(getColor(R.color.background_component_selected))
            viewMale.setCardBackgroundColor(getColor(R.color.background_component))
            isFemaleSelected = true
            isMaleSelected = false
        }
    }
}
