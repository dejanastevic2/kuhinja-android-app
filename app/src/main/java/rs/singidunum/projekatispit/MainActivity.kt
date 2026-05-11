package rs.singidunum.projekatispit

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import rs.singidunum.projekatispit.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()

        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.buttonKolektiv.setOnClickListener {
            val intent= Intent(this, KolektivActivity::class.java)
            startActivity(intent)
        }
        binding.buttonVolonter.setOnClickListener {
            val intent= Intent(this, VolonterAcitivity::class.java)
            startActivity(intent)
        }
        binding.buttonDomacini.setOnClickListener {
            val intent= Intent(this, DomacicaActivity::class.java)
            startActivity(intent)
        }
    }
}