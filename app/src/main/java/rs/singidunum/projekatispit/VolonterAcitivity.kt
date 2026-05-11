package rs.singidunum.projekatispit

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import rs.singidunum.projekatispit.databinding.ActivityVolonterBinding
import java.io.File

class VolonterAcitivity : AppCompatActivity() {

    private lateinit var binding: ActivityVolonterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityVolonterBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        binding.buttonPrijava.setOnClickListener {
            sacuvajPrijave()
        }


        binding.btnRecepti.setOnClickListener {
            otvoriPdf(R.raw.kuvar, "solidarni_kuvar")
        }

        binding.btnManifest.setOnClickListener {
            otvoriPdf(R.raw.upustvo, "uputstvo_za_volontere")
        }
    }

    private fun sacuvajPrijave() {
        val sharedPrefs = getSharedPreferences("KolektivPrefs", MODE_PRIVATE)
        val editor = sharedPrefs.edit()

        // Proveravamo svaki CheckBox i povećavamo brojač ako je štikliran
        if (binding.nabavkaCheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_nabavka", 0)
            editor.putInt("count_nabavka", trenutno + 1)
        }
        if (binding.seckanjeCheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_seckanje", 0)
            editor.putInt("count_seckanje", trenutno + 1)
        }
        if (binding.dezertCheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_dezert", 0)
            editor.putInt("count_dezert", trenutno + 1)
        }
        if (binding.kuvanjeCheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_kuvanje", 0)
            editor.putInt("count_kuvanje", trenutno + 1)
        }
        if (binding.pakovanjecheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_pakovanje", 0)
            editor.putInt("count_pakovanje", trenutno + 1)
        }
        if (binding.podelaCheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_podela", 0)
            editor.putInt("count_podela", trenutno + 1)
        }
        if (binding.lutkarskocheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_lutkarsko", 0)
            editor.putInt("count_lutkarsko", trenutno + 1)
        }
        if (binding.adreseCheckBox.isChecked) {
            val trenutno = sharedPrefs.getInt("count_adrese", 0)
            editor.putInt("count_adrese", trenutno + 1)
        }

        editor.apply()

        Toast.makeText(this, "Uspešno ste se prijavili!", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun otvoriPdf(resId: Int, imeFajla: String) {
        try {
            val inputStream = resources.openRawResource(resId)
            val tempFile = File(cacheDir, "$imeFajla.pdf")
            tempFile.outputStream().use { inputStream.copyTo(it) }

            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.provider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(uri, "application/pdf")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Nema aplikacije za otvaranje PDF-a", Toast.LENGTH_SHORT).show()
        }
    }
}