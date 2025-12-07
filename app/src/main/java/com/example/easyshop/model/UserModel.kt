package com.example.easyshop.model

data class UserModel(
    val name: String = "",
    val email: String = "",
    val userId: String = "",
    val favourites: List<String> = emptyList(),
    val cartItems : Map<String, Long> = emptyMap(),
    val address : String = ""
)
