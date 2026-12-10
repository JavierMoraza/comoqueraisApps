package com.javier.comoqueraisapps.IntCalculator

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.R
import com.javier.comoqueraisapps.databinding.ActivityCalculatorBinding

class CalculatorActivity : AppCompatActivity() {

    // View Binding generado a partir de activity_calculator.xml
    private lateinit var binding: ActivityCalculatorBinding

    // Lista de botones de la calculadora.
    // Aunque en el XML sean Button o TextView, se tipa como List<TextView> porque Button hereda de TextView
    // y así podemos leer la propiedad .text de todos ellos de forma uniforme.
    private lateinit var buttons: List<TextView>

    // Máquina de estados que controla en qué fase del cálculo se encuentra el usuario:
    // step = 1 -> Esperando el primer operando (n1)
    // step = 2 -> Esperando el operador (+, -, x, /, %)
    // step = 3 -> Esperando el segundo operando (n2)
    // step = 4 -> Esperando la pulsación del botón '=' para ejecutar el cálculo
    private var step = 1

    // Variables de estado de la operación actual
    private var n1 = 0        // Primer número entero
    private var n2 = 0        // Segundo número entero
    private var op = "+"      // Operador seleccionado
    private var texto = ""    // Cadena acumulada que se muestra en la pantalla (tvScreen)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el diseño por detrás de las barras del sistema (estado y navegación)
        enableEdgeToEdge()

        // Infla el layout con View Binding y lo establece como vista raíz de la Activity
        binding = ActivityCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Aplica padding al contenedor raíz (R.id.main) para evitar que las barras del sistema
        // tapen los elementos de la interfaz
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicializa la lista de botones y sus eventos de pulsación
        initUI()
    }

    // Agrupa todos los botones (dígitos y operadores) en una sola lista y les asigna el mismo listener
    private fun initUI() {
        buttons = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3, binding.btn4,
            binding.btn5, binding.btn6, binding.btn7, binding.btn8, binding.btn9,
            binding.btnAdd, binding.btnSubstract, binding.btnMultiply,
            binding.btnDivide, binding.btnRest, binding.btnEqual
        )

        // Bucle for-each: en lugar de crear 16 listeners distintos, cada botón pasa su propio texto
        // (view.text.toString()) a la función central operate()
        for (view in buttons) {
            view.setOnClickListener { operate(view.text.toString()) }
        }
    }

    // Procesa cada pulsación según el estado actual ('step') de la calculadora
    private fun operate(text: String) {
        if (step == 1) {
            // FASE 1: Solo admite un dígito del "0" al "9"
            when (text) {
                // Operador de rango 'in' sobre Strings: comprueba si 'text' está entre "0" y "9"
                in "0".."9" -> {
                    texto = ""           // Limpia cualquier operación anterior de la pantalla
                    texto += text        // Añade el primer dígito
                    n1 = text.toInt()    // Convierte el String a Int para poder operar matemáticamente
                    step++               // Avanza al estado 2 (esperar operador)
                    binding.tvMessage.text = "Elige una operación"
                }
                // Si pulsa un operador o '=' antes de elegir el primer número, muestra aviso
                else -> {
                    binding.tvMessage.text = "Elige un número, ¡zoquete!"
                }
            }
        } else if (step == 2) {
            // FASE 2: Solo admite un operador (+, -, x, /, %)
            when (text) {
                // Rechaza números o '=' en este paso
                in "0".."9", "=" -> {
                    binding.tvMessage.text = "Elige una operación, ¡zoquete!"
                }
                // Cualquier otro botón de la lista es un operador válido
                else -> {
                    texto += " $text"    // Concatena el operador con un espacio en la pantalla
                    op = text            // Guarda el operador elegido
                    step++               // Avanza al estado 3 (esperar segundo número)
                    binding.tvMessage.text = "Elige una operación"
                }
            }
        } else if (step == 3) {
            // FASE 3: Solo admite un segundo dígito del "0" al "9"
            when (text) {
                in "0".."9" -> {
                    // Validación matemática: evita división entera (/) o módulo (%) entre 0,
                    // lo cual lanzaría una ArithmeticException y cerraría la app
                    if ((op == "/" || op == "%") && text == "0") {
                        binding.tvMessage.text = "No puedes dividir por 0, ¿te sacaste la primaria?"
                    } else {
                        texto += " $text"
                        n2 = text.toInt() // Convierte el segundo dígito a Int
                        step++            // Avanza al estado 4 (esperar '=')
                        binding.tvMessage.text = "Dale al igual"
                    }
                }
                else -> {
                    binding.tvMessage.text = "Pero a ver, ¿qué pretendes que calcule?"
                }
            }
        } else if (step == 4) {
            // FASE 4: Solo admite el botón "=" para resolver la operación
            when (text) {
                in "0".."9" -> {
                    binding.tvMessage.text = "Que le des al igual, inútil. ¿Te lo dibujo? IGUAL -> ="
                }
                "=" -> {
                    calculate(op) // Ejecuta el cálculo final
                }
                else -> {
                    binding.tvMessage.text = "Solo puedo hacer una operación, soy así de limitadita :("
                }
            }
        }

        // Refresca el TextView de la pantalla con la cadena acumulada tras cada pulsación
        binding.tvScreen.text = texto
    }

    // Realiza la operación aritmética entre n1 y n2 según el operador recibido y reinicia el estado
    private fun calculate(operador: String) {
        val res: Int // Variable inmutable declarada sin inicializar; cada rama del 'when' le asigna valor

        when (operador) {
            "+" -> {
                res = n1 + n2
                texto += " = $res"
            }
            "-" -> {
                res = n1 - n2
                texto += " = $res"
            }
            "x" -> {
                res = n1 * n2
                texto += " = $res"
            }
            "/" -> {
                // División entera (al ser n1 y n2 de tipo Int, 7 / 2 devuelve 3)
                res = n1 / n2
                texto += " = $res"
            }
            "%" -> {
                // Operador módulo: devuelve el resto de la división entera (7 % 2 devuelve 1)
                res = n1 % n2
                texto += " = $res"
            }
        }

        // Muestra el resultado completo en pantalla (ej. "8 x 4 = 32")
        binding.tvScreen.text = texto
        binding.tvMessage.text = "Elige un número"

        // Reinicia las variables de control para dejar la calculadora lista para la siguiente operación
        step = 1
        n1 = 0
        n2 = 0
        op = ""
    }
}
