//package com.musicapp
//
//import android.app.Activity
//import android.content.Intent
//import android.media.MediaPlayer
//import android.util.Log.i
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.SeekBar
//import android.widget.TextView
//import androidx.core.content.ContextCompat
//import androidx.core.content.ContextCompat.startActivity
//import androidx.core.net.toUri
//import androidx.recyclerview.widget.RecyclerView
//import com.squareup.picasso.Picasso
//
//class MyAdapter(val context: Activity, val dataList: List<Data>):
//RecyclerView.Adapter<MyAdapter.MyViewHolder>() {
//
//    lateinit var listener: onClickListener
//    interface onClickListener {
//        fun onClicking(position: Int)
//    }
//    fun setOnItemClickListener(listen: onClickListener) {
//        listener = listen
//    }
//    lateinit var controller: onMusicClickListener
//    interface onMusicClickListener {
//        fun onPlay(position: Int)
//        fun onPause(position: Int)
//        fun onStop(position: Int)
//        fun onSeek(position: Int, progress: Int)
//    }
//    fun setOnMusicClickListener(listen: onMusicClickListener) {
//        controller = listen
//    }
//
//    private val progressMap = mutableMapOf<Int, Int>()
//
//    fun updateProgress(position: Int, progress: Int) {
//        progressMap[position] = progress
//        notifyItemChanged(position)
//    }
//
//    override fun onCreateViewHolder(
//        parent: ViewGroup,
//        viewType: Int
//    ): MyViewHolder {
//        return MyViewHolder(
//            LayoutInflater.from(parent.context).
//            inflate(
//                R.layout.each_item,
//                parent,
//                false
//            )
//        )
//    }
//
//    override fun onBindViewHolder(
//        holder: MyViewHolder,
//        position: Int
//    ) {
//        val currData = dataList[position]
////        val mediaPlayer = MediaPlayer.create(context, currData.preview.toUri())
//        Picasso.get().load(currData.album.cover).into(holder.image)
//        holder.name.text = currData.title
//
//        holder.play.setOnClickListener {
//            val pos = holder.adapterPosition
//            if(pos != RecyclerView.NO_POSITION) {
//                controller.onPlay(pos)
//                holder.play.visibility = View.INVISIBLE
//                holder.pause.visibility = View.VISIBLE
//            }
////            mediaPlayer.start()
//        }
////            mediaPlayer.pause()
//        val pos = holder.adapterPosition
//        if (pos != RecyclerView.NO_POSITION) {
//            controller.onStop(pos)
//            holder.pause.visibility = View.INVISIBLE
//            holder.play.visibility = View.VISIBLE
//        }
//        holder.stop.setOnClickListener {
//            controller.onStop(position)
////            mediaPlayer.pause()
////            mediaPlayer.seekTo(0)
//            holder.pause.visibility = View.INVISIBLE
//            holder.play.visibility = View.VISIBLE
//        }
//
//        holder.seekBar.max = currData.duration
//        holder.seekBar.progress = progressMap[position] ?: 0
//        holder.seekBar.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
//            override fun onProgressChanged(
//                p0: SeekBar?,
//                p1: Int,
//                p2: Boolean
//            ) {
////                p1 is progress, p2 is fromUser
//                val pos = holder.adapterPosition
//                if (pos != RecyclerView.NO_POSITION && p2) {
//                    controller.onSeek(pos, p1)
//                }
////                if(p2) mediaPlayer.seekTo(p1)
//            }
//            override fun onStartTrackingTouch(p0: SeekBar?) {}
//            override fun onStopTrackingTouch(p0: SeekBar?) {}
//        })
////
////        val handler = android.os.Handler()
////        handler.postDelayed(object: Runnable {
////            override fun run() {
////                holder.seekBar.progress = mediaPlayer.currentPosition
////                handler.postDelayed(this, 1000)
////            }
////        }, 0)
////
////        mediaPlayer.setOnCompletionListener {
////            holder.seekBar.progress = 0
////            holder.pause.visibility = View.INVISIBLE
////            holder.play.visibility = View.VISIBLE
////            mediaPlayer.seekTo(0)
////        }
//    }
//
//    override fun getItemCount(): Int {
//        return dataList.size
//    }
//
//    class MyViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
//        val image = itemView.findViewById<ImageView>(R.id.image)
//        val name = itemView.findViewById<TextView>(R.id.name)
//        val seekBar = itemView.findViewById<SeekBar>(R.id.seekbar)
//        val play = itemView.findViewById<ImageView>(R.id.play)
//        val pause = itemView.findViewById<ImageView>(R.id.pause)
//        val stop = itemView.findViewById<ImageView>(R.id.stop)
//
////        init {
////            listener.onClicking(adapterPosition)
////            controller.onPlay(adapterPosition)
////            controller.onPause(adapterPosition)
////            controller.onStop(adapterPosition)
////        }
//    }
//}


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

    interface onMusicClickListener {
        fun onPlay(position: Int)
        fun onPause(position: Int)
        fun onStop(position: Int)
        fun onSeek(position: Int, progress: Int)
    }

    private lateinit var controller: onMusicClickListener

    fun setOnMusicClickListener(listener: onMusicClickListener) {
        controller = listener
    }

    private val progressMap = mutableMapOf<Int, Int>()

    fun updateProgress(position: Int, progress: Int) {
        progressMap[position] = progress
        notifyItemChanged(position)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.each_item, parent, false)

        return MyViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {

        val currData = dataList[position]

        Picasso.get().load(currData.album.cover)
            .into(holder.image)

        holder.name.text = currData.title

        holder.seekBar.max = currData.duration
        holder.seekBar.progress = progressMap[position] ?: 0

        holder.play.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                controller.onPlay(pos)
                holder.play.visibility = View.INVISIBLE
                holder.pause.visibility = View.VISIBLE
            }
        }

        holder.pause.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                controller.onPause(pos)
                holder.pause.visibility = View.INVISIBLE
                holder.play.visibility = View.VISIBLE
            }
        }

        holder.stop.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                controller.onStop(pos)
                holder.pause.visibility = View.INVISIBLE
                holder.play.visibility = View.VISIBLE
            }
        }

        holder.seekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    val pos = holder.adapterPosition
                    if (pos != RecyclerView.NO_POSITION && fromUser) {
                        controller.onSeek(pos, progress)
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            }
        )
    }

    override fun getItemCount(): Int = dataList.size

    class MyViewHolder(itemView: View)
        : RecyclerView.ViewHolder(itemView) {

        val image: ImageView = itemView.findViewById(R.id.image)
        val name: TextView = itemView.findViewById(R.id.name)
        val seekBar: SeekBar = itemView.findViewById(R.id.seekbar)
        val play: ImageView = itemView.findViewById(R.id.play)
        val pause: ImageView = itemView.findViewById(R.id.pause)
        val stop: ImageView = itemView.findViewById(R.id.stop)
    }
}