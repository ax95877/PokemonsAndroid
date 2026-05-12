package com.example.pokemon.data.api

import com.example.pokemon.data.model.PokemonDetail
import com.example.pokemon.data.model.PokemonListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokemonApiService {
    // Retrofit get all pokemon
    @GET("pokemon")
    suspend fun  getPokemonList(
        @Query("limit") limit:Int,
        @Query("offset") offset:Int
    ): PokemonListResponse
    @GET("pokemon/{id}")
    suspend fun getPokemonDetail(
        @Path("id") id:Int
    ): PokemonDetail
}