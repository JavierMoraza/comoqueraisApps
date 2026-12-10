package com.javier.comoqueraisapps.Memory

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.R
import com.javier.comoqueraisapps.databinding.ActivityMemoryBinding

class MemoryActivity : AppCompatActivity() {

    // View Binding generado a partir de activity_memory.xml
    private lateinit var binding: ActivityMemoryBinding

    // Lista inmutable que almacenará los 12 ImageView (tablero de 4 filas x 3 columnas)
    private lateinit var cards: List<ImageView>

    // Lista mutable de 12 enteros (índices 0..11) que representa el estado de cada carta:
    // Los números 1..6 identifican qué pareja es cada carta (todavía boca abajo / sin levantar).
    // Cuando una carta se levanta, su posición pasa a valer 0.
    // Parejas configuradas por índice: (0 y 7 = 1), (1 y 11 = 2), (2 y 4 = 3), (3 y 8 = 4), (5 y 10 = 5), (6 y 9 = 6)
    private var sets = mutableListOf(1, 2, 3, 4, 3, 5, 6, 1, 4, 6, 5, 2)

    // Contador de parejas acertadas (de 0 a 6; con 6 se gana la partida)
    private var hits = 0

    // Contador de cartas levantadas en la partida (1, 2, 3, 4...):
    // Turno impar = primera carta del par; Turno par (turn % 2 == 0) = segunda carta del par
    private var turn = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Extiende el diseño por detrás de las barras del sistema (hora, batería, navegación)
        enableEdgeToEdge()

        // Infla el layout usando View Binding y lo establece como contenido de la Activity
        binding = ActivityMemoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Aplica padding al contenedor raíz (R.id.main) para respetar los márgenes de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Carga las 12 cartas en la lista y les asigna su listener de pulsación
        initUI()

