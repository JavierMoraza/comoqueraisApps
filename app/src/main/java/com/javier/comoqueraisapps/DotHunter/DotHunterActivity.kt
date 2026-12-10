package com.javier.comoqueraisapps.DotHunter

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.R
import com.javier.comoqueraisapps.databinding.ActivityDotHunterBinding

// Heredamos de AppCompatActivity para tener compatibilidad con componentes modernos de Android
class DotHunterActivity : AppCompatActivity() {

    // View Binding: referencia directa a todas las vistas del XML activity_dot_hunter.xml con ID.
    // lateinit promete a Kotlin que la inicializaremos antes de usarla (en onCreate).
    private lateinit var binding: ActivityDotHunterBinding

    // Matrices 2D (Listas de Listas) de 5 filas x 3 columnas para representar el tablero.
    // Cada casilla tiene 2 CardView superpuestos: uno exterior (borde) y uno interior (centro).
    private lateinit var tilesOut: List<List<CardView>>
    private lateinit var tilesIn: List<List<CardView>>

    // Coordenadas actuales en el tablero:
    // X = columna (0..2), Y = fila (0..4)
    private var hunterX = 0
    private var hunterY = 0
    private var preyX = 0
    private var preyY = 0
    private var obstacleX = 0
    private var obstacleY = 0

    // Puntuación actual de la partida
    private var score = 0

    // Punto de entrada de la Activity al crearse en memoria
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permite que la interfaz se extienda detrás de las barras del sistema (hora, batería, gestos)
        enableEdgeToEdge()

        // Inflamos (convertimos XML a objetos en memoria) el layout usando View Binding
        binding = ActivityDotHunterBinding.inflate(layoutInflater)
        // Establecemos la vista raíz del binding como contenido de la pantalla
        setContentView(binding.root)

