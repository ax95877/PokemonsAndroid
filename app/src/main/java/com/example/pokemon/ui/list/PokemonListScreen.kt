package com.example.pokemon.ui.list

import android.R.attr.fontWeight
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pokemon.ui.theme.DarkBlue
import com.example.pokemon.ui.theme.DeepNavy
import com.example.pokemon.ui.theme.RichBlue
import java.nio.file.WatchEvent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.text.style.TextAlign
import com.example.pokemon.ui.components.PokemonCard


// DI inject view model
@Composable
fun PokemonListScreen(
    viewmodel: PokemonListViewModel= hiltViewModel()
) {
    val listState=rememberLazyListState()
    val state by viewmodel.uiState.collectAsState()
    val displayList=viewmodel.displayList(state)

    // Need to fetch first-time page load
    LaunchedEffect(Unit) {
        viewmodel.fetchPokemonList()
        //println("DEBUG-List-Screen-Size:"+viewmodel.uiState.value.pokemonList.size)
    }
    // The background has linerGradient
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors=listOf(DeepNavy, DarkBlue, RichBlue)
                )
            )
    ) {


        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            Alignment.CenterHorizontally

        ) {
            //Spacer
            Spacer(modifier = Modifier
                .size(60.dp))
            //Tab : Switch between ALL / Favorites
            TabBar(
                selectedTab = state.selectedTab,
                favoriteCount = state.favorites.count(),
                onTabSelected = {viewmodel.setSelectedTab(it)}
            )
            // SearchBar
            SearchBar(
                query=state.searchQuery,
                onQueryChange={viewmodel.setSearchQuery(it)}
            )


            //println("DEBUG-List-Screen-Size:" + state.pokemonList.size)
            //println("DEBUG-List-Screen-List:" + state.pokemonList)

            //Content of the list, Switch if status(Loading, error empty) changes
            AnimatedContent(
                targetState = Triple(state.isLoading, state.errorMessage, displayList.isEmpty()),
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                },
                label = "content_state"
            )  { (isLoading,error,isEmpty)->
                when {
                    isLoading -> LoadingState()
                    error !=null ->ErrorState(error){viewmodel.fetchPokemonList()}
                    isEmpty-> EmptyState(tab=state.selectedTab, query = state.searchQuery)
                    else -> {
                        LazyColumn(
                            state = listState
                        ) {
                            //The list goes here
                            itemsIndexed(
                                items = displayList,
                                key = { _, item -> item.id }
                            ) { _, item ->

                                PokemonCard(
                                    item=item,
                                    detail=state.detailCache[item.id],
                                    isFavorite = state.favorites.contains(item.id),
                                    onToggleFavorite = { viewmodel.toggleFavorite(item.id)},
                                    onFetchDetail={viewmodel.fetchDetail(item)},
                                    modifier= Modifier.clickable{println("Will impl")}
                                )

                            }
                            // Infinity-scroll trigger only appear on All Tab and no Search query
                            if (state.selectedTab == PokemonTab.ALL && state.searchQuery.isBlank()) {
                                item(key = "scroll_trigger") {
                                    //Infinite Scrolling triggergoes here
                                    InfiniteScrollTrigger(
                                        isFetchingNextPage = state.isFetchingNextPage,
                                        hasMore = state.hasMore,
                                        totalLoaded = state.pokemonList.size,
                                        onTrigger = { viewmodel.fetchNextPage() }
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }
    }
}

//-------Infinite Scroll Trigger-----------
@Composable
private fun InfiniteScrollTrigger(
    isFetchingNextPage:Boolean,
    hasMore:Boolean,
    totalLoaded:Int,
    onTrigger: () -> Unit
){
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp)
    ){
        when {
            isFetchingNextPage->{
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ){
                    CircularProgressIndicator(
                        color=Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Loading more...",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 13.sp
                    )
                }
            }
            !hasMore->{
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier= Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ){
                    Text("all", fontSize = 13.sp)
                    Text("$totalLoaded Pokemon loaded",
                        color = Color.White.copy(0.4f),
                        fontSize=12.sp,
                        fontWeight= FontWeight.SemiBold
                        )
                }
            }
            else->{
                LaunchedEffect(Unit) { onTrigger()}
            }
        }

    }
}

//-------SearchBar------------
@Composable
private fun SearchBar(
    query:String,
    onQueryChange:(String)->Unit
){
    BasicTextField(
        value=query,
        onValueChange = onQueryChange,
        textStyle= TextStyle(
            color=Color.White,
            fontSize = 15.sp
        ),
        singleLine = true,
        decorationBox = { inner->
            if(query.isEmpty()){
                Text(
                    "Search by name or #",
                    color=Color.White.copy(alpha = 0.5f),
                    fontSize = 15.sp
                )
            }
            inner()
        }
    )
}

//-----------TabBar------------
@Composable
private fun TabBar(
    selectedTab: PokemonTab,
    favoriteCount: Int,
    onTabSelected: (PokemonTab)->Unit
){
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier= Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.07f))

    ){
        // Two Tab Button
        TabButton(
            title="All",
            icon=Icons.Filled.GridView,
            isSelected = selectedTab== PokemonTab.ALL,
            badge=null,
            onClick={onTabSelected(PokemonTab.ALL)},
            modifier=Modifier.weight(1f)
        )
        TabButton(
            title="Favorites",
            icon=Icons.Filled.Star,
            isSelected = selectedTab== PokemonTab.FAVORITES,
            badge=null,
            onClick={onTabSelected(PokemonTab.FAVORITES)},
            modifier=Modifier.weight(1f)
        )
    }
}
@Composable
private fun TabButton(
    title:String,
    icon: ImageVector,
    isSelected:Boolean,
    badge:Int?,
    onClick:()->Unit,
    modifier: Modifier=Modifier
    ){
    val bgColor by animateColorAsState(
        targetValue = if(isSelected) Color.White.copy(alpha = 0.15f) else Color.Transparent,
        animationSpec = spring(stiffness = 300f),
        label="tab_bg_$title"
    )
    val contentColor by animateColorAsState(
        targetValue = if(isSelected) Color.White else Color.White.copy(alpha = 0.45f),
        animationSpec = spring(stiffness = 300f),
        label="tab_bg_$title"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier= Modifier
            .padding(4.dp)
        .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable{onClick()}
            .padding(vertical = 10.dp, horizontal = 8.dp)
    ){
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (badge != null) {
                Text(
                    text = "$badge",
                    color = Color.Black,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFCD02C).copy(alpha = 0.9f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }

}

//---------Auxiliary States----------
@Composable fun LoadingState(){
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)){
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
            Text(
                "Loading...",
                color=Color.White.copy(alpha = 0.7f),
                fontSize=15.sp
            )

        }
    }
}

@Composable fun ErrorState(message:String,onRetry:()->Unit){
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ){
            Text("xxx",fontSize=44.sp)
            Text(
                text=message,
                color=Color.White.copy(alpha = 0.7f),
                textAlign= TextAlign.Center,
                fontSize=14.sp
            )
            Button(
                onClick=onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ){
                Text("Retry")
            }
        }
    }
}

@Composable fun EmptyState(tab: PokemonTab, query:String){
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier= Modifier.padding(horizontal = 32.dp)
        ){
            Text(
                text = if(tab == PokemonTab.ALL) "All" else "Fav",
                fontSize = 44.sp
            )
            Text(
                text= if (tab== PokemonTab.ALL)
                "No Pokemon match $query.\n Try searching for something else"
                else
                "No favorites yet.",
                color=Color.White.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                fontSize = 14.sp

            )

        }
    }

}


