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

    private val messagesList = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private var storyJson: JSONObject? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvMessages = findViewById(R.id.rvMessages)
        choicesContainer = findViewById(R.id.choicesContainer)
        typingIndicator = findViewById(R.id.typingIndicator)

        adapter = ChatAdapter(messagesList)
        rvMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvMessages.adapter = adapter

        loadStoryAndStart()
    }

    private fun loadStoryAndStart() {
        try {
            val jsonString = assets.open("story.json").bufferedReader().use { it.readText() }
            storyJson = JSONObject(jsonString)
            
            // دریافت آیدی اولین گره از فایل (مثلاً node_1 یا start)
            val startId = storyJson?.optString("startNodeId", "node_1") ?: "node_1"
            playNode(startId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playNode(nodeId: String) {
        val nodes = storyJson?.optJSONObject("nodes") ?: return
        val node = nodes.optJSONObject(nodeId) ?: return

        choicesContainer.removeAllViews()
        choicesContainer.visibility = View.GONE

        val msgsArray = node.optJSONArray("messages")
        if (msgsArray != null && msgsArray.length() > 0) {
            displayNodeMessages(msgsArray, 0) {
                showChoices(node)
            }
        } else {
            // حالت سازگاری اگر تک پیامی ذخیره شده باشد
            val sender = node.optString("sender", "ناشناس")
            val text = node.optString("text", "")
            if (text.isNotEmpty()) {
                typingIndicator.visibility = View.VISIBLE
                handler.postDelayed({
                    typingIndicator.visibility = View.GONE
                    addMessage(sender, text, false)
                    showChoices(node)
                }, 1000)
            } else {
                showChoices(node)
            }
        }
    }

    private fun displayNodeMessages(msgsArray: org.json.JSONArray, index: Int, onComplete: () -> Unit) {
        if (index >= msgsArray.length()) {
            typingIndicator.visibility = View.GONE
            onComplete()
            return
        }

        val msgObj = msgsArray.getJSONObject(index)
        val sender = msgObj.optString("sender", "ناشناس")
        val text = msgObj.optString("text", "")
        val delay = msgObj.optLong("delayMillis", 1200L)

        typingIndicator.visibility = View.VISIBLE

        handler.postDelayed({
            typingIndicator.visibility = View.GONE
            addMessage(sender, text, false)
            displayNodeMessages(msgsArray, index + 1, onComplete)
        }, delay)
    }

    private fun showChoices(node: JSONObject) {
        val choices = node.optJSONArray("choices")
        if (choices == null || choices.length() == 0) return

        choicesContainer.removeAllViews()
        for (i in 0 until choices.length()) {
            val choiceObj = choices.getJSONObject(i)
            val choiceText = choiceObj.optString("text")
            val targetNode = choiceObj.optString("nextNodeId", choiceObj.optString("target", ""))

            val btn = Button(this)
            btn.text = choiceText
            btn.setTextColor(ContextCompat.getColor(this, R.color.text_choice))
            btn.setBackgroundResource(R.drawable.bg_choice_button)
            btn.setOnClickListener {
                onUserChoice(choiceText, targetNode)
            }

            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 10, 0, 10)
            choicesContainer.addView(btn, lp)
        }
        choicesContainer.visibility = View.VISIBLE
    }

    private fun onUserChoice(choiceText: String, targetNodeId: String) {
        addMessage("شما", choiceText, true)
        choicesContainer.visibility = View.GONE

        if (targetNodeId.isNotEmpty()) {
            playNode(targetNodeId)
        }
    }

    private fun addMessage(sender: String, text: String, isUser: Boolean) {
        messagesList.add(ChatMessage(senderName = sender, messageText = text, isUser = isUser))
        adapter.notifyItemInserted(messagesList.size - 1)
        rvMessages.scrollToPosition(messagesList.size - 1)
    }
}
