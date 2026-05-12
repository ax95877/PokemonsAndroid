package com.example.pokemon.data.repository

import com.example.pokemon.data.api.PokemonApiService
import com.example.pokemon.data.model.PokemonDetail
import com.example.pokemon.data.model.PokemonListItem
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

// DI inject Pokemon api
@Singleton
class PokemonRepository @Inject constructor(
    private val api: PokemonApiService
){
    private val mutex=Mutex()
    private val pageSize=20
    private var currentOffset=0

    // In-Memory cache
    private val detailCache=mutableMapOf<Int, PokemonDetail>()
    suspend fun fetchPage(): Result<Pair<List<PokemonListItem>,Boolean>> = mutex.withLock {
        runCatching{
            val response = api.getPokemonList(limit = pageSize, offset = currentOffset)
            currentOffset += response.results.size
            val hasMore = response.next != null
            response.results to hasMore
        }
    }

    suspend fun fetchDetail(id:Int):Result<PokemonDetail>{
        detailCache[id]?.let {return Result.success(it)}
        return runCatching {
            val detail=api.getPokemonDetail(id)
            println("DEBUG-Repository-Deatil"+detail)
            detailCache[id]=detail
            detail
        }
    }
}