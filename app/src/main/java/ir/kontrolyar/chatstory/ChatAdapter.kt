package ir.kontrolyar.chatstory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ir.kontrolyar.chatstory.databinding.ItemMessageIncomingBinding
import ir.kontrolyar.chatstory.databinding.ItemMessageOutgoingBinding

class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_OUTGOING = 1
        private const val TYPE_INCOMING = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isOutgoing) TYPE_OUTGOING else TYPE_INCOMING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_OUTGOING) {
            val binding = ItemMessageOutgoingBinding.inflate(inflater, parent, false)
            OutgoingViewHolder(binding)
        } else {
            val binding = ItemMessageIncomingBinding.inflate(inflater, parent, false)
            IncomingViewHolder(binding)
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

    class OutgoingViewHolder(binding: ItemMessageOutgoingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val messageText: TextView? =
            itemView.findViewById(R.id.tvMessageText)
                ?: itemView.findViewById(R.id.textMessageUser)
                ?: itemView.findViewById(android.R.id.text1)

        fun bind(message: ChatMessage) {
            messageText?.text = message.text
        }
    }

    class IncomingViewHolder(binding: ItemMessageIncomingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val senderText: TextView? =
            itemView.findViewById(R.id.tvSenderName)
                ?: itemView.findViewById(R.id.textSenderName)
        private val messageText: TextView? =
            itemView.findViewById(R.id.tvMessageText)
                ?: itemView.findViewById(R.id.textMessageOther)
                ?: itemView.findViewById(android.R.id.text1)

        fun bind(message: ChatMessage) {
            senderText?.text = message.sender
            messageText?.text = message.text
        }
    }
}
