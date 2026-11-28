package com.example.listecontactsv3.data
import com.example.listecontactsv3.model.Contact
object ContactRepository {
    val contacts = mutableListOf(
        Contact(
            1, "Ben Ali", "Ahmed",
            "22111222", "ahmed@gmail.com",
            null, 36.8000, 10.1800
        ),
        Contact(
            2, "Trabelsi", "Mohamed",
            "22333444", "mohamed@gmail.com",
            null, 33.8869, 10.0982
        ),
        Contact(
            3, "Mansour", "Sarra",
            "55444555", "sarra@gmail.com",
            null, 36.8065, 10.1815
        ),
        Contact(
            4, "Jaziri", "Youssef",
            "99888777", "youssef@gmail.com"
        ),
        Contact(
            5, "Khalifa", "Amira",
            "55666777", "amira@gmail.com",
            null, 35.8256, 10.6369
        )
    )

    fun getContact(id: Int): Contact? {
        return contacts.find { it.id == id }
    }

    fun addContact(nom: String, prenom: String, telephone: String, email: String, photoUri: String?, latitude: Double?, longitude: Double?): Contact {
        val newId = (contacts.maxOfOrNull { it.id } ?: 0) + 1
        val contact = Contact(newId, nom, prenom, telephone, email, photoUri, latitude, longitude)
        contacts.add(contact)
        return contact
    }

    fun deleteContact(id: Int) {
        contacts.removeAll { it.id == id }
    }
}
