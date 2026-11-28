package com.example.listecontactsv3.model
import java.io.Serializable
data class Contact(
    var id: Int,
    var nom: String,
    var prenom: String,
    var telephone: String,
    var email: String,
    var photoUri: String? = null,
    var latitude: Double? = null,
    var longitude: Double? = null
):Serializable