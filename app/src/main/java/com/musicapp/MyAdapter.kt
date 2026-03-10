package com.musicapp

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class MyAdapter(
    val context: Activity,
    val dataList: List<Data>
) : RecyclerView.Adapter<MyAdapter.MyViewHolder>() {

    private lateinit var listener: onMusicClickListener
    interface onMusicClickListener {
        fun openMusic(position: Int)
    }
    fun setOnMusicClickListener(listen: onMusicClickListener) {
        listener = listen
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.each_item, parent, false)

        return MyViewHolder(view, listener)
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {

        val currData = dataList[position]

        Picasso.get().load(currData.album.cover)
            .into(holder.image)

        holder.name.text = currData.title
    }

    override fun getItemCount(): Int = dataList.size

    class MyViewHolder(itemView: View, listener: onMusicClickListener): RecyclerView.ViewHolder(itemView) {
        var image: ImageView
        var name: TextView
        init {
            image = itemView.findViewById(R.id.image)
            name = itemView.findViewById(R.id.name)

            itemView.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    listener.openMusic(pos)
                }
            }
        }
    }
}