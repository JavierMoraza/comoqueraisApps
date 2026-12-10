package com.javier.comoqueraisapps.Calcutreladora

import android.content.Intent
import android.os.Bundle
import android.widget.RadioButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.R
import com.javier.comoqueraisapps.databinding.ActivityCalcutreladoraBinding

class CalcutreladoraActivity : AppCompatActivity() {

    // View Binding generado automáticamente a partir de activity_calcutreladora.xml
    private lateinit var binding: ActivityCalcutreladoraBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el diseño por detrás de las barras del sistema (estado y navegación)
        enableEdgeToEdge()

        // Infla el layout mediante View Binding y lo asigna como vista raíz de la pantalla
        binding = ActivityCalcutreladoraBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Aplica padding dinámico al contenedor raíz (R.id.main) para evitar que las barras
        // del sistema tapen los campos de texto o botones
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Al pulsar el botón de calcular, llama a la función que valida datos y abre la segunda pantalla
        binding.btnCalculate.setOnClickListener { navigateToResult() }
    }

    // Recoge los datos introducidos por el usuario y navega hacia CalcutreladoraResultActivity
    private fun navigateToResult() {
        // 1. Extrae el texto de ambos EditText (devuelve Editable, por eso se convierte con .toString())
        val n1 = binding.etN1.text.toString()
        val n2 = binding.etN2.text.toString()

        // 2. Obtiene el ID del RadioButton marcado dentro del RadioGroup (checkedRadioButtonId),
        // busca esa vista RadioButton y extrae su texto (ej. "+", "-", "x", "/")
        val op = binding.rgOp.findViewById<RadioButton>(binding.rgOp.checkedRadioButtonId).text.toString()

        // 3. Validación: comprueba que ambos campos contengan texto antes de lanzar la siguiente pantalla
        if (n1.isNotEmpty() && n2.isNotEmpty()) {
            // 4. Crea un Intent explícito indicando:
            //    - Contexto de origen: 'this' (la Activity actual)
            //    - Clase de destino: CalcutreladoraResultActivity::class.java (referencia a clase Java)
            val intent = Intent(this, CalcutreladoraResultActivity::class.java)

            // 5. Adjunta los datos como pares clave-valor (Extras) dentro del Intent.
            //    Las claves ("n1", "n2", "op") deben coincidir exactamente con las que lea la Activity destino.
            intent.putExtra("n1", n1)
            intent.putExtra("n2", n2)
            intent.putExtra("op", op)

            // 6. Lanza la nueva Activity apilándola encima de la actual en el Back Stack
            startActivity(intent)
        }
    }
}
