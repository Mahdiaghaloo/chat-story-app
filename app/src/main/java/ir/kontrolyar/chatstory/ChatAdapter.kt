package ir.kontrolyar.chatstory

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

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
        val layoutRes = if (viewType == TYPE_OUTGOING) {
            parent.context.resources.getIdentifier("item_message_outgoing", "layout", parent.context.packageName)
        } else {
            parent.context.resources.getIdentifier("item_message_incoming", "layout", parent.context.packageName)
        }

        val effectiveLayout = if (layoutRes != 0) layoutRes else android.R.layout.simple_list_item_1
        val view = inflater.inflate(effectiveLayout, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MessageViewHolder) {
            holder.bind(messages[position])
        }
    }

    override fun getItemCount(): Int = messages.size

    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(message: ChatMessage) {
            val textViews = mutableListOf<TextView>()
            findTextViews(itemView, textViews)

            if (textViews.size >= 2) {
                textViews[0].text = message.sender
                textViews[1].text = message.text
            } else if (textViews.size == 1) {
                textViews[0].text = message.text
            }
        }

        private fun findTextViews(view: View, result: MutableList<TextView>) {
            if (view is TextView) {
                result.add(view)
            } else if (view is ViewGroup) {
                for (i in 0 until view.childCount) {
                    findTextViews(view.getChildAt(i), result)
                }
            }
        }
    }
}
