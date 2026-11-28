package com.example.listecontactsv3.fragments

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.listecontactsv3.R
import com.example.listecontactsv3.data.ContactRepository
import java.io.File

class DetailContactFragment : Fragment() {

    private var contactId = -1
    private var photoUri: Uri? = null
    private var nouvellePhotoUri: String? = null
    private var isActionHandled = false

    // Launcher pour la caméra
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val uri = photoUri
            if (success && uri != null) {
                nouvellePhotoUri = uri.toString()
                view?.findViewById<ImageView>(R.id.imgDetailPhoto)?.setImageURI(uri)
            } else {
                nouvellePhotoUri = null
                message("Prise de photo annulée")
            }
        }

    // Launcher pour la galerie
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                try {
                    requireContext().contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}

                nouvellePhotoUri = uri.toString()
                view?.findViewById<ImageView>(R.id.imgDetailPhoto)?.setImageURI(uri)
            } else {
                message("Sélection d'image annulée")
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_detail_contact,
            container,
            false
        )
    }

    private fun ouvrirCamera() {
        try {
            val dossier = requireContext().getExternalFilesDir("Pictures")
            if (dossier == null) {
                message("Stockage indisponible")
                return
            }
            dossier.mkdirs()
            val fichier = File.createTempFile("contact_${System.currentTimeMillis()}", ".jpg", dossier)
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                fichier
            )
            photoUri = uri
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            message("Impossible d'ouvrir la caméra")
        }
    }

    private fun message(texte: String) {
        context?.let {
            Toast.makeText(it, texte, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contactId = requireArguments().getInt("contact_id", -1)

        val nom = view.findViewById<EditText>(R.id.edtNom)
        val prenom = view.findViewById<EditText>(R.id.edtPrenom)
        val telephone = view.findViewById<EditText>(R.id.edtTelephone)
        val email = view.findViewById<EditText>(R.id.edtEmail)
        val latitude = view.findViewById<EditText>(R.id.edtLatitude)
        val longitude = view.findViewById<EditText>(R.id.edtLongitude)
        val image = view.findViewById<ImageView>(R.id.imgDetailPhoto)
        val btnSupprimer = view.findViewById<Button>(R.id.btnSupprimer)
        val btnEnregistrer = view.findViewById<Button>(R.id.btnEnregistrer)

        val contact = if (contactId != -1) ContactRepository.getContact(contactId) else null

        if (contactId != -1) {
            if (contact == null) {
                message("Contact introuvable")
                parentFragmentManager.popBackStack()
                return
            }
            // Afficher les informations du contact existant
            nom.setText(contact.nom)
            prenom.setText(contact.prenom)
            telephone.setText(contact.telephone)
            email.setText(contact.email)
            latitude.setText(contact.latitude?.toString() ?: "")
            longitude.setText(contact.longitude?.toString() ?: "")

            if (contact.photoUri != null) {
                try {
                    image.setImageURI(Uri.parse(contact.photoUri))
                } catch (_: Exception) {
                    image.setImageResource(android.R.drawable.ic_menu_camera)
                }
            }
            btnSupprimer.visibility = View.VISIBLE
        } else {
            // Nouveau contact
            btnSupprimer.visibility = View.GONE
        }

        nouvellePhotoUri = null
        photoUri = null

        // Choisir une photo depuis la galerie
        view.findViewById<Button>(R.id.btnGalerie).setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        // Prendre une photo
        view.findViewById<Button>(R.id.btnCamera).setOnClickListener {
            ouvrirCamera()
        }

        // Appeler
        view.findViewById<Button>(R.id.btnAppeler).setOnClickListener {
            val numero = telephone.text.toString().trim()
            if (numero.isBlank()) {
                telephone.error = "Numéro obligatoire"
            } else {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero"))
                try {
                    startActivity(intent)
                } catch (_: Exception) {
                    message("Aucune application téléphonique disponible")
                }
            }
        }

        // Envoyer un e-mail
        view.findViewById<Button>(R.id.btnEmail).setOnClickListener {
            val adresse = email.text.toString().trim()
            if (adresse.isBlank()) {
                email.error = "Adresse e-mail obligatoire"
            } else {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$adresse")
                }
                try {
                    startActivity(intent)
                } catch (_: Exception) {
                    message("Aucune application de messagerie disponible")
                }
            }
        }

        // Supprimer le contact avec boîte de dialogue de confirmation (Oui / Non)
        btnSupprimer.setOnClickListener {
            if (isActionHandled) return@setOnClickListener
            if (contactId != -1) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Confirmation de suppression")
                    .setMessage("Êtes-vous sûr de vouloir supprimer ce contact ?")
                    .setPositiveButton("Oui") { _, _ ->
                        isActionHandled = true
                        btnSupprimer.isEnabled = false
                        ContactRepository.deleteContact(contactId)
                        message("Contact supprimé")
                        parentFragmentManager.popBackStack()
                    }
                    .setNegativeButton("Non", null)
                    .show()
            }
        }

        // Enregistrer (Création ou Modification)
        btnEnregistrer.setOnClickListener {
            if (isActionHandled) return@setOnClickListener

            val nouveauNom = nom.text.toString().trim()
            val nouveauPrenom = prenom.text.toString().trim()
            val nouveauTelephone = telephone.text.toString().trim()
            val nouveauEmail = email.text.toString().trim()

            // 1. Validation Nom
            if (nouveauNom.isEmpty()) {
                nom.error = "Nom obligatoire"
                message("Le nom est obligatoire")
                return@setOnClickListener
            }
            val nameRegex = Regex("^[a-zA-ZÀ-ÿ\\s-]+$")
            if (nouveauNom.length < 2 || !nouveauNom.matches(nameRegex)) {
                nom.error = "Lettres uniquement, minimum 2 caractères"
                message("Nom invalide (lettres uniquement, min 2 caractères)")
                return@setOnClickListener
            }

            // 2. Validation Prénom
            if (nouveauPrenom.isEmpty()) {
                prenom.error = "Prénom obligatoire"
                message("Le prénom est obligatoire")
                return@setOnClickListener
            }
            if (nouveauPrenom.length < 2 || !nouveauPrenom.matches(nameRegex)) {
                prenom.error = "Lettres uniquement, minimum 2 caractères"
                message("Prénom invalide (lettres uniquement, min 2 caractères)")
                return@setOnClickListener
            }

            // 3. Validation Téléphone
            if (nouveauTelephone.isEmpty()) {
                telephone.error = "Téléphone obligatoire"
                message("Le téléphone est obligatoire")
                return@setOnClickListener
            }
            val phoneRegex = Regex("^\\d{8}$")
            if (!nouveauTelephone.matches(phoneRegex)) {
                telephone.error = "Exactement 8 chiffres"
                message("Téléphone invalide (exactement 8 chiffres)")
                return@setOnClickListener
            }

            // Vérification unicité du numéro de téléphone
            val existingContactWithPhone = ContactRepository.contacts.find { it.telephone == nouveauTelephone }
            if (existingContactWithPhone != null && (contactId == -1 || existingContactWithPhone.id != contactId)) {
                telephone.error = "Ce numéro existe déjà"
                message("Ce numéro de téléphone est déjà attribué à un autre contact")
                return@setOnClickListener
            }

            // 4. Validation E-mail
            if (nouveauEmail.isEmpty()) {
                email.error = "E-mail obligatoire"
                message("L'e-mail est obligatoire")
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(nouveauEmail).matches()) {
                email.error = "Format d'e-mail invalide (@ et domaine requis)"
                message("E-mail invalide (doit contenir @ et un domaine)")
                return@setOnClickListener
            }

            // 5. Validation Latitude & Longitude
            val texteLat = latitude.text.toString().trim()
            val texteLng = longitude.text.toString().trim()

            var nouvelleLat: Double? = null
            var nouvelleLng: Double? = null

            if (texteLat.isNotEmpty() || texteLng.isNotEmpty()) {
                nouvelleLat = texteLat.toDoubleOrNull()
                nouvelleLng = texteLng.toDoubleOrNull()

                if (nouvelleLat == null || nouvelleLng == null) {
                    message("Coordonnées GPS invalides (nombres attendus)")
                    return@setOnClickListener
                }

                if (nouvelleLat < -90 || nouvelleLat > 90) {
                    latitude.error = "Latitude entre -90 et 90"
                    message("Latitude doit être comprise entre -90 et 90")
                    return@setOnClickListener
                }

                if (nouvelleLng < -180 || nouvelleLng > 180) {
                    longitude.error = "Longitude entre -180 et 180"
                    message("Longitude doit être comprise entre -180 et 180")
                    return@setOnClickListener
                }
            }

            isActionHandled = true
            btnEnregistrer.isEnabled = false

            val finalPhotoUri = nouvellePhotoUri ?: contact?.photoUri

            if (contactId == -1) {
                // Créer un nouveau contact
                ContactRepository.addContact(
                    nouveauNom,
                    nouveauPrenom,
                    nouveauTelephone,
                    nouveauEmail,
                    finalPhotoUri,
                    nouvelleLat,
                    nouvelleLng
                )
                message("Contact ajouté avec succès")
            } else if (contact != null) {
                // Modifier le contact existant
                contact.nom = nouveauNom
                contact.prenom = nouveauPrenom
                contact.telephone = nouveauTelephone
                contact.email = nouveauEmail
                contact.latitude = nouvelleLat
                contact.longitude = nouvelleLng
                if (finalPhotoUri != null) {
                    contact.photoUri = finalPhotoUri
                }
                message("Contact modifié avec succès")
            }

            parentFragmentManager.popBackStack()
        }

        // Annuler sans enregistrer
        view.findViewById<Button>(R.id.btnAnnuler).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Voir sur la carte
        view.findViewById<Button>(R.id.btnCarte).setOnClickListener {
            val texteLat = latitude.text.toString().trim()
            val texteLng = longitude.text.toString().trim()

            val lat = texteLat.toDoubleOrNull()
            val lng = texteLng.toDoubleOrNull()

            if (lat == null || lng == null ||
                lat < -90 || lat > 90 ||
                lng < -180 || lng > 180
            ) {
                message("Coordonnées GPS absentes ou invalides")
            } else {
                val currentNom = nom.text.toString().trim().ifEmpty { "Contact" }
                val currentPrenom = prenom.text.toString().trim()
                val title = "$currentNom $currentPrenom".trim()

                val fragment = CarteContactFragment()
                val bundle = Bundle().apply {
                    putInt("contact_id", contactId)
                    putDouble("lat", lat)
                    putDouble("lng", lng)
                    putString("title", title)
                }
                fragment.arguments = bundle

                parentFragmentManager.commit {
                    replace(R.id.fragment_container, fragment)
                    addToBackStack(null)
                }
            }
        }
    }
}
