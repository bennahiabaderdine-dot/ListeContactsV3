package com.example.listecontactsv3.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.listecontactsv3.R
import com.example.listecontactsv3.data.ContactRepository
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class CarteContactFragment : Fragment(), OnMapReadyCallback {

    private var contactId = -1
    private var argLat: Double = -999.0
    private var argLng: Double = -999.0
    private var argTitle: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_carte_contact, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contactId = arguments?.getInt("contact_id", -1) ?: -1
        argLat = arguments?.getDouble("lat", -999.0) ?: -999.0
        argLng = arguments?.getDouble("lng", -999.0) ?: -999.0
        argTitle = arguments?.getString("title") ?: "Contact"

        val hasValidArgs = argLat >= -90 && argLat <= 90 && argLng >= -180 && argLng <= 180
        val contact = if (contactId != -1) ContactRepository.getContact(contactId) else null

        if (!hasValidArgs && (contact == null || contact.latitude == null || contact.longitude == null ||
            contact.latitude!! < -90 || contact.latitude!! > 90 ||
            contact.longitude!! < -180 || contact.longitude!! > 180
        )) {
            Toast.makeText(context, "Coordonnées GPS absentes ou invalides", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
            return
        }

        val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        val hasValidArgs = argLat >= -90 && argLat <= 90 && argLng >= -180 && argLng <= 180
        val lat: Double
        val lng: Double
        val title: String

        if (hasValidArgs) {
            lat = argLat
            lng = argLng
            title = argTitle
        } else {
            val contact = if (contactId != -1) ContactRepository.getContact(contactId) else null
            if (contact != null && contact.latitude != null && contact.longitude != null) {
                lat = contact.latitude!!
                lng = contact.longitude!!
                title = "${contact.nom} ${contact.prenom}"
            } else {
                return
            }
        }

        val latLng = LatLng(lat, lng)
        googleMap.addMarker(MarkerOptions().position(latLng).title(title))
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
    }
}
