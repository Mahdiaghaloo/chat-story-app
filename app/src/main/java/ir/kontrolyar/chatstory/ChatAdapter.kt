package ir.kontrolyar.chatstory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_OTHER = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) VIEW_TYPE_USER else VIEW_TYPE_OTHER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val context = parent.context
        val inflater = LayoutInflater.from(context)

        return if (viewType == VIEW_TYPE_USER) {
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
            holder.tvMessageText?.text = message.messageText
        } else if (holder is IncomingViewHolder) {
            holder.tvMessageText?.text = message.messageText
            holder.tvSenderName?.text = message.senderName
        }
    }

    override fun getItemCount(): Int = messages.size

    class OutgoingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val context = itemView.context
        private val res = context.resources
        private val pkg = context.packageName

        private val msgId = res.getIdentifier("tvMessageText", "id", pkg)
        val tvMessageText: TextView? = if (msgId != 0) itemView.findViewById(msgId) else null
    }

    class IncomingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val context = itemView.context
        private val res = context.resources
        private val pkg = context.packageName

        private val msgId = res.getIdentifier("tvMessageText", "id", pkg)
        private val senderId = res.getIdentifier("tvSenderName", "id", pkg)

        val tvMessageText: TextView? = if (msgId != 0) itemView.findViewById(msgId) else null
        val tvSenderName: TextView? = if (senderId != 0) itemView.findViewById(senderId) else null
    }
}
