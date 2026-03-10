package com.musicapp

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView
import com.squareup.picasso.Picasso

class ArtistAdapter(val context: Activity, val dataList: List<Artist?>):
RecyclerView.Adapter<ArtistAdapter.MyViewHolder>() {

    lateinit var listener: onClickListener

    interface onClickListener {
        fun onClicking(position: Int)
    }
    fun setOnItemClickListener(listener: onClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        return MyViewHolder (
            LayoutInflater.from(parent.context).
                inflate(R.layout.each_item_artist, parent, false),
            listener
        )
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        val currPosition = dataList[position]
        if(currPosition != null) {
            holder.name.text = currPosition.name
            Picasso.get().load(currPosition.picture_medium).into(holder.img)
        } else {
            holder.name.text = ""
            holder.img.setImageDrawable(null)
        }
    }

    override fun getItemCount(): Int = dataList.size

    class MyViewHolder(itemView: View, listener: onClickListener): RecyclerView.ViewHolder(itemView) {
        val img = itemView.findViewById<ShapeableImageView>(R.id.artistImg)
        val name = itemView.findViewById<TextView>(R.id.artistName)

        init {
            itemView.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) listener.onClicking(pos)
            }
        }
    }
}