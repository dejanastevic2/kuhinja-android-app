package rs.singidunum.projekatispit

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface InventarApi {
    @GET("inventar")
    fun dohvatiSveNamirnice(): Call<List<Namirnica>>

    @POST("inventar")
    fun dodajNamirnicu(@Body namirnica: Namirnica): Call<Namirnica>

    @PUT("inventar/{id}")
    fun izmeniNamirnicu(@Path("id") id: String, @Body namirnica: Namirnica): Call<Namirnica>

    @DELETE("inventar/{id}")
    fun obrisiNamirnicu(@Path("id") id: String): Call<Namirnica>
}
