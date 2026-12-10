package com.javier.comoqueraisapps

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.javier.comoqueraisapps.BoardGamesApp.BoardGamesActivity
import com.javier.comoqueraisapps.Calcutreladora.CalcutreladoraActivity
import com.javier.comoqueraisapps.DotHunter.DotHunterActivity
import com.javier.comoqueraisapps.HelloApp.MainActivity
import com.javier.comoqueraisapps.IMCApp.IMCActivity
import com.javier.comoqueraisapps.IntCalculator.CalculatorActivity
import com.javier.comoqueraisapps.Memory.MemoryActivity
import com.javier.comoqueraisapps.MessageApp.MessageActivity
import com.javier.comoqueraisapps.PaletaColoresApp.PaletaColoresApp
import com.javier.comoqueraisapps.Respaso1.Repaso1Activity
import com.javier.comoqueraisapps.SuperheroApp.SuperheroListActivity
import com.javier.comoqueraisapps.TicTacToe.TicTacToeActivity
import com.javier.comoqueraisapps.databinding.ActivityMenuBinding

class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val btnHelloApp = findViewById<Button>(R.id.btnHelloApp)
        val btnMessageActivity = findViewById<Button>(R.id.btnMessageApp)
        val btnImcApp = findViewById<Button>(R.id.btnImcApp)
        val btnBoardGamesApp = findViewById<Button>(R.id.btnBoardGameApp)
        val btnPaletaColoresApp = findViewById<Button>(R.id.btnPaletaColoresApp)
        val btnSuperheroApp = findViewById<Button>(R.id.btnSuperheroesApp)
        val btnRepaso1 = findViewById<Button>(R.id.btnRepaso1)
        val btnIntCalculator = findViewById<Button>(R.id.btnIntCalculator)
        val btnTicTacToe = findViewById<Button>(R.id.btnTicTacToe)
        val btnCalcutreladora = findViewById<Button>(R.id.btnCalcutreladora)
        val btnMemory = findViewById<Button>(R.id.btnMemory)
        val btnDotHunter = findViewById<Button>(R.id.btnDotHunter)
        btnHelloApp.setOnClickListener { navigateToHelloApp() }
        btnMessageActivity.setOnClickListener { navigateToMessageActivity() }
        btnImcApp.setOnClickListener { navigateToImcApp() }
        btnBoardGamesApp.setOnClickListener { navigateToBoardGameApp() }
        btnPaletaColoresApp.setOnClickListener { navigateToPaletaColoresApp() }
        btnSuperheroApp.setOnClickListener { navigateToSuperheroApp() }
        btnRepaso1.setOnClickListener { navigateToRepaso1() }
        btnIntCalculator.setOnClickListener { navigateToIntCalculator() }
        btnTicTacToe.setOnClickListener { navigateToTicTacToe() }
        btnCalcutreladora.setOnClickListener { navigateToCalcutreladora() }
        btnMemory.setOnClickListener { navigateToMemory() }
        btnDotHunter.setOnClickListener { navigateToDotHunter() }
    }

    private fun navigateToSuperheroApp() {
        var intent = Intent(this, SuperheroListActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToHelloApp() {
        var intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToMessageActivity() {
        var intent = Intent(this, MessageActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToImcApp() {
        var intent = Intent(this, IMCActivity::class.java)
        startActivity(intent)
    }
    private fun navigateToBoardGameApp(){
        var intent = Intent(this, BoardGamesActivity::class.java)
        startActivity(intent)
    }
    private fun navigateToPaletaColoresApp(){
        var intent = Intent(this, PaletaColoresApp::class.java)
        startActivity(intent)
    }
    private fun navigateToRepaso1(){
        var intent = Intent(this, Repaso1Activity::class.java)
        startActivity(intent)
    }
    private fun navigateToIntCalculator(){
        var intent = Intent(this, CalculatorActivity::class.java)
        startActivity(intent)
    }
    private fun navigateToTicTacToe(){
        var intent = Intent(this, TicTacToeActivity::class.java)
        startActivity(intent)
    }
    private fun navigateToCalcutreladora(){
        var intent = Intent(this, CalcutreladoraActivity::class.java)
        startActivity(intent)
    }
    private fun navigateToMemory(){
        var intent = Intent(this, MemoryActivity::class.java)
        startActivity(intent)
    }
    private fun navigateToDotHunter(){
        var intent = Intent(this, DotHunterActivity::class.java)
        startActivity(intent)
    }
}