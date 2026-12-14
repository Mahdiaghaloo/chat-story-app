package ir.kontrolyar.chatstory

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ir.kontrolyar.chatstory.databinding.ActivityMainBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<ChatMessage>()
    private val handler = Handler(Looper.getMainLooper())

    private var storyNodes = mapOf<String, StoryNode>()
    private var currentAvatarRes = R.mipmap.ic_launcher

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        chatAdapter = ChatAdapter(messageList)
        binding.rvMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvMessages.adapter = chatAdapter

        // بستن ورودی تایپ دستی چون بازی انتخابی است
        binding.inputContainer.visibility = android.view.View.GONE

        loadStoryFromJson()
    }

    private fun loadStoryFromJson() {
        try {
            val jsonString = assets.open("story.json").bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            
            val nodesArray = jsonObject.getJSONArray("nodes")
            val mutableMap = mutableMapOf<String, StoryNode>()

            for (i in 0 until nodesArray.length()) {
                val nodeObj = nodesArray.getJSONObject(i)
                val id = nodeObj.getString("id")

                val msgsArray = nodeObj.getJSONArray("messages")
                val messages = mutableListOf<StoryMessage>()
                for (j in 0 until msgsArray.length()) {
                    val mObj = msgsArray.getJSONObject(j)
                    messages.add(
                        StoryMessage(
                            sender = mObj.getString("sender"),
                            senderName = mObj.optString("senderName", "ناشناس"),
                            text = mObj.getString("text"),
                            delayMillis = mObj.optLong("delayMillis", 500)
                        )
                    )
                }

                val choices = mutableListOf<StoryChoice>()
                if (nodeObj.has("choices")) {
                    val choicesArray = nodeObj.getJSONArray("choices")
                    for (k in 0 until choicesArray.length()) {
                        val cObj = choicesArray.getJSONObject(k)
                        choices.add(
                            StoryChoice(
                                text = cObj.getString("text"),
                                nextNodeId = cObj.getString("nextNodeId")
                            )
                        )
                    }
                }

                mutableMap[id] = StoryNode(id, messages, if (choices.isNotEmpty()) choices else emptyList())
            }

            storyNodes = mutableMap
            val startId = jsonObject.optString("startNodeId", "node_1")
            navigateToNode(startId)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun navigateToNode(nodeId: String) {
        val node = storyNodes[nodeId] ?: return
        binding.choicesContainer.removeAllViews()

        playMessages(node.messages, 0) {
            showChoices(node.choices)
        }
    }

    private fun playMessages(messages: List<StoryMessage>, index: Int, onComplete: () -> Unit) {
        if (index >= messages.size) {
            onComplete()
            invokeTyping(false)
            return
        }

        val msg = messages[index]
        invokeTyping(true, msg.senderName)

        val delay = if (index == 0) 500L else msg.delayMillis

        handler.postDelayed({
            invokeTyping(false)
            val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val isUserMsg = (msg.sender == "me")

            messageList.add(
                ChatMessage(
                    id = System.currentTimeMillis().toString(),
                    senderName = msg.senderName,
                    messageText = msg.text,
                    timestamp = currentTime,
                    isUser = isUserMsg,
                    avatarResId = if (!isUserMsg) currentAvatarRes else 0
                )
            )
            chatAdapter.notifyItemInserted(messageList.lastIndex)
            binding.rvMessages.smoothScrollToPosition(messageList.lastIndex)

            playMessages(messages, index + 1, onComplete)
        }, delay)
    }

    private fun showChoices(choices: List<StoryChoice>?) {
        binding.choicesContainer.removeAllViews()
        if (choices.isNullOrEmpty()) return

        for (choice in choices) {
            val button = Button(this).apply {
                text = choice.text
                setBackgroundResource(R.drawable.bg_choice_button)
                setTextColor(resources.getColor(android.R.color.white, theme))
                setPadding(16, 12, 16, 12)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
                setOnClickListener {
                    binding.choicesContainer.removeAllViews()
                    navigateToNode(choice.nextNodeId)
                }
            }
            binding.choicesContainer.addView(button)
        }
    }

    private fun invokeTyping(isTyping: Boolean, senderName: String = "") {
        if (isTyping) {
            binding.typingIndicator.text = "$senderName در حال نوشتن..."
            binding.typingIndicator.visibility = android.view.View.VISIBLE
        } else {
            binding.typingIndicator.visibility = android.view.View.GONE
        }
    }
}
