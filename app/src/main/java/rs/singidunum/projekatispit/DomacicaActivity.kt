package rs.singidunum.projekatispit

import android.content.Context
import android.os.Bundle
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import rs.singidunum.projekatispit.databinding.ActivityDomacicaBinding

class DomacicaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDomacicaBinding

    //klucevi za SP
    private val PREFS_NAME = "MojaTodoLista"
    private val KEY_ZADACI = "lista_zadataka"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivityDomacicaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container_inventar, InventarFragment())
                .commit()
        }

        binding.btnPretraziInventar.setOnClickListener {

            val fragment = supportFragmentManager.findFragmentById(R.id.fragment_container_inventar) as? InventarFragment

            if (fragment != null) {
                fragment.prikaziDijalogZaPretragu()
            }
        }


        binding.btnDodajInventar.setOnClickListener {
            val fragment = supportFragmentManager.findFragmentById(R.id.fragment_container_inventar) as? InventarFragment

            if (fragment != null) {

                fragment.prikaziDijalogZaDodavanje()
            } else {
                Toast.makeText(this, "Greška: Fragment nije spreman!", Toast.LENGTH_SHORT).show()
            }
        }


        binding.btnDodajZadatak.setOnClickListener {
            val tekst = binding.etNoviZadatak.text.toString().trim()

            if (tekst.isNotEmpty()) {
                dodajCheckBoxUListu(tekst, false)
                sacuvajSveZadatke()
                binding.etNoviZadatak.text.clear()
            } else {
                Toast.makeText(this, "Niste uneli zadatak!", Toast.LENGTH_SHORT).show()
            }
        }
    }



    override fun onResume() {
        super.onResume()
        binding.containerZaZadatke.removeAllViews()
        ucitajZadatke()
    } //novi podaci

    private fun dodajCheckBoxUListu(tekst: String, isChecked: Boolean) {
        val noviCb = CheckBox(this)
        noviCb.text = tekst
        noviCb.textSize = 16f
        noviCb.isChecked = isChecked

        noviCb.setOnCheckedChangeListener { _, status ->
            sacuvajSveZadatke()
            if (status) {
                Toast.makeText(this, "Završeno: $tekst", Toast.LENGTH_SHORT).show()
            }
        }
        binding.containerZaZadatke.addView(noviCb)
    }

    private fun sacuvajSveZadatke() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val setZadataka = mutableSetOf<String>()

        for (i in 0 until binding.containerZaZadatke.childCount) {
            val child = binding.containerZaZadatke.getChildAt(i)
            if (child is CheckBox) {
                setZadataka.add("${child.text}|${child.isChecked}")
            }
        }

        editor.putStringSet(KEY_ZADACI, setZadataka)
        editor.apply()
    }

    private fun ucitajZadatke() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val setZadataka = prefs.getStringSet(KEY_ZADACI, null)

        setZadataka?.forEach { stavka ->
            val delovi = stavka.split("|")
            if (delovi.size == 2) {
                dodajCheckBoxUListu(delovi[0], delovi[1].toBoolean())
            }
        }
    }
}