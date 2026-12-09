package ir.kontrolyar.chatstory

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

    private lateinit var rvChat: RecyclerView
    private lateinit var layoutChoices: LinearLayout
    private lateinit var btnChoice1: Button
    private lateinit var btnChoice2: Button
    private lateinit var tvTyping: TextView

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private var storyJson: JSONObject? = null
    private var currentNodeId: String = "start"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvChat = findViewById(R.id.rvChat)
        layoutChoices = findViewById(R.id.layoutChoices)
        btnChoice1 = findViewById(R.id.btnChoice1)
        btnChoice2 = findViewById(R.id.btnChoice2)
        tvTyping = findViewById(R.id.tvTyping)

        adapter = ChatAdapter(messages)
        rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvChat.adapter = adapter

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

        layoutChoices.visibility = View.GONE
        tvTyping.visibility = View.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            tvTyping.visibility = View.GONE

            val sender = node.optString("sender", "ناشناس")
            val text = node.optString("text", "")
            messages.add(ChatMessage(senderName = sender, text = text, isUser = false))
            adapter.notifyItemInserted(messages.size - 1)
            rvChat.scrollToPosition(messages.size - 1)

            val choices = node.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
                layoutChoices.visibility = View.VISIBLE

                val c1 = choices.getJSONObject(0)
                btnChoice1.text = c1.optString("text")
                btnChoice1.setOnClickListener {
                    onUserChoice(c1.optString("text"), c1.optString("target"))
                }

                if (choices.length() > 1) {
                    val c2 = choices.getJSONObject(1)
                    btnChoice2.text = c2.optString("text")
                    btnChoice2.visibility = View.VISIBLE
                    btnChoice2.setOnClickListener {
                        onUserChoice(c2.optString("text"), c2.optString("target"))
                    }
                } else {
                    btnChoice2.visibility = View.GONE
                }
            }
        }, 1200)
    }

    private fun onUserChoice(choiceText: String, targetNodeId: String) {
        messages.add(ChatMessage(senderName = "شما", text = choiceText, isUser = true))
        adapter.notifyItemInserted(messages.size - 1)
        rvChat.scrollToPosition(messages.size - 1)
        layoutChoices.visibility = View.GONE

        currentNodeId = targetNodeId
        playNode(targetNodeId)
    }
}
