package rs.singidunum.projekatispit

data class Namirnica(
    val id: String,
    val naziv: String,
    val tip: String,
    val jedinicaMere: String,
    val kolicina: Double,
    val status: String,
    val lokacija: String
)