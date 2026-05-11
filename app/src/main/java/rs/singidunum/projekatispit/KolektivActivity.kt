package rs.singidunum.projekatispit

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import rs.singidunum.projekatispit.databinding.ActivityKolektivBinding
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KolektivActivity : AppCompatActivity() {
    private lateinit var binding: ActivityKolektivBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityKolektivBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }




        binding.btnSlikajRacun.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            try {
                cameraLauncher.launch(intent)
            } catch (e: Exception) {
                android.util.Log.e("KAMERA_GRESKA", "Detalji: ${e.message}")
                Toast.makeText(this, "Greška: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }


        binding.btnSacuvajIzvestaj.setOnClickListener {
            sacuvajTekstoveLokalno()
            deliIzvestajNaDrive()
        }


        binding.btnResetujVikend.setOnClickListener {
            val builder = android.app.AlertDialog.Builder(this)
            builder.setTitle("Resetovanje podataka")
            builder.setMessage("Ovo će obrisati sve trenutne prijave i izveštaje. Da li ste sigurni?")
            builder.setPositiveButton("Da, resetuj") { _, _ -> resetujSvePodatke() }
            builder.setNegativeButton("Otkaži") { dialog, _ -> dialog.dismiss() }
            builder.show()
        }
    }
    private var uslikanRacunBitmap: Bitmap? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as? Bitmap
            if (imageBitmap != null) {

                uslikanRacunBitmap = imageBitmap

                Toast.makeText(this, "Račun uspešno uslikan!", Toast.LENGTH_SHORT).show()
                binding.btnSlikajRacun.setColorFilter(android.graphics.Color.GREEN)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        prikazBrojVolontera()
        ucitajSacuvaneTekstove()
    }

    private fun prikazBrojVolontera() {
        val sharedPrefs = getSharedPreferences("KolektivPrefs", MODE_PRIVATE)
        binding.tvNabavkaRezultat.text = sharedPrefs.getInt("count_nabavka", 0).toString()
        binding.tvSeckanje.text = sharedPrefs.getInt("count_seckanje", 0).toString()
        binding.tvKuvanje.text = sharedPrefs.getInt("count_kuvanje", 0).toString()
        binding.tvPakovanje.text = sharedPrefs.getInt("count_pakovanje", 0).toString()
        binding.podela.text = sharedPrefs.getInt("count_podela", 0).toString()
        binding.dezert.text = sharedPrefs.getInt("count_dezert", 0).toString()
        binding.prevoz.text = sharedPrefs.getInt("count_lutkarsko", 0).toString()
        binding.adrese.text = sharedPrefs.getInt("count_adrese", 0).toString()
    }

    private fun sacuvajTekstoveLokalno() {
        val sharedPrefs = getSharedPreferences("KolektivPrefs", MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        editor.putString("izvestaj_sastanak", binding.etIzvestajSastanak.text.toString())
        editor.putString("izvestaj_kuvanje", binding.etIzvestajKuvanje.text.toString())
        editor.putString("ukupno_potroseno", binding.etUkupnoPotroseno.text.toString())
        editor.apply()
    }

    private fun ucitajSacuvaneTekstove() {
        val sharedPrefs = getSharedPreferences("KolektivPrefs", MODE_PRIVATE)
        binding.etIzvestajSastanak.setText(sharedPrefs.getString("izvestaj_sastanak", ""))
        binding.etIzvestajKuvanje.setText(sharedPrefs.getString("izvestaj_kuvanje", ""))
        binding.etUkupnoPotroseno.setText(sharedPrefs.getString("ukupno_potroseno", ""))
    }


    private fun deliIzvestajNaDrive() {
        val datum = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        val sadrzajFajla = """
            SOLIDARNA KOLEKTIV - IZVEŠTAJ ($datum)
            -----------------------------------
            VOLONTERI:
            Nabavka: ${binding.tvNabavkaRezultat.text}
            Seckanje: ${binding.tvSeckanje.text}
            Kuvanje: ${binding.tvKuvanje.text}
            Pakovanje: ${binding.tvPakovanje.text}
            -----------------------------------
            IZVEŠTAJ SA SASTANKA:
            ${binding.etIzvestajSastanak.text}
            
            IZVEŠTAJ SA KUVANJA:
            ${binding.etIzvestajKuvanje.text}
            -----------------------------------
            TROŠKOVI:
            Ukupno potrošeno: ${binding.etUkupnoPotroseno.text} RSD
        """.trimIndent()

        try {
            //Kreiranje TXT fajla
            val txtFile = File(cacheDir, "Izvestaj_Kolektiv_$datum.txt")
            txtFile.writeText(sadrzajFajla)
            val txtUri = FileProvider.getUriForFile(this, "$packageName.provider", txtFile)

            val uris = arrayListOf<Uri>(txtUri)

            uslikanRacunBitmap?.let { bitmap ->
                val imgFile = File(cacheDir, "Racun_$datum.jpg")
                val fos = FileOutputStream(imgFile)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
                fos.close()
                val imgUri = FileProvider.getUriForFile(this, "$packageName.provider", imgFile)
                uris.add(imgUri)
            }


            val intent = Intent(Intent.ACTION_SEND_MULTIPLE)
            intent.type = "*/*" // Mešani tipovi (tekst + slika)
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

            startActivity(Intent.createChooser(intent, "Sačuvaj izveštaj i račun:"))

        } catch (e: Exception) {
            android.util.Log.e("SHARE_ERROR", e.message.toString())
            Toast.makeText(this, "Greška pri kreiranju fajlova", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetujSvePodatke() {
        val sharedPrefs = getSharedPreferences("KolektivPrefs", MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        editor.clear().apply()

        val domacicaPrefs = getSharedPreferences("MojaTodoLista", MODE_PRIVATE)
        domacicaPrefs.edit().remove("lista_zadataka").apply()

        // boja ikonice
        uslikanRacunBitmap = null
        binding.btnSlikajRacun.clearColorFilter()

        prikazBrojVolontera()
        ucitajSacuvaneTekstove()

        Toast.makeText(this, "Podaci su resetovani!", Toast.LENGTH_SHORT).show()
    }
}