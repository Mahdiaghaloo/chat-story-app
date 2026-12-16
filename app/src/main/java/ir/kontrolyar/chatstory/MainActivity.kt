package ir.kontrolyar.chatstory

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import java.io.InputStreamReader

// مدل‌های داده داخلی جهت جلوگیری از هرگونه خطای Unresolved reference
data class StoryResponse(
    val story: List<StoryNode> = emptyList()
)

data class StoryNode(
    val id: String = "",
    val sender: String = "",
    val text: String = "",
    val action: String? = null,
    val choices: List<Choice>? = null,
    val targetNodeId: String? = null
)

data class Choice(
    val text: String = "",
    val targetNodeId: String = ""
)

class MainActivity : AppCompatActivity() {

    private lateinit var rvMessages: RecyclerView
    private lateinit var btnChoice1: Button
    private lateinit var btnChoice2: Button
    private lateinit var choicesContainer: LinearLayout
    private lateinit var tvHeaderStatus: TextView

    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<ChatMessage>()
    private var storyMap = mapOf<String, StoryNode>()

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: SharedPreferences

    private var isStoryUnlocked = false
    private var pendingNodeIdAfterPayment: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("ChatStoryPrefs", Context.MODE_PRIVATE)
        isStoryUnlocked = prefs.getBoolean("is_story_unlocked", false)

        initViews()
        loadStoryJson()
        startStory()
    }

    private fun initViews() {
        rvMessages = findViewById(R.id.rvMessages)
        btnChoice1 = findViewById(R.id.btnChoice1)
        btnChoice2 = findViewById(R.id.btnChoice2)
        choicesContainer = findViewById(R.id.choicesContainer)
        tvHeaderStatus = findViewById(R.id.tvHeaderStatus)

        chatAdapter = ChatAdapter(messageList)
        rvMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvMessages.adapter = chatAdapter
    }

    private fun loadStoryJson() {
        try {
            val inputStream = assets.open("story.json")
            val reader = InputStreamReader(inputStream)
            val storyResponse = Gson().fromJson(reader, StoryResponse::class.java)
            storyMap = storyResponse.story.associateBy { it.id }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "خطا در بارگذاری داستان!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startStory() {
        messageList.clear()
        chatAdapter.notifyDataSetChanged()
        processNode("start")
    }

    private fun processNode(nodeId: String) {
        val node = storyMap[nodeId] ?: return

        // بررسی شرط پرداخت و قفل بودن مرحله
        if (node.action == "PAYMENT" && !isStoryUnlocked) {
            val targetAfterPay = node.choices?.firstOrNull()?.targetNodeId 
                ?: node.targetNodeId 
                ?: "chapter2_start"
            showPaymentDialog(targetAfterPay)
            return
        }

        choicesContainer.visibility = View.GONE
        tvHeaderStatus.text = "در حال نوشتن..."

        val typingDelay = 1500L
        handler.postDelayed({
            tvHeaderStatus.text = "آنلاین"
            addIncomingMessage(node.text, node.sender)

            if (!node.choices.isNullOrEmpty()) {
                showChoices(node.choices)
            } else if (!node.targetNodeId.isNullOrEmpty()) {
                handler.postDelayed({
                    processNode(node.targetNodeId)
                }, 1000L)
            }
        }, typingDelay)
    }

    private fun showPaymentDialog(continueNodeId: String) {
        pendingNodeIdAfterPayment = continueNodeId

        AlertDialog.Builder(this)
            .setTitle("🔒 ادامه داستان قفل است!")
            .setMessage("نسخه آزمایشی به پایان رسید. برای فاش شدن هویت واقعی ناشناس، ادامه داستان را فعال کنید.")
            .setCancelable(false)
            .setPositiveButton("🧪 تست شبیه‌سازی پرداخت (رایگان)") { _, _ ->
                unlockAndContinue(continueNodeId)
            }
            .setNegativeButton("انصراف") { dialog, _ ->
                dialog.dismiss()
                tvHeaderStatus.text = "آفلاین"
            }
            .show()
    }

    private fun unlockAndContinue(continueNodeId: String) {
        isStoryUnlocked = true
        prefs.edit().putBoolean("is_story_unlocked", true).apply()
        Toast.makeText(this, "✅ پرداخت شبیه‌سازی شد! ادامه داستان باز شد.", Toast.LENGTH_SHORT).show()

        // بلافاصله اجرای مرحله بعدی
        processNode(continueNodeId)
    }

    private fun showChoices(choices: List<Choice>) {
        choicesContainer.visibility = View.VISIBLE

        if (choices.isNotEmpty()) {
            btnChoice1.visibility = View.VISIBLE
            btnChoice1.text = choices[0].text
            btnChoice1.setOnClickListener {
                onChoiceSelected(choices[0])
            }
        } else {
            btnChoice1.visibility = View.GONE
        }

        if (choices.size > 1) {
            btnChoice2.visibility = View.VISIBLE
            btnChoice2.text = choices[1].text
            btnChoice2.setOnClickListener {
                onChoiceSelected(choices[1])
            }
        } else {
            btnChoice2.visibility = View.GONE
        }
    }

    private fun onChoiceSelected(choice: Choice) {
        choicesContainer.visibility = View.GONE
        addOutgoingMessage(choice.text)

        handler.postDelayed({
            processNode(choice.targetNodeId)
        }, 800L)
    }

    private fun addIncomingMessage(text: String, sender: String) {
        messageList.add(ChatMessage(text = text, sender = sender, isOutgoing = false))
        chatAdapter.notifyItemInserted(messageList.size - 1)
        rvMessages.smoothScrollToPosition(messageList.size - 1)
    }

    private fun addOutgoingMessage(text: String) {
        messageList.add(ChatMessage(text = text, sender = "شما", isOutgoing = true))
        chatAdapter.notifyItemInserted(messageList.size - 1)
        rvMessages.smoothScrollToPosition(messageList.size - 1)
    }
}
