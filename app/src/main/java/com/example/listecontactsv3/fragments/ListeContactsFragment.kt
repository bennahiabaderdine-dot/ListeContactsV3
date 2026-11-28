package com.example.listecontactsv3.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.listecontactsv3.R
import com.example.listecontactsv3.adapter.ContactAdapter
import com.example.listecontactsv3.data.ContactRepository
class ListeContactsFragment : Fragment() {

    private lateinit var adapter: ContactAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_liste_contacts,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(
            R.id.recyclerContacts
        )

        val recherche = view.findViewById<EditText>(
            R.id.edtRecherche
        )

        val aucun = view.findViewById<TextView>(
            R.id.txtAucunContact
        )

        val btnAjouter = view.findViewById<Button>(
            R.id.btnAjouterContact
        )

        btnAjouter.setOnClickListener {
            val fragment = DetailContactFragment()
            val bundle = Bundle()
            bundle.putInt("contact_id", -1)
            fragment.arguments = bundle

            parentFragmentManager.commit {
                replace(R.id.fragment_container, fragment)
                addToBackStack(null)
            }
        }

        val sortedList = ContactRepository.contacts.sortedBy { it.nom.lowercase() }

        adapter = ContactAdapter(sortedList) { contact ->

            val fragment = DetailContactFragment()

            val bundle = Bundle()
            bundle.putInt("contact_id", contact.id)

            fragment.arguments = bundle

            parentFragmentManager.commit {
                replace(R.id.fragment_container, fragment)
                addToBackStack(null)
            }
        }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        recherche.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

                val texte = s.toString().lowercase()

                val resultat = ContactRepository.contacts.filter { contact ->

                    contact.nom.lowercase().contains(texte) ||
                            contact.prenom.lowercase().contains(texte) ||
                            contact.telephone.lowercase().contains(texte)
                }.sortedBy { it.nom.lowercase() }

                adapter.updateList(resultat)

                if (resultat.isEmpty()) {
                    aucun.visibility = View.VISIBLE
                    recycler.visibility = View.GONE
                } else {
                    aucun.visibility = View.GONE
                    recycler.visibility = View.VISIBLE
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            val sortedList = ContactRepository.contacts.sortedBy { it.nom.lowercase() }
            adapter.updateList(sortedList)
        }
    }
}
