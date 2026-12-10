package com.javier.comoqueraisapps.Calcutreladora

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.R
import com.javier.comoqueraisapps.databinding.ActivityCalcutreladoraBinding
import com.javier.comoqueraisapps.databinding.ActivityCalcutreladoraResultBinding

class CalcutreladoraResultActivity : AppCompatActivity() {

    // View Binding generado automáticamente a partir de activity_calcutreladora_result.xml
    private lateinit var binding: ActivityCalcutreladoraResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el diseño por detrás de las barras del sistema (hora, batería, gestos)
        enableEdgeToEdge()

        // Infla el layout mediante View Binding y lo establece como vista de esta pantalla
        binding = ActivityCalcutreladoraResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Aplica padding dinámico al contenedor raíz (R.id.main) para evitar solapamientos
        // con las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Recupera los datos enviados en el Intent mediante las claves exactas ("n1", "n2", "op").
        //    intent.getStringExtra(...) devuelve un String? (anulable), porque la clave podría no existir.
        //    La función de extensión .orEmpty() transforma un posible null en una cadena vacía ("")
        //    evitando trabajar con tipos anulables (Null Safety).
        val n1 = intent.getStringExtra("n1").orEmpty()
        val n2 = intent.getStringExtra("n2").orEmpty()
        val op = intent.getStringExtra("op").orEmpty()

        // 2. Evalúa el operador recibido y realiza el cálculo correspondiente
        when (op) {
            "+" -> {
                // Muestra la expresión completa usando String Templates
                binding.tvOperacion.text = "$n1 + $n2"
                // Convierte ambos Strings a enteros (.toInt()), los suma y vuelve a convertir
                // el resultado numérico a texto (.toString()) para asignarlo al TextView
                binding.tvResult.text = (n1.toInt() + n2.toInt()).toString()
            }
            "-" -> {
                binding.tvOperacion.text = "$n1 - $n2"
                binding.tvResult.text = (n1.toInt() - n2.toInt()).toString()
            }
            "x" -> {
                binding.tvOperacion.text = "$n1 x $n2"
                binding.tvResult.text = (n1.toInt() * n2.toInt()).toString()
            }
            "/" -> {
                binding.tvOperacion.text = "$n1 / $n2"
                // División entera entre Ints (si n2 es "0", lanzará ArithmeticException)
                binding.tvResult.text = (n1.toInt() / n2.toInt()).toString()
            }
            "%" -> {
                binding.tvOperacion.text = "$n1 % $n2"
                // Operador módulo (resto de la división entera)
                binding.tvResult.text = (n1.toInt() % n2.toInt()).toString()
            }
            // Rama por defecto: se ejecuta si 'op' llegó vacío ("") o con un símbolo no reconocido
            else -> {
                binding.tvOperacion.text = "Operación no válida"
                binding.tvResult.text = "#"
            }
        }

        // 3. Configura el botón para volver a la pantalla anterior.
        //    onBackPressedDispatcher.onBackPressed() es la forma moderna (no obsoleta) de simular
        //    el botón "Atrás" del sistema, destruyendo esta Activity (finish) y volviendo a la previa.
        binding.btnNew.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }
}
