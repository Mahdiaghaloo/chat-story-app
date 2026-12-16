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
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import java.io.InputStreamReader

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

    // شناسه محصول
    private val SKU_UNLOCK_STORY = "unlock_full_story"
    private lateinit var payment: Payment
    private var isStoryUnlocked = false
    private var pendingNodeIdAfterPayment: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("ChatStoryPrefs", Context.MODE_PRIVATE)
        isStoryUnlocked = prefs.getBoolean("is_story_unlocked", false)

        initViews()
        initBazaarPayment()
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

    private fun initBazaarPayment() {
        val paymentConfig = PaymentConfiguration(localSecurityCheck = SecurityCheck.Disable)
        payment = Payment(context = this, config = paymentConfig)

        payment.connect {
            connectionSucceed {
                payment.getPurchasedProducts {
                    querySucceed { purchasedList ->
                        val hasPurchased = purchasedList.any { it.productId == SKU_UNLOCK_STORY }
                        if (hasPurchased) {
                            isStoryUnlocked = true
                            prefs.edit().putBoolean("is_story_unlocked", true).apply()
                        }
                    }
                    queryFailed { _ -> }
                }
            }
            connectionFailed { _ -> }
        }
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

        // اگر نود پرداخت است و هنوز باز نشده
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
            .setMessage("برای فاش شدن هویت واقعی ناشناس و ادامه ماجرا، نسخه کامل را فعال کنید.")
            .setCancelable(false)
            .setPositiveButton("خرید از بازار") { _, _ ->
                launchPurchaseFlow()
            }
            // دکمه اختصاصی برای تست روی شبیه‌ساز:
            .setNeutralButton("🧪 تست شبیه‌سازی خرید") { _, _ ->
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
        Toast.makeText(this, "✅ خرید تستی انجام شد! در حال انتقال به ادامه داستان...", Toast.LENGTH_SHORT).show()
        
        // ادامه فوری داستان
        processNode(continueNodeId)
    }

    private fun launchPurchaseFlow() {
        payment.purchaseProduct(
            registry = activityResultRegistry,
            requestCode = 1001,
            productId = SKU_UNLOCK_STORY
        ) {
            purchaseFlowBegan {}
            failedToBeginFlow { _ ->
                Toast.makeText(this@MainActivity, "خطا در اتصال به بازار (آیا بازار نصب است؟)", Toast.LENGTH_LONG).show()
            }
            purchaseSucceed { _ ->
                pendingNodeIdAfterPayment?.let { nextNode ->
                    unlockAndContinue(nextNode)
                }
            }
            purchaseFailed { _, _ ->
                Toast.makeText(this@MainActivity, "پرداخت لغو شد.", Toast.LENGTH_SHORT).show()
            }
        }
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

    override fun onDestroy() {
        super.onDestroy()
        payment.disconnect()
    }
}
