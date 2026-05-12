package com.example.pokemon.data.model

import com.google.gson.annotations.SerializedName

data class PokemonListResponse (
    val count:Int,
    val next:String?,
    val results: List<PokemonListItem>
)
data class PokemonListItem(
    val name: String,
    val url:String
){
    // Calculated id field, derived from the trailing segment of the url
    val id: Int get()=url.trimEnd('/').substringAfterLast('/').toIntOrNull()?:0
}

//----Detail----
data class PokemonDetail(
    val id:Int,
    val name:String,
    val weight:Int,
    val height:Int,
    @SerializedName("base_experience") val baseExperience:Int?,
    val sprites:PokemonSprites,
    val types:List<PokemonTypeSlot>,
    val stats:List<PokemonStatSlot>,
    val abilities:List<PokemonAbilitySlot>
) {
    // Calculated fields
    val displayName: String get() = name.replaceFirstChar { it.uppercase() }
    val primaryTypeName: String get() = types.firstOrNull()?.type?.name ?: "normal"
    val heightString: String get() = "%.1f m".format(height / 10.0)
    val weightString: String get() = "%.1f kg".format(weight / 10.0)
    val artworkUrl: String?
        get() = sprites.other?.officialArtwork?.frontDefault ?: sprites.frontDefault
}

//Sprites
data class PokemonSprites(
    @SerializedName("front_default") val frontDefault:String?,
    val other:OtherSprites?
)
data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtwork?

)
data class OfficialArtwork(
    @SerializedName("front_default") val frontDefault:String?
)

//-----Sub Type
data class PokemonTypeSlot(
    val slot:Int,
    val type: NamedResource
)
data class NamedResource(
    val name: String,
    val url:String
)
data class PokemonStatSlot(
    @SerializedName("base_stat") val baseStat : Int,
    val stat: NamedResource
)
data class PokemonAbilitySlot(
    val ability: NamedResource,
    @SerializedName("is_hidden") val isHidden: Boolean
)