package com.javier.comoqueraisapps.IMCApp

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.R

class ResultActivity : AppCompatActivity() {

    // Declaración de las vistas de activity_result.xml con 'lateinit var'.
    // Se inicializarán en initComponents() mediante findViewById antes de usarse.
    private lateinit var tvResult: TextView
    private lateinit var tvIMC: TextView
    private lateinit var tvDescription: TextView
    private lateinit var btnRecalculate: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el contenido de la pantalla por detrás de las barras del sistema (hora, batería, gestos)
        enableEdgeToEdge()

        // Vincula esta Activity con su diseño XML (activity_result.xml)
        setContentView(R.layout.activity_result)

        // Aplica padding al contenedor raíz (R.id.main) para evitar solapamientos
        // con las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Vincula los componentes visuales del XML
        initComponents()
        // 2. Registra el evento del botón para volver atrás
        initListeners()

        // 3. Recupera el valor numérico enviado desde la pantalla anterior:
        //    - intent.extras es un Bundle? (anulable porque un Intent puede viajar sin datos extra).
        //    - ?. (llamada segura): solo intenta leer "imc" si extras no es null.
        //    - ?: -1.0 (operador Elvis): si extras es null, devuelve -1.0 como valor por defecto
        //      para garantizar que 'imc' sea un Double no anulable.
        val imc = intent.extras?.getDouble("imc") ?: -1.0

        // 4. Muestra el valor y clasifica el diagnóstico en pantalla
        initUI(imc)
    }

    // Evalúa el rango numérico del IMC recibido y actualiza textos y colores de diagnóstico
    private fun initUI(imc: Double) {
        // Muestra el número exacto de IMC convertido a texto
        tvIMC.text = imc.toString()

        // Estructura 'when' evaluando rangos cerrados de números decimales (ClosedFloatingPointRange)
        when (imc) {
            in 0.00..18.50 -> { // Bajo peso (ambos extremos incluidos)
                tvResult.text = getString(R.string.title_bajo_peso)
                tvResult.setTextColor(getColor(R.color.peso_bajo))
                tvDescription.text = getString(R.string.description_bajo_peso)
            }
            in 18.51..24.99 -> { // Peso Normal
                tvResult.text = getString(R.string.title_peso_normal)
                tvResult.setTextColor(getColor(R.color.peso_normal))
                tvDescription.text = getString(R.string.description_peso_normal)
            }
            in 25.0..29.99 -> { // Sobrepeso
                tvResult.text = getString(R.string.title_sobrepeso)
                tvResult.setTextColor(getColor(R.color.sobrepeso))
                tvDescription.text = getString(R.string.description_sobrepeso)
            }
            in 30.0..90.00 -> { // Obesidad
                // Nota: aquí se asignaron los strings de R.string.error y en el 'else' los de obesidad
                // (están invertidos respecto a lo esperado si llega un valor erróneo como -1.0)
                tvResult.text = getString(R.string.error)
                tvResult.setTextColor(getColor(R.color.obesidad))
                tvDescription.text = getString(R.string.error)
            }
            // Rama por defecto: captura cualquier valor fuera de 0.00..90.00 (por ejemplo, el -1.0 de error)
            else -> {
                tvResult.text = getString(R.string.title_obesidad)
                tvResult.setTextColor(getColor(R.color.obesidad))
                tvDescription.text = getString(R.string.description_obesidad)
            }
        }
    }

    // Busca las vistas por su ID en activity_result.xml
    private fun initComponents() {
        tvResult = findViewById(R.id.tvResult)
        tvIMC = findViewById(R.id.tvIMC)
        tvDescription = findViewById(R.id.tvDescription)
        btnRecalculate = findViewById(R.id.btnReCalculate)
    }

    // Configura la acción del botón de recalcular
    private fun initListeners() {
        // Ejecuta el retroceso estándar del sistema: cierra ResultActivity y regresa a la Activity previa
        // manteniendo los datos que el usuario había seleccionado
        btnRecalculate.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }
}
