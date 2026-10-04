package com.example.movieproject

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import jp.wasabeef.glide.transformations.RoundedCornersTransformation

private const val TAG = "PersonAdapter"

class PersonAdapter(private val context: Context, private val people: List<Person>) :
    RecyclerView.Adapter<PersonAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_person, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Get the individual person and bind to holder
        val person = people[position]
        holder.bind(person)
    }

    override fun getItemCount() = people.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView),
        View.OnClickListener {

        // Member variables for any view that will be set
        private val nameTextView = itemView.findViewById<TextView>(R.id.personName)
        private val departmentTextView = itemView.findViewById<TextView>(R.id.personDepartment)
        private val imageView = itemView.findViewById<ImageView>(R.id.personImage)

        init {
            itemView.setOnClickListener(this)
        }

        fun bind(person: Person) {
            // Set item views based on views and data model
            nameTextView.text = person.name
            departmentTextView.text = context.getString(R.string.department, person.knownForDepartment)

            val radius = 30
            val margin = 0
            Glide.with(context)
                .load(person.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .transform(MultiTransformation(CenterCrop(), RoundedCornersTransformation(radius, margin)))
                .into(imageView)
        }

        override fun onClick(v: View?) {
            // Get selected person
            val person = people[absoluteAdapterPosition]

            // Navigate to Details screen and pass selected person
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra(PERSON_EXTRA, person)
            context.startActivity(intent)
        }
    }
}