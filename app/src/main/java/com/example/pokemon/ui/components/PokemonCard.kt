package com.example.pokemon.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.pokemon.data.model.PokemonDetail
import com.example.pokemon.data.model.PokemonListItem
import com.example.pokemon.ui.theme.PokemonTypeColor

@Composable
fun PokemonCard(
    item: PokemonListItem,
    detail: PokemonDetail?,
    isFavorite: Boolean,
    onToggleFavorite:()->Unit,
    onFetchDetail:()->Unit,
    modifier:Modifier= Modifier
) {
    // Variables
    val typeColor by animateColorAsState(
        targetValue=detail?.let { PokemonTypeColor(it.primaryTypeName)}?:Color.Gray,
        animationSpec=spring(stiffness = 300f),
        label="card_type_color_${item.id}"
    )
    val starScale by animateFloatAsState(
        targetValue = if(isFavorite) 2.4f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
        label="start_scale_${item.id}"
    )

    // View Loading
    LaunchedEffect(item.id) { onFetchDetail() }

    // Items in a row
    Row(
        modifier=modifier.fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(14.dp),
                ambientColor=typeColor.copy(alpha = 0.17f),
                spotColor=typeColor.copy(alpha = 0.17f)
            )
        .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1E1E2E))
    ){

        println("DEBUG-Card-Detail"+detail)
        // Left accent Color
        Box(
            modifier= Modifier.width(5.dp)
                .height(106.dp)
                .background(typeColor)
        )

        // Right content
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier= Modifier
                .padding(start=12.dp,top=8.dp, bottom = 8.dp)
                .weight(1f)
        ){
            // Artwork Image
            ArtworkImage(
                url=detail?.artworkUrl,
                typeColor=typeColor,
                isLoading=detail==null,
                modifier=Modifier.size(90.dp)
            )
            Spacer(Modifier.size(14.dp))
            // Info in a column
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ){
                // Number
                Text(
                    text="#%3d".format(item.id),
                    color=Color.White.copy(alpha = 0.45f),
                    fontSize=11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
                // Name
                Text(
                    text=detail?.displayName?:item.name.replaceFirstChar { it.uppercase() },
                    color=Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Favorite Button
            IconButton(
                onClick = onToggleFavorite,
                modifier= Modifier
                    .padding(end=6.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if(isFavorite) Color(0xFFFCD02C).copy(alpha = 0.15f)
                        else Color.White.copy(alpha = 0.07f)
                    )
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if(isFavorite) "Remove" else "Add",
                    tint=if(isFavorite) Color(0xFFFCD02C) else Color.Gray.copy(alpha=0.5f),
                    modifier=Modifier.graphicsLayer{
                        scaleX=starScale
                        scaleY=starScale
                    }
                )
            }
        }

    }

}

@Composable
private fun ArtworkImage(
    url:String?,
    typeColor:Color,
    isLoading:Boolean,
    modifier:Modifier= Modifier
){
    Box(
        contentAlignment = Alignment.Center,
        modifier=modifier.clip(CircleShape)
            .background(typeColor.copy(alpha = 0.12f))

    ){
        when{
            isLoading->{
                CircularProgressIndicator(
                    color = typeColor,
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.dp
                )
            }
            url!=null->{
                SubcomposeAsyncImage(
                    model=url,
                    null,
                    contentScale = ContentScale.Fit,
                    loading={
                        CircularProgressIndicator(
                            color=typeColor,
                            modifier= Modifier.size(24.dp),
                            strokeWidth=2.dp
                        )
                    },
                    error={},
                    modifier= Modifier.fillMaxWidth()
                        .padding(4.dp)
                )
            }
        }
    }

}