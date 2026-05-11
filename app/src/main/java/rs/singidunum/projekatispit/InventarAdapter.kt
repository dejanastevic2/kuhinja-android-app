package rs.singidunum.projekatispit

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import rs.singidunum.projekatispit.databinding.ItemNamirnicaBinding

class InventarAdapter(
    private var lista: List<Namirnica>,
    private val onUpdateClick: (Namirnica) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<InventarAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemNamirnicaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNamirnicaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val namirnica = lista[position]

        holder.binding.apply {
            tvNazivNamirnice.text = namirnica.naziv
            tvKolicina.text = "${namirnica.kolicina} ${namirnica.jedinicaMere}"
            tvLokacija.text = namirnica.lokacija
            tvStatus.text = namirnica.status


            if (namirnica.status == "Dostupno") {
                tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                tvStatus.setTextColor(Color.parseColor("#C62828"))
            }


            ivObrisi.setOnClickListener {
                onDeleteClick(namirnica.id)
            }


            btnPlus.setOnClickListener {
                val trenutnaKol = namirnica.kolicina.toString().toDoubleOrNull() ?: 0.0
                val nova = namirnica.copy(kolicina = trenutnaKol + 1)
                onUpdateClick(nova)
            }


            btnMinus.setOnClickListener {
                val trenutnaKol = namirnica.kolicina.toString().toDoubleOrNull() ?: 0.0
                if (trenutnaKol > 0) {
                    val nova = namirnica.copy(kolicina = trenutnaKol - 1)
                    onUpdateClick(nova)
                }
            }


            tvStatus.setOnClickListener {
                val noviStatus = if (namirnica.status == "Dostupno") "Nedostupno" else "Dostupno"
                val nova = namirnica.copy(status = noviStatus)
                onUpdateClick(nova)
            }
        }
    }

    override fun getItemCount() = lista.size

    fun updateData(novaLista: List<Namirnica>) {
        lista = novaLista
        notifyDataSetChanged()
    }
}