        // Añade padding automático al contenedor raíz (R.id.main) para que las barras del sistema
        // no tapen nuestros textos ni botones
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Preparamos las matrices de casillas y los listeners de los botones
        initComponents()
        // 2. Configuramos el estado inicial de la partida y pintamos las fichas
        initUI()
    }

    // Reinicia todos los valores y prepara una nueva partida
    private fun initUI() {
        // Cargamos textos desde res/values/strings.xml (buena práctica para traducciones)
        binding.tvMessage1.text = getString(R.string.initial_message1)
        // Cambiamos el color del texto usando recursos de res/values/colors.xml
        binding.tvMessage1.setTextColor(getColor(R.color.white))
        binding.tvMessage2.text = getString(R.string.initial_message2)

        score = 0

        // Borramos del tablero las posiciones anteriores (útil cuando se reinicia tras ganar/perder)
        eraseItem(hunterX, hunterY)
        eraseItem(preyX, preyY)
        eraseItem(obstacleX, obstacleY)

        // Colocamos al cazador ('h') siempre en la esquina superior izquierda (0, 0)
        hunterX = 0
        hunterY = 0
        paintItem('h', hunterX, hunterY)

        // Colocamos la presa ('p') en una columna aleatoria entre 1..2 y fila entre 1..4
        // (evitando la columna 0 y fila 0 para que no nazca pegada al cazador)
        preyX = (1..2).random()
        preyY = (1..4).random()
        paintItem('p', preyX, preyY)

        // Bucle do-while: genera una posición aleatoria (0..2, 0..4) para el obstáculo ('o')
        // y repite mientras coincida con la posición del cazador O con la de la presa
        do {
            obstacleX = (0..2).random()
            obstacleY = (0..4).random()
        } while ((obstacleX == hunterX && obstacleY == hunterY) || (obstacleX == preyX && obstacleY == preyY))
        paintItem('o', obstacleX, obstacleY)

        // Mensajes de depuración visibles en la pestaña Logcat de Android Studio
        // (Nota: aquí están intercambiadas X e Y en el texto del log)
        Log.i("hunter", "x: $hunterY, y: $hunterX")
        Log.i("prey", "x: $preyY, y: $preyX")
        Log.i("obstacle", "x: $obstacleY, y: $obstacleX")

        // Handler asociado al hilo principal (MainLooper): ejecuta el bloque tras 4000 ms (4 seg)
        // sin congelar la interfaz de usuario
        Handler(Looper.getMainLooper()).postDelayed({
            binding.tvMessage1.text = "Don´t crash with green circles!"
            binding.tvMessage2.text = "Score: 0"
        }, 4000)

        // Reactivamos los clics en los 4 botones (por si venimos de un Game Over o Victoria)
        binding.btnUp.isClickable = true
        binding.btnDown.isClickable = true
        binding.btnLeft.isClickable = true
        binding.btnRight.isClickable = true
    }

    // Pinta un elemento ('h' = hunter, 'p' = prey, 'o' = obstacle) en las coordenadas (x, y)
    private fun paintItem(item: Char, x: Int, y: Int) {
        // Estructura 'when' (equivalente al switch de Java): evalúa el carácter recibido
        when (item) {
            'h' -> {
                // OJO: En matrices 2D el primer índice es la FILA (y) y el segundo la COLUMNA (x)
                tilesOut[y][x].setCardBackgroundColor(getColor(R.color.dothunter_background))
                tilesIn[y][x].setCardBackgroundColor(getColor(R.color.white))
            }

            'p' -> {
                tilesOut[y][x].setCardBackgroundColor(getColor(R.color.dot_hunter_board))
                tilesIn[y][x].setCardBackgroundColor(getColor(R.color.black))
            }

            'o' -> {
                tilesOut[y][x].setCardBackgroundColor(getColor(R.color.green_out))
                tilesIn[y][x].setCardBackgroundColor(getColor(R.color.green_in))
            }
        }
    }

    // Restaura una casilla (x, y) al color neutro por defecto del tablero
    private fun eraseItem(x: Int, y: Int) {
        tilesOut[y][x].setCardBackgroundColor(getColor(R.color.dot_hunter_tiles))
        tilesIn[y][x].setCardBackgroundColor(getColor(R.color.dot_hunter_tiles))
    }

    // Mapea los CardView del XML en listas bidimensionales y configura los eventos de botón
    private fun initComponents() {
        // Matriz 5x3 con los círculos interiores
        tilesIn = listOf(
            listOf(binding.in00, binding.in01, binding.in02), // Fila 0
            listOf(binding.in10, binding.in11, binding.in12), // Fila 1
            listOf(binding.in20, binding.in21, binding.in22), // Fila 2
            listOf(binding.in30, binding.in31, binding.in32), // Fila 3
            listOf(binding.in40, binding.in41, binding.in42)  // Fila 4
        )

        // Matriz 5x3 con los bordes exteriores
        tilesOut = listOf(
            listOf(binding.out00, binding.out01, binding.out02),
            listOf(binding.out10, binding.out11, binding.out12),
            listOf(binding.out20, binding.out21, binding.out22),
            listOf(binding.out30, binding.out31, binding.out32),
            listOf(binding.out40, binding.out41, binding.out42)
        )

        // Listeners de pulsación (lambdas) para cada botón de dirección
        binding.btnUp.setOnClickListener {
            moveUp()
            Log.i("hunter", "x: $hunterY, y: $hunterX")
            Log.i("prey", "x: $preyY, y: $preyX")
            Log.i("obstacle", "x: $obstacleY, y: $obstacleX")
        }
        binding.btnDown.setOnClickListener {
            moveDown()
            Log.i("hunter", "x: $hunterY, y: $hunterX")
            Log.i("prey", "x: $preyY, y: $preyX")
            Log.i("obstacle", "x: $obstacleY, y: $obstacleX")
        }
        binding.btnLeft.setOnClickListener {
            moveLeft()
            Log.i("hunter", "x: $hunterY, y: $hunterX")
            Log.i("prey", "x: $preyY, y: $preyX")
            Log.i("obstacle", "x: $obstacleY, y: $obstacleX")
        }
        binding.btnRight.setOnClickListener {
            moveRight()
            Log.i("hunter", "x: $hunterY, y: $hunterX")
            Log.i("prey", "x: $preyY, y: $preyX")
            Log.i("obstacle", "x: $obstacleY, y: $obstacleX")
        }
    }

    // Mueve el cazador una fila hacia arriba (resta 1 a Y)
    private fun moveUp() {
        // Control de borde superior: si ya está en la fila 0, no sube más (evita IndexOutOfBoundsException)
        if (hunterY != 0) {
            eraseItem(hunterX, hunterY) // 1. Borra posición vieja
            hunterY--                   // 2. Actualiza coordenada Y
            paintItem('h', hunterX, hunterY) // 3. Pinta posición nueva
            checkPosition()             // 4. Comprueba si pisó presa u obstáculo
        }
    }

    // Mueve el cazador una fila hacia abajo (suma 1 a Y)
    private fun moveDown() {
        // Control de borde inferior: máximo índice de fila es 4
        if (hunterY != 4) {
            eraseItem(hunterX, hunterY)
            hunterY++
            paintItem('h', hunterX, hunterY)
            checkPosition()
        }
    }

    // Mueve el cazador una columna a la izquierda (resta 1 a X)
    private fun moveLeft() {
        // Control de borde izquierdo: mínimo índice de columna es 0
        if (hunterX != 0) {
            eraseItem(hunterX, hunterY)
            hunterX--
            paintItem('h', hunterX, hunterY)
            checkPosition()
        }
    }

    // Mueve el cazador una columna a la derecha (suma 1 a X)
    private fun moveRight() {
        // Control de borde derecho: máximo índice de columna es 2
        if (hunterX != 2) {
            eraseItem(hunterX, hunterY)
            hunterX++
            paintItem('h', hunterX, hunterY)
            checkPosition()
        }
    }

    // Comprueba colisiones tras cada movimiento válido del cazador
    private fun checkPosition() {
        // Si coincide con el obstáculo -> derrota
        if (obstacleX == hunterX && obstacleY == hunterY) gameOver()
        // Si coincide con la presa -> suma punto y recoloca fichas
        if (preyX == hunterX && preyY == hunterY) preyHunted()
    }

    // Gestiona la derrota del jugador
    private fun gameOver() {
        binding.tvMessage1.text = "You lose!"
        binding.tvMessage1.setTextColor(getColor(R.color.red))
        binding.tvMessage2.text = "You crashed! Score: $score" // String template ($score)

        // Bloquea los controles para que el jugador no siga moviéndose mientras espera el reinicio
        binding.btnUp.isClickable = false
        binding.btnDown.isClickable = false
        binding.btnLeft.isClickable = false
        binding.btnRight.isClickable = false

        // Programa el reinicio automático de la partida tras 3 segundos (3000 ms)
        Handler(Looper.getMainLooper()).postDelayed({ initUI() }, 3000)
    }

    // Gestiona la captura de una presa
    private fun preyHunted() {
        score++ // Incrementa puntuación
        eraseItem(obstacleX, obstacleY) // Borra el obstáculo anterior para moverlo de sitio
        binding.tvMessage2.text = "Score: $score"

        // Genera nueva posición para la presa sin caer encima del cazador
        do {
            preyX = (0..2).random()
            preyY = (0..4).random()
        } while ((preyX == hunterX && preyY == hunterY))
        paintItem('p', preyX, preyY)

        // Genera nueva posición para el obstáculo sin caer encima del cazador ni de la nueva presa
        do {
            obstacleX = (0..2).random()
            obstacleY = (0..4).random()
        } while ((obstacleX == hunterX && obstacleY == hunterY) || (obstacleX == preyX && obstacleY == preyY))
        paintItem('o', obstacleX, obstacleY)

        // Comprueba si con este punto se ha llegado a la puntuación de victoria
        checkWin()
    }

    // Comprueba si el jugador ha alcanzado los 10 puntos para ganar
    private fun checkWin() {
        if (score == 10) {
            binding.tvMessage1.text = "You win!"
            binding.tvMessage1.setTextColor(getColor(R.color.green_out))
            binding.tvMessage2.text = "You reached 10 points\nCongratulations!"

            // Programa el reinicio de la partida tras 3 segundos
            Handler(Looper.getMainLooper()).postDelayed({ initUI() }, 3000)

            // Desactiva los botones mientras dura la pantalla de victoria
            binding.btnUp.isClickable = false
            binding.btnDown.isClickable = false
            binding.btnLeft.isClickable = false
            binding.btnRight.isClickable = false
        }
    }
}
