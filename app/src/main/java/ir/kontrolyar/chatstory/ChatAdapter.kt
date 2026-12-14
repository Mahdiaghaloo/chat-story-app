package ir.kontrolyar.chatstory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_INCOMING = 1
        private const val VIEW_TYPE_OUTGOING = 2
    }

    override fun getItemViewType(position: Int): Int {
        val msg = messages[position]
        // پشتیبانی همزمان از هر اسمی که در مدل‌ها باشد
        return if (msg.isOutgoing) VIEW_TYPE_OUTGOING else VIEW_TYPE_INCOMING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_OUTGOING) {
            val view = inflater.inflate(R.layout.item_message_outgoing, parent, false)
            OutgoingViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_message_incoming, parent, false)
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
        private val textViews = findTextViews(itemView)

        fun bind(message: ChatMessage) {
            if (textViews.isNotEmpty()) {
                // متن اصلی پیام
                textViews.last().text = message.messageText
            }
        }
    }

    inner class IncomingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViews = findTextViews(itemView)

        fun bind(message: ChatMessage) {
            if (textViews.size >= 2) {
                textViews[0].text = message.senderName
                textViews[1].text = message.messageText
            } else if (textViews.isNotEmpty()) {
                textViews[0].text = message.messageText
            }
        }
    }

    private fun findTextViews(view: View): List<TextView> {
        val result = mutableListOf<TextView>()
        if (view is TextView) {
            result.add(view)
        } else if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                result.addAll(findTextViews(view.getChildAt(i)))
            }
        }
        return result
    }
}
