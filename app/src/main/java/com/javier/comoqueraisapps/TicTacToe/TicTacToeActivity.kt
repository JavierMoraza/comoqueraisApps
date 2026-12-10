package com.javier.comoqueraisapps.TicTacToe

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import com.javier.comoqueraisapps.R

// Heredamos de AppCompatActivity para gestionar una pantalla completa en Android
class TicTacToeActivity : AppCompatActivity() {

    // Referencia al TextView que muestra de quién es el turno o quién ha ganado.
    // 'lateinit' indica a Kotlin que se inicializará más tarde (en initComponents) antes de usarse.
    private lateinit var tvPlayer: TextView

    // Lista mutable (permite añadir elementos dinámicamente con .add) con los 9 ImageView del tablero
    private var views: MutableList<ImageView> = mutableListOf()

    // Array lógico de 9 posiciones (índices 0..8) que guarda el estado interno de cada casilla:
    // 0 = vacía, 1 = Jugador 1, 2 = Jugador 2
    private var positions: Array<Int> = arrayOf(0, 0, 0, 0, 0, 0, 0, 0, 0)

    // Variables booleanas para controlar el turno activo
    private var player1turn: Boolean = true
    private var player2turn: Boolean = false

    // Contador de movimientos realizados en la partida actual (de 0 a 9).
    // Si llega a 9 sin que nadie haya ganado, significa que hay empate.
    private var flag: Int = 0

    // Punto de entrada de la Activity al crearse en memoria
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Vincula esta Activity con su archivo de diseño XML (activity_tic_tac_toe.xml)
        setContentView(R.layout.activity_tic_tac_toe)

        // Array con los identificadores (enteros R.id.*) de las 9 casillas del XML
        val ids: Array<Int> = arrayOf(
            R.id.im1, R.id.im2, R.id.im3, // Fila superior (índices 0, 1, 2)
            R.id.im4, R.id.im5, R.id.im6, // Fila central  (índices 3, 4, 5)
            R.id.im7, R.id.im8, R.id.im9  // Fila inferior (índices 6, 7, 8)
        )

