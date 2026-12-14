package ir.kontrolyar.chatstory

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var rvMessages: RecyclerView
    private lateinit var tvTyping: TextView
    private lateinit var choicesContainer: LinearLayout
    private lateinit var adapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var storyNodes = mutableMapOf<String, StoryNode>()
    private var currentNodeId = "start"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvMessages = findViewById(R.id.rvMessages)
        tvTyping = findViewById(R.id.tvTyping)
        choicesContainer = findViewById(R.id.choicesContainer)

        adapter = ChatAdapter(messages)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvMessages.layoutManager = layoutManager
        rvMessages.adapter = adapter

        loadStory()
        playNode(currentNodeId)
    }

    private fun loadStory() {
        try {
            val jsonString = assets.open("story.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonString)
            val nodesArray = root.getJSONArray("nodes")

            for (i in 0 until nodesArray.length()) {
                val nodeObj = nodesArray.getJSONObject(i)
                val id = nodeObj.getString("id")

                val msgsList = mutableListOf<StoryMessage>()
                val msgsArray = nodeObj.getJSONArray("messages")
                for (j in 0 until msgsArray.length()) {
                    val m = msgsArray.getJSONObject(j)
                    val sender = m.optString("sender", "incoming")
                    val isOutgoing = sender == "outgoing" || sender == "user"
                    val senderName = if (isOutgoing) "شما" else "ناشناس"
                    val text = if (m.has("text")) m.getString("text") else m.optString("messageText", "")
                    val delay = if (m.has("delay")) m.getLong("delay") else m.optLong("delayMillis", 1500L)

                    msgsList.add(
                        StoryMessage(
                            senderName = senderName,
                            messageText = text,
                            isOutgoing = isOutgoing,
                            delayMillis = delay
                        )
                    )
                }

                val choicesList = mutableListOf<StoryChoice>()
                if (nodeObj.has("choices")) {
                    val chArray = nodeObj.getJSONArray("choices")
                    for (k in 0 until chArray.length()) {
                        val c = chArray.getJSONObject(k)
                        choicesList.add(
                            StoryChoice(
                                text = c.getString("text"),
                                nextNodeId = c.getString("nextNodeId")
                            )
                        )
                    }
                }

                storyNodes[id] = StoryNode(id, msgsList, choicesList)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playNode(nodeId: String) {
        val node = storyNodes[nodeId] ?: return
        currentNodeId = nodeId
        choicesContainer.visibility = View.GONE
        choicesContainer.removeAllViews()

        playMessagesSequentially(node.messages, 0) {
            showChoices(node.choices)
        }
    }

    private fun playMessagesSequentially(
        msgs: List<StoryMessage>,
        index: Int,
        onFinished: () -> Unit
    ) {
        if (index >= msgs.size) {
            tvTyping.visibility = View.GONE
            onFinished()
            return
        }

        val msg = msgs[index]
        if (!msg.isOutgoing) {
            tvTyping.visibility = View.VISIBLE
            rvMessages.smoothScrollToPosition(adapter.itemCount)
        }

        mainHandler.postDelayed({
            tvTyping.visibility = View.GONE
            messages.add(
                ChatMessage(
                    senderName = msg.senderName,
                    messageText = msg.messageText,
                    isOutgoing = msg.isOutgoing
                )
            )
            adapter.notifyItemInserted(messages.size - 1)
            rvMessages.smoothScrollToPosition(messages.size - 1)

            playMessagesSequentially(msgs, index + 1, onFinished)
        }, msg.delayMillis)
    }

    private fun showChoices(choices: List<StoryChoice>) {
        if (choices.isEmpty()) {
            choicesContainer.visibility = View.GONE
            return
        }

        choicesContainer.removeAllViews()
        choicesContainer.visibility = View.VISIBLE

        for (choice in choices) {
            val btn = Button(this).apply {
                text = choice.text
                setTextColor(Color.WHITE)
                setBackgroundResource(R.drawable.bg_choice_button)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, 10, 0, 10)
                layoutParams = params
                isAllCaps = false
                textSize = 15f

                setOnClickListener {
                    choicesContainer.visibility = View.GONE
                    
                    // ارسال گزینه انتخابی به عنوان پیام کاربر در صفحه
                    messages.add(
                        ChatMessage(
                            senderName = "شما",
                            messageText = choice.text,
                            isOutgoing = true
                        )
                    )
                    adapter.notifyItemInserted(messages.size - 1)
                    rvMessages.smoothScrollToPosition(messages.size - 1)

                    // اجرای ادامه سناریو
                    mainHandler.postDelayed({
                        playNode(choice.nextNodeId)
                    }, 800)
                }
            }
            choicesContainer.addView(btn)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacksAndMessages(null)
    }
}
