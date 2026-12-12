package ir.kontrolyar.chatstory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messages: List<MessageItem>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_INCOMING = 1
        private const val VIEW_TYPE_OUTGOING = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isIncoming) VIEW_TYPE_INCOMING else VIEW_TYPE_OUTGOING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_INCOMING) {
            val view = inflater.inflate(R.layout.item_message_incoming, parent, false)
            IncomingViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_message_outgoing, parent, false)
            OutgoingViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        if (holder is IncomingViewHolder) {
            holder.bind(message)
        } else if (holder is OutgoingViewHolder) {
            holder.bind(message)
        }
    }

    override fun getItemCount(): Int = messages.size

    class IncomingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // جستجوی ایمن تکست‌ویو پیام: هم آیدی tvMessage و هم آیدی‌های احتمالی دیگر را پیدا می‌کند
        private val tvMessage: TextView? = itemView.findViewById(R.id.tvMessageIncoming) 
            ?: itemView.findViewById(R.id.tvMessage)
            ?: (itemView as? TextView)

        fun bind(message: MessageItem) {
            tvMessage?.text = message.text
        }
    }

    class OutgoingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMessage: TextView? = itemView.findViewById(R.id.tvMessageOutgoing)
            ?: itemView.findViewById(R.id.tvMessage)
            ?: (itemView as? TextView)

        fun bind(message: MessageItem) {
            tvMessage?.text = message.text
        }
    }
}
