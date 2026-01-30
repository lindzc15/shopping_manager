package com.example.p3_lc.model

import kotlinx.serialization.Serializable

//to convert api response data to object
@Serializable
data class RecipeBasic (
    val strMeal: String,
    val strMealThumb: String,
    val idMeal: String
)

@Serializable
data class Meals(
    val meals: MutableList<RecipeBasic>
)