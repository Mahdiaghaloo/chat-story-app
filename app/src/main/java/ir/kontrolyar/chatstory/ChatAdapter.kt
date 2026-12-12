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
        // پیدا کردن تمام TextViewهای داخل حباب
        private val textViews: List<TextView> = findTextViews(itemView)

        fun bind(message: ChatMessage) {
            // در حباب ارسالی، آخرین TextView دقیقاً همان متن پیام است
            textViews.lastOrNull()?.text = message.messageText
        }
    }

    inner class IncomingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViews: List<TextView> = findTextViews(itemView)

        fun bind(message: ChatMessage) {
            if (textViews.size >= 2) {
                // اگر دو تا تیتر بود: اولی نام فرستنده، دومی متن پیام
                textViews[0].text = message.senderName
                textViews[1].text = message.messageText
            } else {
                // اگر فقط یکی بود، متن پیام را ست کن
                textViews.lastOrNull()?.text = message.messageText
            }
        }
    }

    private fun findTextViews(root: View): List<TextView> {
        val list = mutableListOf<TextView>()
        if (root is TextView) {
            list.add(root)
        } else if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                list.addAll(findTextViews(root.getChildAt(i)))
            }
        }
        return list
    }
}
