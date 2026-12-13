package com.example.tunertravellers.recycler

import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tunertravellers.R
import com.example.tunertravellers.databinding.ItemCocheBinding

class CocheAdapter(
    var items: List<Coche>,
    private val onFavClick: (Coche) -> Unit
) : RecyclerView.Adapter<CocheAdapter.CocheViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CocheViewHolder {

        val binding = ItemCocheBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return CocheViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CocheViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class CocheViewHolder(
        private val binding: ItemCocheBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        //Audios
        private var a1: MediaPlayer? = null
        private var a2: MediaPlayer? = null

        fun bind(coche: Coche) {

            binding.itemNombre.text = coche.nombre
            binding.itemDescripcion.text = coche.descripcion

            //Imagen
            Glide
                .with(binding.root.context)
                .load(R.drawable.veilside_celica)
                .into(binding.ImageViewItem)

            if (coche.fav)
                binding.fav.setImageResource(R.drawable.ic_fav_true)
            else
                binding.fav.setImageResource(R.drawable.ic_fav_false)

            // onClick de favoritos: el adapter avisa al ViewModel, que es quien guarda el estado
            binding.fav.setOnClickListener {

                if (coche.fav)
                    onPlayAudioClick(1)
                else
                    onPlayAudioClick(0)

                onFavClick(coche)
            }
        }

        fun onPlayAudioClick(audio: Int) {
            // Si ya estaba sonando, lo reinicia desde el principio
            a1?.release()
            a2?.release()

            if (audio == 0)
            {
                a1 = MediaPlayer.create(binding.root.context, R.raw.gyaru).apply {
                    setOnCompletionListener(object : MediaPlayer.OnCompletionListener {
                        override fun onCompletion(mp: MediaPlayer?) {
                            mp?.release()
                            a1 = null
                        }
                    })
                    start()
                }
            }
            else
            {
                a2 = MediaPlayer.create(binding.root.context, R.raw.awawawa).apply {
                    setOnCompletionListener(object : MediaPlayer.OnCompletionListener {
                        override fun onCompletion(mp: MediaPlayer?) {
                            mp?.release()
                            a2 = null
                        }
                    })
                    start()
                }
            }
        }
    }
}
