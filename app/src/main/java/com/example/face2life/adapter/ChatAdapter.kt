package com.example.face2life.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.face2life.R
import com.example.face2life.model.ChatMessage

class ChatAdapter(
    private val messages: List<ChatMessage>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_BOT = 0
        private const val TYPE_USER = 1
        private const val TYPE_TYPING = 2
    }

    override fun getItemViewType(position: Int): Int {
        val msg = messages[position]
        return when {
            msg.isTyping -> TYPE_TYPING
            msg.isBot -> TYPE_BOT
            else -> TYPE_USER
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            TYPE_TYPING -> {
                val view = inflater.inflate(R.layout.item_typing, parent, false)
                TypingViewHolder(view)
            }

            TYPE_BOT -> {
                val view = inflater.inflate(R.layout.item_box_message, parent, false)
                BotViewHolder(view)
            }

            else -> {
                val view = inflater.inflate(R.layout.item_user_message, parent, false)
                UserViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]

        when (holder) {
            is BotViewHolder -> holder.tvMessage.text = msg.message
            is UserViewHolder -> holder.tvMessage.text = msg.message
            is TypingViewHolder -> {
                // no binding needed for typing dots
            }
        }
    }

    override fun getItemCount(): Int = messages.size

    // -------- VIEW HOLDERS --------

    class BotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
    }

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
    }

    class TypingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}
