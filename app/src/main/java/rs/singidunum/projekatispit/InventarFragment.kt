package rs.singidunum.projekatispit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import rs.singidunum.projekatispit.databinding.FragmentInventarBinding

class InventarFragment : Fragment() {

    private var _binding: FragmentInventarBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: InventarAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInventarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = InventarAdapter(
            lista = emptyList(),
            onUpdateClick = { namirnica ->
                azurirajNamirnicuNaServeru(namirnica)
            },
            onDeleteClick = { id ->
                obrisiNamirnicuSaServera(id)
            }
        )

        binding.rvInventar.layoutManager = LinearLayoutManager(context)
        binding.rvInventar.adapter = adapter

        ucitajPodatkeSaInterneta()
    }

    fun prikaziDijalogZaPretragu() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Pretraži inventar")

        val input = EditText(requireContext())
        input.hint = "Npr. Pasulj..."
        builder.setView(input)

        builder.setPositiveButton("Traži") { _, _ ->
            val pojam = input.text.toString().trim()
            filtrirajInventar(pojam)
        }

        builder.setNegativeButton("Prikaži sve") { _, _ ->
            ucitajPodatkeSaInterneta()
        }

        builder.show()
    }


    private fun filtrirajInventar(upit: String) {
        if (upit.isEmpty()) {
            ucitajPodatkeSaInterneta()
            return
        }


        val api = preuzmiApi()
        api.dohvatiSveNamirnice().enqueue(object : Callback<List<Namirnica>> {
            override fun onResponse(call: Call<List<Namirnica>>, response: Response<List<Namirnica>>) {
                if (response.isSuccessful) {
                    val sveNamirnice = response.body() ?: emptyList()


                    val filtrirane = sveNamirnice.filter { namirnica ->
                        namirnica.naziv.contains(upit, ignoreCase = true)
                    }

                    if (filtrirane.isEmpty()) {
                        Toast.makeText(context, "Nema rezultata za: $upit", Toast.LENGTH_SHORT).show()
                    }

                    adapter.updateData(filtrirane)
                }
            }
            override fun onFailure(call: Call<List<Namirnica>>, t: Throwable) {
                Toast.makeText(context, "Greška pri pretrazi", Toast.LENGTH_SHORT).show()
            }
        })
    }


    fun prikaziDijalogZaDodavanje() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Nova namirnica")

        val input = EditText(requireContext())
        input.hint = "Unesi naziv (npr. Pasulj)"
        builder.setView(input)

        builder.setPositiveButton("Dodaj") { _, _ ->
            val naziv = input.text.toString()
            if (naziv.isNotEmpty()) {
                val nova = Namirnica(
                    id = "",
                    naziv = naziv,
                    tip = "Hrana",
                    jedinicaMere = "kg",
                    kolicina = 0.0,
                    status = "Nedostupno",
                    lokacija = "Špajz"
                )
                posaljiNovuNamirnicuNaServer(nova)
            }
        }
        builder.setNegativeButton("Otkaži", null)
        builder.show()
    }

    private fun posaljiNovuNamirnicuNaServer(namirnica: Namirnica) {
        val api = preuzmiApi()
        api.dodajNamirnicu(namirnica).enqueue(object : Callback<Namirnica> {
            override fun onResponse(call: Call<Namirnica>, response: Response<Namirnica>) {
                if (response.isSuccessful) {
                    Toast.makeText(context, "Uspešno dodato!", Toast.LENGTH_SHORT).show()
                    ucitajPodatkeSaInterneta()
                }
            }
            override fun onFailure(call: Call<Namirnica>, t: Throwable) {
                Toast.makeText(context, "Greška pri slanju", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun ucitajPodatkeSaInterneta() {
        val api = preuzmiApi()
        api.dohvatiSveNamirnice().enqueue(object : Callback<List<Namirnica>> {
            override fun onResponse(call: Call<List<Namirnica>>, response: Response<List<Namirnica>>) {
                if (response.isSuccessful) {
                    response.body()?.let { adapter.updateData(it) }
                }
            }
            override fun onFailure(call: Call<List<Namirnica>>, t: Throwable) {
                Toast.makeText(context, "Greška: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun azurirajNamirnicuNaServeru(namirnica: Namirnica) {
        val api = preuzmiApi()
        api.izmeniNamirnicu(namirnica.id, namirnica).enqueue(object : Callback<Namirnica> {
            override fun onResponse(call: Call<Namirnica>, response: Response<Namirnica>) {
                if (response.isSuccessful) {
                    ucitajPodatkeSaInterneta()
                }
            }
            override fun onFailure(call: Call<Namirnica>, t: Throwable) {
                Toast.makeText(context, "Neuspešno ažuriranje", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun obrisiNamirnicuSaServera(id: String) {
        val api = preuzmiApi()
        api.obrisiNamirnicu(id).enqueue(object : Callback<Namirnica> {
            override fun onResponse(call: Call<Namirnica>, response: Response<Namirnica>) {
                if (response.isSuccessful) {
                    Toast.makeText(context, "Obrisano!", Toast.LENGTH_SHORT).show()
                    ucitajPodatkeSaInterneta()
                }
            }
            override fun onFailure(call: Call<Namirnica>, t: Throwable) {
                Toast.makeText(context, "Greška pri brisanju", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun preuzmiApi(): InventarApi {
        return Retrofit.Builder()
            .baseUrl("https://69e916f855d62f34797a3eac.mockapi.io/api/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InventarApi::class.java)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}