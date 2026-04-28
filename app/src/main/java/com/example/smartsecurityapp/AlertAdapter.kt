package com.example.smartsecurityapp

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class AlertAdapter(private val list: List<AlertModel>) :
    RecyclerView.Adapter<AlertAdapter.ViewHolder>() {


    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.alertImage)
        val time: TextView = view.findViewById(R.id.alertTime)
        val type: TextView = view.findViewById(R.id.alertType)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_alert, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.time.text = item.time
        holder.type.text = item.type

        Glide.with(holder.itemView.context)
            .load(item.image_url)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_delete)
            .into(holder.image)

        // 🔥 IMPORTANT: OPEN AlertActivity WITH DATA
        holder.itemView.setOnClickListener {

            val context = holder.itemView.context
            val intent = Intent(context, AlertActivity::class.java)

            intent.putExtra("image_url", item.image_url)
            intent.putExtra("time", item.time)
            intent.putExtra("type", item.type)

            context.startActivity(intent)
        }
    }


}
