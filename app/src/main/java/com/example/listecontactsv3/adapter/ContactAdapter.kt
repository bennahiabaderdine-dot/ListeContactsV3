package com.example.listecontactsv3.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.listecontactsv3.R
import com.example.listecontactsv3.model.Contact
class ContactAdapter(
    private var liste: List<Contact>,
    private val onClick: (Contact) -> Unit
): RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {
    class ContactViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val photo: ImageView = view.findViewById(R.id.imgPhoto)
        val nom: TextView = view.findViewById(R.id.txtNom)
        val prenom: TextView = view.findViewById(R.id.txtPrenom)
        val telephone: TextView =
            view.findViewById(R.id.txtTelephone)
    }
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(view)
    }
    override fun onBindViewHolder(
        holder: ContactViewHolder,
        position: Int
    ) {
        val contact = liste[position]
        holder.nom.text = contact.nom
        holder.prenom.text = contact.prenom
        holder.telephone.text = contact.telephone
        holder.itemView.setOnClickListener {
            onClick(contact)
        }
    }
    override fun getItemCount(): Int {
        return liste.size
    }
    fun updateList(nouvelleListe: List<Contact>) {
        liste = nouvelleListe
        notifyDataSetChanged()
    }
}