package com.example.pokemon.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokemon.data.model.PokemonDetail
import com.example.pokemon.data.model.PokemonListItem
import com.example.pokemon.data.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// PokemonListScreen Ui State
data class PokemonListUiState(
    val pokemonList:List<PokemonListItem> = emptyList(),
    val isLoading:Boolean=false,
    val errorMessage:String?=null,
    val hasMore:Boolean=false,
    val isFetchingNextPage:Boolean=false,
    val searchQuery:String="",
    val favorites: Set<Int> = emptySet(),
    val selectedTab:PokemonTab=PokemonTab.ALL,
    val detailCache:Map<Int, PokemonDetail> =emptyMap(),
)

enum class PokemonTab{ALL,FAVORITES}
// DI inject repository
@HiltViewModel
class PokemonListViewModel @Inject constructor(
    private val repository: PokemonRepository
): ViewModel(){
    private val _uiState= MutableStateFlow(PokemonListUiState())
    val uiState: StateFlow<PokemonListUiState> =_uiState.asStateFlow()
    //first time page load
    fun fetchPokemonList(){
        if(_uiState.value.pokemonList.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }
            repository.fetchPage()
                .onSuccess { (items, hasMore)->
                    println("DEBUG-LIST-Screen-Vm-Api-success")
                    println("DEBUG-LIST-Screen-Vm-items:"+items+hasMore)

                    _uiState.update { state ->
                        state.copy(
                            pokemonList = state.pokemonList+items,
                            isLoading = false,
                            hasMore = hasMore,

                        )


                    }
                }
                .onFailure {
                    _uiState.update { state->
                        state.copy(
                            isLoading = false,
                            errorMessage="Failed to load list. Check connection and try again."
                        )
                    }
                }
        }


    }
    fun fetchNextPage(){
        println("fetchNext called"+_uiState.value.hasMore )
        val state = _uiState.value
        if( !state.hasMore  || state.isFetchingNextPage) return
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingNextPage = true) }
            repository.fetchPage()
                .onSuccess { (items,hasMore)->
                    _uiState.update { s ->
                        s.copy(
                            pokemonList = s.pokemonList+items,
                            hasMore=hasMore,
                            isFetchingNextPage = false
                        )
                    }
                    println("onSucess"+items)

                }
                .onFailure {
                    _uiState.update {
                        it.copy(isFetchingNextPage = false)
                    }
                }
        }
    }

    fun setSearchQuery(query:String){
        _uiState.update { it.copy(searchQuery = query) }
    }

    //** Computed field of displayList, filted by query + tab
    fun displayList(state: PokemonListUiState):List<PokemonListItem>{
        val source=if(state.selectedTab== PokemonTab.FAVORITES){
            state.pokemonList.filter { state.favorites.contains(it.id) }
        }else{
            state.pokemonList
        }
        val query=state.searchQuery.trim().lowercase()
        return if (query.isEmpty()) source
        else source.filter { it.name.contains(query) || it.id.toString().contains(query) }
    }

    // set selected Tab
    fun setSelectedTab(tab: PokemonTab){
        _uiState.update { it.copy(selectedTab = tab) }
    }

    // toggleFavorite
    fun toggleFavorite(id:Int){
        _uiState.update { state->
            val newFavs=state.favorites.toMutableSet()
            if(newFavs.contains(id)) newFavs.remove(id) else newFavs.add(id)
            state.copy(favorites = newFavs)
        }
    }

    // Fetch Detail
    fun fetchDetail(item: PokemonListItem){
        if(_uiState.value.detailCache.containsKey(item.id)) return
        viewModelScope.launch {
            repository.fetchDetail(item.id).onSuccess { detail ->
                _uiState.update{ state->
                    state.copy(detailCache = state.detailCache + (item.id to detail))
                }

            }
        }
    }




}