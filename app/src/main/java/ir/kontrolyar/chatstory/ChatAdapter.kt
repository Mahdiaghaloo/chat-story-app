package ir.kontrolyar.chatstory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(
    private val messages: MutableList<ChatMessage> = mutableListOf()
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_OTHER = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) VIEW_TYPE_USER else VIEW_TYPE_OTHER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val layoutRes = if (viewType == VIEW_TYPE_USER) {
            parent.context.resources.getIdentifier("item_message_outgoing", "layout", parent.context.packageName)
        } else {
            parent.context.resources.getIdentifier("item_message_incoming", "layout", parent.context.packageName)
        }
        val view = inflater.inflate(layoutRes, parent, false)
        return if (viewType == VIEW_TYPE_USER) {
            UserMessageViewHolder(view)
        } else {
            OtherMessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is UserMessageViewHolder) {
            holder.bind(message)
        } else if (holder is OtherMessageViewHolder) {
            holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    class UserMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessageText: TextView? = run {
            val id = itemView.context.resources.getIdentifier("tvMessageText", "id", itemView.context.packageName)
            itemView.findViewById(id)
        }

        fun bind(message: ChatMessage) {
            tvMessageText?.text = message.messageText
        }
    }

    class OtherMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSenderName: TextView? = run {
            val id = itemView.context.resources.getIdentifier("tvSenderName", "id", itemView.context.packageName)
            itemView.findViewById(id)
        }
        private val tvMessageText: TextView? = run {
            val id = itemView.context.resources.getIdentifier("tvMessageText", "id", itemView.context.packageName)
            itemView.findViewById(id)
        }

        fun bind(message: ChatMessage) {
            tvSenderName?.text = message.senderName
            tvMessageText?.text = message.messageText
        }
    }
}
