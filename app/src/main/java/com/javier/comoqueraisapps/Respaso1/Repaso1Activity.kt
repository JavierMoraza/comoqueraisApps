package com.javier.comoqueraisapps.Respaso1

import android.app.Dialog
import android.os.Bundle
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.R
import com.javier.comoqueraisapps.databinding.ActivityRepaso1Binding

class Repaso1Activity : AppCompatActivity() {

    // View Binding generado automáticamente a partir de activity_repaso1.xml
    private lateinit var binding: ActivityRepaso1Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende la interfaz de la app hasta los bordes de la pantalla (detrás de barras del sistema)
        enableEdgeToEdge()

        // Infla el layout principal mediante View Binding y lo establece como vista de la Activity
        binding = ActivityRepaso1Binding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ajusta el padding del contenedor raíz (R.id.main) para evitar que la barra de estado
        // o de navegación se solapen con el contenido
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Registra los eventos de clic en los 10 TextView de la pantalla
        initListerners()
    }

    // Asigna un OnClickListener a cada uno de los 10 TextView (tv1..tv10).
    // Al pulsar cualquiera, llama a showDialog() pasándole como argumento el propio TextView pulsado.
    private fun initListerners() {
        binding.tv1.setOnClickListener { showDialog(binding.tv1) }
        binding.tv2.setOnClickListener { showDialog(binding.tv2) }
        binding.tv3.setOnClickListener { showDialog(binding.tv3) }
        binding.tv4.setOnClickListener { showDialog(binding.tv4) }
        binding.tv5.setOnClickListener { showDialog(binding.tv5) }
        binding.tv6.setOnClickListener { showDialog(binding.tv6) }
        binding.tv7.setOnClickListener { showDialog(binding.tv7) }
        binding.tv8.setOnClickListener { showDialog(binding.tv8) }
        binding.tv9.setOnClickListener { showDialog(binding.tv9) }
        binding.tv10.setOnClickListener { showDialog(binding.tv10) }
    }

    // Crea y muestra un cuadro de diálogo personalizado (Dialog) para cambiar el color y texto
    // del 'TextView' recibido por parámetro ('view')
    private fun showDialog(view: TextView) {
        // 1. Instancia el objeto Dialog pasándole el contexto de esta Activity ('this')
        val dialog = Dialog(this)
        // 2. Asigna el diseño XML propio del diálogo (res/layout/dialog_review.xml)
        dialog.setContentView(R.layout.dialog_review)

        // 3. Busca las vistas DENTRO del diálogo (por eso se usa dialog.findViewById,
        // ya que no pertenecen a activity_repaso1.xml sino a dialog_review.xml)
        val rgColors = dialog.findViewById<RadioGroup>(R.id.rgColors)
        val btnAplyColor = dialog.findViewById<CardView>(R.id.cvSelectColor)

        // 4. Configura qué ocurre al pulsar el botón de aplicar color dentro del diálogo
        btnAplyColor.setOnClickListener {
            // Obtiene el ID del RadioButton marcado actualmente dentro del RadioGroup
            // y busca esa vista RadioButton para leer su propiedad .text
            val colorSelected = rgColors.findViewById<RadioButton>(rgColors.checkedRadioButtonId)

            // Evalúa el texto del RadioButton seleccionado comparándolo con strings.xml
            when (colorSelected.text) {
                getString(R.string.white) -> {
                    view.setBackgroundColor(getColor(R.color.white)) // Cambia color de fondo
                    view.setText(R.string.white)                      // Cambia el texto al nombre del color
                    view.setTextColor(getColor(R.color.black))       // Pone texto negro para que haya contraste
                }
                getString(R.string.red) -> {
                    view.setBackgroundColor(getColor(R.color.red))
                    view.setText(R.string.red)
                    view.setTextColor(getColor(R.color.white))       // Texto blanco sobre fondo oscuro
                }
                // Nota: esta rama 'white' está duplicada (la primera ya captura este caso)
                getString(R.string.white) -> {
                    view.setBackgroundColor(getColor(R.color.white))
                    view.setText(R.string.white)
                    view.setTextColor(getColor(R.color.black))
                }
                getString(R.string.orange) -> {
                    view.setBackgroundColor(getColor(R.color.orange))
                    view.setText(R.string.orange)
                    view.setTextColor(getColor(R.color.black))
                }
                getString(R.string.yellow) -> {
                    view.setBackgroundColor(getColor(R.color.yellow))
                    view.setText(R.string.yellow)
                    view.setTextColor(getColor(R.color.black))
                }
                getString(R.string.green) -> {
                    view.setBackgroundColor(getColor(R.color.green))
                    view.setText(R.string.green)
                    view.setTextColor(getColor(R.color.black))
                }
                getString(R.string.cyan) -> {
                    view.setBackgroundColor(getColor(R.color.cyan))
                    view.setText(R.string.cyan)
                    view.setTextColor(getColor(R.color.black))
                }
                getString(R.string.blue) -> {
                    view.setBackgroundColor(getColor(R.color.blue))
                    view.setText(R.string.blue)
                    view.setTextColor(getColor(R.color.white))
                }
                // Segunda rama 'white' duplicada (nunca llega a ejecutarse)
                getString(R.string.white) -> {
                    view.setBackgroundColor(getColor(R.color.white))
                    view.setText(R.string.white)
                    view.setTextColor(getColor(R.color.black))
                }
                getString(R.string.violet) -> {
                    view.setBackgroundColor(getColor(R.color.violet))
                    view.setText(R.string.violet)
                    view.setTextColor(getColor(R.color.white))
                }
                getString(R.string.gray) -> {
                    view.setBackgroundColor(getColor(R.color.gray))
                    view.setText(R.string.gray)
                    view.setTextColor(getColor(R.color.white))
                }
                getString(R.string.black) -> {
                    view.setBackgroundColor(getColor(R.color.black))
                    view.setText(R.string.black)
                    view.setTextColor(getColor(R.color.white))
                }
            }

            // Cierra/oculta el cuadro de diálogo tras aplicar los cambios
            dialog.hide()
        }

        // 5. Muestra el cuadro de diálogo en pantalla
        dialog.show()
    }
}