        // 2. Programa un reset inicial a los 2 segundos (2000 ms).
        // Si en el XML las cartas empiezan visibles para memorizarlas durante 2 segundos,
        // este Handler las da la vuelta automáticamente para empezar a jugar.
        Handler(Looper.getMainLooper()).postDelayed({ resetUI() }, 2000)
    }

    // Inicializa la lista de vistas y configura el evento de clic de cada carta
    private fun initUI() {
        cards = listOf(
            binding.iv00, binding.iv01, binding.iv02, // Fila 0 -> índices 0, 1, 2
            binding.iv10, binding.iv11, binding.iv12, // Fila 1 -> índices 3, 4, 5
            binding.iv20, binding.iv21, binding.iv22, // Fila 2 -> índices 6, 7, 8
            binding.iv30, binding.iv31, binding.iv32  // Fila 3 -> índices 9, 10, 11
        )

        // Recorre la lista obteniendo a la vez el índice 'i' (0..11) y el objeto 'card' (ImageView)
        cards.forEachIndexed { i, card ->
            card.setOnClickListener { changeCard(i) }
        }
    }

    // Voltea la carta en la posición 'i', dibuja su color/icono y comprueba si forma pareja
    fun changeCard(i: Int) {
        // Solo actúa si la carta NO ha sido levantada todavía (sets[i] != 0)
        if (sets[i] != 0) {
            // Marca la carta como levantada poniendo su valor lógico a 0
            sets[i] = 0

            // En Kotlin, 'when' permite agrupar varios valores separados por comas en una misma rama:
            // Aquí agrupa los dos índices que forman cada pareja para asignarles el mismo color e icono
            when (i) {
                0, 7 -> {
                    cards[i].setBackgroundColor(getColor(R.color.memory_card1))
                    // AppCompatResources.getDrawable() carga iconos vectoriales de forma retrocompatible
                    cards[i].setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_substract))
                }

                1, 11 -> {
                    cards[i].setBackgroundColor(getColor(R.color.memory_card2))
                    cards[i].setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_add))
                }

                2, 4 -> {
                    cards[i].setBackgroundColor(getColor(R.color.memory_card3))
                    cards[i].setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_female))
                }

                3, 8 -> {
                    cards[i].setBackgroundColor(getColor(R.color.memory_card4))
                    cards[i].setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_launcher_foreground))
                }

                5, 10 -> {
                    cards[i].setBackgroundColor(getColor(R.color.memory_card5))
                    cards[i].setImageDrawable(
                        AppCompatResources.getDrawable(
                            this,
                            com.google.android.material.R.drawable.m3_split_button_chevron_avd
                        )
                    )
                }

                6, 9 -> {
                    cards[i].setBackgroundColor(getColor(R.color.memory_card6))
                    cards[i].setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_male))
                }
            }

            // Si 'turn' es par (2ª, 4ª, 6ª... carta levantada), comprueba si coincide con su pareja
            if (turn % 2 == 0) {
                checkPair(i)
            }

            // Avanza al siguiente turno
            turn++

            // Comprueba si ya se han conseguido los 6 aciertos
            checkWin()
        }
    }

    // Se ejecuta al levantar la segunda carta de un par (posición 'i').
    // Como la primera carta del par tuvo que haber puesto su propio sets[pareja] a 0,
    // basta con comprobar si la posición gemela ya vale 0:
    // - Si NO vale 0 (!= 0), significa que la primera carta que levantamos era otra -> fallo (muerte súbita)
    // - Si SÍ vale 0, significa que ambas cartas del par están levantadas -> acierto (hits++)
    private fun checkPair(i: Int) {
        when (i) {
            0 -> {
                if (sets[7] != 0) finishGame()
                else hits++
            }

            1 -> {
                if (sets[11] != 0) finishGame()
                else hits++
            }

            2 -> {
                if (sets[4] != 0) finishGame()
                else hits++
            }

            3 -> {
                if (sets[8] != 0) finishGame()
                else hits++
            }

            4 -> {
                if (sets[2] != 0) finishGame()
                else hits++
            }

            5 -> {
                if (sets[10] != 0) finishGame()
                else hits++
            }

            6 -> {
                if (sets[9] != 0) finishGame()
                else hits++
            }

            7 -> {
                if (sets[0] != 0) finishGame()
                else hits++
            }

            8 -> {
                if (sets[3] != 0) finishGame()
                else hits++
            }

            9 -> {
                if (sets[6] != 0) finishGame()
                else hits++
            }

            10 -> {
                if (sets[5] != 0) finishGame()
                else hits++
            }

            11 -> {
                if (sets[1] != 0) finishGame()
                else hits++
            }
        }
    }

    // Gestiona el fin de partida cuando el jugador falla una pareja
    private fun finishGame() {
        // Muestra un mensaje según la cantidad de aciertos conseguidos (nunca llega a 6 porque ganaría antes)
        when (hits) {
            0, 1 -> binding.tvScore.text = "$hits hits :("
            2, 3 -> binding.tvScore.text = "$hits hits :|"
            4 -> binding.tvScore.text = "$hits hits :)"
            // Nota: si el jugador falla teniendo 5 aciertos, no entra en ninguna rama del when
        }

        // Desactiva los clics de todas las cartas durante los 2 segundos de pausa
        cards.forEach { card ->
            card.isClickable = false
        }

        // Reinicia el tablero automáticamente tras 2000 ms (2 segundos)
        Handler(Looper.getMainLooper()).postDelayed({ resetUI() }, 2000)
    }

    // Comprueba si el jugador ha encontrado las 6 parejas
    private fun checkWin() {
        if (hits == 6) {
            binding.tvScore.text = "Victory!"
            cards.forEach { card ->
                card.isClickable = false
            }
            Handler(Looper.getMainLooper()).postDelayed({ resetUI() }, 2000)
        }
    }

    // Devuelve todas las cartas a su estado inicial boca abajo y reinicia contadores
    private fun resetUI() {
        // Pone el color de fondo neutro y quita el drawable (null) de cada ImageView
        cards.forEach { card ->
            card.setBackgroundColor(getColor(R.color.memory_background))
            card.setImageDrawable(null)
        }

        // Reactiva la pulsación en todas las cartas
        cards.forEach { card ->
            card.isClickable = true
        }

        // Restaura la lista lógica de parejas, el marcador y los contadores
        sets = mutableListOf(1, 2, 3, 4, 3, 5, 6, 1, 4, 6, 5, 2)
        binding.tvScore.text = ""
        hits = 0
        turn = 1
    }
}
