package com.example.pokemon.ui.theme

import androidx.compose.ui.graphics.Color


// Get the hex color from a typeName
fun PokemonTypeColor(typeName:String) : Color = when(typeName.lowercase()){
    "fire" ->Color(0xFFFF6B35)
    "water"    -> Color(0xFF4F94CD)
    "grass"    -> Color(0xFF6DB33F)
    "electric" -> Color(0xFFF7D02C)
    "psychic"  -> Color(0xFFF95587)
    "ice"      -> Color(0xFF96D9D6)
    "dragon"   -> Color(0xFF6F35FC)
    "dark"     -> Color(0xFF705746)
    "fairy"    -> Color(0xFFD685AD)
    "fighting" -> Color(0xFFC22E28)
    "flying"   -> Color(0xFFA98FF3)
    "poison"   -> Color(0xFFA33EA1)
    "ground"   -> Color(0xFFE2BF65)
    "rock"     -> Color(0xFFB6A136)
    "bug"      -> Color(0xFFA6B91A)
    "ghost"    -> Color(0xFF735797)
    "steel"    -> Color(0xFFB7B7CE)
    else->Color(0xFFA8A77A)
    }