        // 1. Busca las vistas en el XML y las guarda en variables de Kotlin
        initComponents(ids)
        // 2. Asigna el evento de clic (onClickListener) a cada una de las 9 casillas
        initListeners()
        // 3. Prepara el tablero vacío y el texto inicial del turno
        initUI()
    }

    // Enlaza los elementos visuales del XML con Kotlin mediante findViewById
    private fun initComponents(ids: Array<Int>) {
        tvPlayer = findViewById(R.id.tvPlayer)

        // Recorre todos los índices válidos del array 'ids' (de 0 a 8)
        for (i in ids.indices) {
            val imageView = findViewById<ImageView>(ids[i])
            views.add(imageView) // Guarda cada ImageView en la MutableList 'views'
        }
    }

    // Configura los eventos de pulsación para las 9 casillas usando un único bucle
    private fun initListeners() {
        for (index in views.indices) {
            // Al tocar la casilla 'index', llama a updateValues pasándole qué casilla se pulsó (0..8)
            views[index].setOnClickListener { updateValues(index) }
        }
    }

    // Gestiona la lógica del turno cuando el usuario pulsa una casilla
    private fun updateValues(position: Int) {
        Log.i("pulsa", position.toString())

        // Comprueba que la casilla esté vacía (0) Y que sea el turno del Jugador 1
        if (positions[position] == 0 && player1turn) {
            positions[position] = 1 // Registra la jugada del Jugador 1 en el array de estado
            flag++                  // Incrementa en 1 el total de casillas ocupadas
            Log.i("actualiza", positions[position].toString())

            // Invierte los booleanos para pasar el turno al Jugador 2
            player1turn = !player1turn
            player2turn = !player2turn

            // Actualiza el texto superior indicando que ahora juega el Jugador 2
            tvPlayer.text = "Player 2"
            tvPlayer.setTextColor(getColor(R.color.tictactoe_player2))

            // Dibuja la ficha correspondiente en pantalla
            uploadUI(position)
        }

        // Comprueba que la casilla esté vacía (0) Y que sea el turno del Jugador 2.
        // (Nota: aunque se ejecutase el 'if' anterior y player2turn pasase a true, aquí NO entra
        // porque positions[position] ya vale 1, no 0. Aun así, un 'else if' sería más seguro).
        if (positions[position] == 0 && player2turn) {
            positions[position] = 2 // Registra la jugada del Jugador 2 en el array de estado
            flag++                  // Incrementa en 1 el total de casillas ocupadas
            Log.i("actualiza", positions[position].toString())

            // Devuelve el turno al Jugador 1
            player1turn = !player1turn
            player2turn = !player2turn

            // Actualiza el texto superior indicando que ahora juega el Jugador 1
            tvPlayer.text = "Player 1"
            tvPlayer.setTextColor(getColor(R.color.tictactoe_player1))

            // Dibuja la ficha correspondiente en pantalla
            uploadUI(position)
        }
    }

    // Actualiza la apariencia visual (color de fondo, icono y padding) de la casilla 'i'
    private fun uploadUI(i: Int) {
        if (positions[i] == 1) {
            views[i].setBackgroundColor(getColor(R.color.tictactoe_player1))
            views[i].setImageResource(R.drawable.ic_launcher_foreground) // Asigna drawable del J1
            views[i].setPadding(0) // Sin margen interior
        }

        if (positions[i] == 2) {
            views[i].setBackgroundColor(getColor(R.color.tictactoe_player2))
            views[i].setImageResource(R.drawable.ic_add) // Asigna drawable del J2
            // Conversión de dp a píxeles (px):
            // En Kotlin, setPadding() requiere píxeles reales, no dp.
            // Multiplicar 18 por la densidad de pantalla (density) adapta el margen a cualquier móvil.
            views[i].setPadding((18 * this.resources.displayMetrics.density).toInt())
        }

        // Comprueba si el Jugador 1 (i = 1) o el Jugador 2 (i = 2) han ganado tras este movimiento
        for (i in 1..2) {
            checkGame(i)
        }
    }

    // Verifica las 8 combinaciones posibles de tres en raya para el jugador 'i' (1 o 2)
    private fun checkGame(i: Int) {
        if ((positions[0] == i && positions[1] == i && positions[2] == i) || // Fila superior
            (positions[3] == i && positions[4] == i && positions[5] == i) || // Fila central
            (positions[6] == i && positions[7] == i && positions[8] == i) || // Fila inferior
            (positions[0] == i && positions[3] == i && positions[6] == i) || // Columna izquierda
            (positions[1] == i && positions[4] == i && positions[7] == i) || // Columna central
            (positions[2] == i && positions[5] == i && positions[8] == i) || // Columna derecha
            (positions[0] == i && positions[4] == i && positions[8] == i) || // Diagonal principal
            (positions[2] == i && positions[4] == i && positions[6] == i)) { // Diagonal secundaria

            // Muestra el mensaje de victoria usando String Template ($i)
            tvPlayer.text = "Player $i win!!"
            flag = 0 // Resetea el contador de turnos para que no salte el empate después

            if (i == 1) {
                tvPlayer.setTextColor(getColor(R.color.tictactoe_player1))
            } else {
                tvPlayer.setTextColor(getColor(R.color.tictactoe_player2))
            }

            // Programa la ejecución de initUI() dentro de 2000 ms (2 segundos) en el hilo principal
            // sin bloquear la interfaz de usuario
            Handler(Looper.getMainLooper()).postDelayed({
                initUI()
            }, 2000)
        }

        // Si se han ocupado las 9 casillas (flag == 9) y nadie ha hecho tres en raya -> empate
        if (flag == 9) {
            flag = 0
            tvPlayer.text = "It's a tie!!"
            tvPlayer.setTextColor(getColor(R.color.black))

            Handler(Looper.getMainLooper()).postDelayed({
                initUI()
            }, 2000)
        }
    }

    // Restablece tanto los datos internos como los elementos visuales para una nueva partida
    private fun initUI() {
        // Muestra en el marcador quién empieza la nueva ronda
        if (player1turn) {
            tvPlayer.text = "Player 1"
            tvPlayer.setTextColor(getColor(R.color.tictactoe_player1))
        } else {
            tvPlayer.text = "Player 2"
            tvPlayer.setTextColor(getColor(R.color.tictactoe_player2))
        }

        // Reinicia todas las casillas del array lógico a 0 (vacías)
        for (i in positions.indices) {
            positions[i] = 0
            Log.i("reseteo", positions[i].toString())
        }

        // Restaura el color base de los 9 ImageView y elimina las imágenes dibujadas
        for (index in views.indices) {
            views[index].setBackgroundColor(getColor(R.color.tictactoe_background))
            // Pasar 0 a setImageResource() borra la imagen actual del ImageView
            views[index].setImageResource(0)
        }
    }
}
