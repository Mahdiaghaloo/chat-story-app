package ir.kontrolyar.chatstory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(
    private val messages: List<ChatMessage>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_OUTGOING = 1
        private const val TYPE_INCOMING = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) TYPE_OUTGOING else TYPE_INCOMING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val context = parent.context
        val inflater = LayoutInflater.from(context)

        return if (viewType == TYPE_OUTGOING) {
            val layoutId = context.resources.getIdentifier("item_message_outgoing", "layout", context.packageName)
            val view = inflater.inflate(layoutId, parent, false)
            OutgoingViewHolder(view)
        } else {
            val layoutId = context.resources.getIdentifier("item_message_incoming", "layout", context.packageName)
            val view = inflater.inflate(layoutId, parent, false)
            IncomingViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is OutgoingViewHolder) {
            holder.bind(message)
        } else if (holder is IncomingViewHolder) {
            holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    inner class OutgoingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessage: TextView? by lazy {
            val resId = itemView.context.resources.getIdentifier("tvMessageText", "id", itemView.context.packageName)
            if (resId != 0) itemView.findViewById(resId) else null
        }

        fun bind(message: ChatMessage) {
            tvMessage?.text = message.messageText
        }
    }

    inner class IncomingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvSender: TextView? by lazy {
            val resId = itemView.context.resources.getIdentifier("tvSenderName", "id", itemView.context.packageName)
            if (resId != 0) itemView.findViewById(resId) else null
        }

        private val tvMessage: TextView? by lazy {
            val resId = itemView.context.resources.getIdentifier("tvMessageText", "id", itemView.context.packageName)
            if (resId != 0) itemView.findViewById(resId) else null
        }

        fun bind(message: ChatMessage) {
            tvSender?.text = message.senderName
            tvMessage?.text = message.messageText
        }
    }
}
