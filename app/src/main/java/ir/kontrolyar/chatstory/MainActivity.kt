package ir.kontrolyar.chatstory

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var rvMessages: RecyclerView
    private lateinit var choicesContainer: LinearLayout
    private lateinit var typingIndicator: TextView

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private var storyJson: JSONObject? = null
    private var currentNodeId: String = "start"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvMessages = findViewById(R.id.rvMessages)
        choicesContainer = findViewById(R.id.choicesContainer)
        typingIndicator = findViewById(R.id.typingIndicator)

        adapter = ChatAdapter(messages)
        rvMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvMessages.adapter = adapter

        loadStory()
        playNode(currentNodeId)
    }

    private fun loadStory() {
        try {
            val jsonString = assets.open("story.json").bufferedReader().use { it.readText() }
            storyJson = JSONObject(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playNode(nodeId: String) {
        val nodes = storyJson?.optJSONObject("nodes") ?: return
        val node = nodes.optJSONObject(nodeId) ?: return

        choicesContainer.removeAllViews()
        choicesContainer.visibility = View.GONE
        typingIndicator.visibility = View.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            typingIndicator.visibility = View.GONE

            val sender = node.optString("sender", "ناشناس")
            val text = node.optString("text", "")
            messages.add(
                ChatMessage(
                    senderName = sender,
                    messageText = text,
                    isUser = false
                )
            )
            adapter.notifyItemInserted(messages.size - 1)
            rvMessages.scrollToPosition(messages.size - 1)

            val choices = node.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
                choicesContainer.removeAllViews()
                for (i in 0 until choices.length()) {
                    val choiceObj = choices.getJSONObject(i)
                    val choiceText = choiceObj.optString("text")
                    val targetNode = choiceObj.optString("target")

                    val btn = Button(this).apply {
                        text = choiceText
                        setTextColor(ContextCompat.getColor(this@MainActivity, R.color.choice_text))
                        setBackgroundResource(R.drawable.bg_choice_button)
                        val params = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            setMargins(0, 8, 0, 8)
                        }
                        layoutParams = params
                        setOnClickListener {
                            onUserChoice(choiceText, targetNode)
                        }
                    }
                    choicesContainer.addView(btn)
                }
                choicesContainer.visibility = View.VISIBLE
            }
        }, 1200)
    }

    private fun onUserChoice(choiceText: String, targetNodeId: String) {
        messages.add(
            ChatMessage(
                senderName = "شما",
                messageText = choiceText,
                isUser = true
            )
        )
        adapter.notifyItemInserted(messages.size - 1)
        rvMessages.scrollToPosition(messages.size - 1)
        choicesContainer.visibility = View.GONE

        currentNodeId = targetNodeId
        playNode(targetNodeId)
    }
}
