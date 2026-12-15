package ir.kontrolyar.chatstory

import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var choice1Button: Button
    private lateinit var choice2Button: Button
    private lateinit var choicesContainer: View
    private lateinit var textStatus: TextView

    private val messages = mutableListOf<ChatMessage>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.rvMessages)
        choice1Button = findViewById(R.id.btnChoice1)
        choice2Button = findViewById(R.id.btnChoice2)
        choicesContainer = findViewById(R.id.choicesContainer)
        textStatus = findViewById(R.id.tvHeaderStatus)

        chatAdapter = ChatAdapter(messages)
        recyclerView.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        recyclerView.adapter = chatAdapter

        startStory()
    }

    private fun startStory() {
        showTypingAndSendMessage("سلام... بالاخره آنلاین شدی!", 1200) {
            showTypingAndSendMessage("خواهش می‌کنم جواب بده، فکر کنم یکی تو حیاطه... صدای پا شنیدم!", 2200) {
                showChoices(
                    "داری شوخی می‌کنی؟ کی می‌تونه باشه؟", 1,
                    "سریع درها رو قفل کن و چراغ‌ها رو خاموش کن!", 2
                )
            }
        }
    }

    private fun handleChoice(choiceText: String, nextStep: Int) {
        choicesContainer.visibility = View.GONE
        addMessage(choiceText, sender = "شما", isOutgoing = true)

        when (nextStep) {
            1 -> {
                showTypingAndSendMessage("شوخی چیه؟! نفسم بالا نمیاد...", 1500) {
                    showTypingAndSendMessage("از پنجره دیدمش، یه کاپشن سیاه پوشیده و زل زده به اتاقم!", 2500) {
                        showChoices(
                            "همین الان زنگ بزن به ۱۱۰!", 3,
                            "پرده رو بکش و برو توی کمد قایم شو!", 4
                        )
                    }
                }
            }

            2 -> {
                showTypingAndSendMessage("در ورودی رو قفل کردم... چراغ‌ها رو هم خاموش کردم.", 1800) {
                    showTypingAndSendMessage("صدا قطع شد... ولی حس می‌کنم یکی داره دستگیره در رو تکون میده!!", 2400) {
                        showChoices(
                            "جیغ بزن و بگو زنگ زدی به پلیس!", 5,
                            "ساکت بمون و آروم برو یه چاقو بردار!", 6
                        )
                    }
                }
            }

            3 -> {
                showTypingAndSendMessage("گوشی خط نمیده! فقط اینترنت این برنامه به زور وصله!", 1800) {
                    showTypingAndSendMessage("وای خدای من... صدای شکستن شیشه هال اومد! وارد خونه شد!!", 2400) {
                        showChoices(
                            "فرار کن سمت بالکن و کمک بخواه!", 7,
                            "زیر تخت قایم شو و اصلاً نفس نکش!", 7
                        )
                    }
                }
            }

            4 -> {
                showTypingAndSendMessage("رفتم تو کمد قایم شدم... صدای باز شدن در اومد.", 2000) {
                    showTypingAndSendMessage("داره قدم می‌زنه... قدم‌هاش دارن میان سمت اتاق خواب!", 2500) {
                        showChoices(
                            "همونجا بمون و تکون نخور!", 7,
                            "در کمد رو محکم نگه دار!", 7
                        )
                    }
                }
            }

            5 -> {
                showTypingAndSendMessage("فریاد زدم... یکهو صدای در زدن قطع شد.", 1600) {
                    showTypingAndSendMessage("اما بعدش یه پیامک اومد رو گوشیم: «می‌دونم کجایی، در رو باز کن!»", 2500) {
                        showChoices(
                            "پیامک از چه شماره‌ای اومده؟", 7,
                            "یا خدا! یعنی کی می‌تونه باشه؟", 7
                        )
                    }
                }
            }

            6 -> {
                showTypingAndSendMessage("رسیدم آشپزخونه... چاقو رو برداشتم.", 1800) {
                    showTypingAndSendMessage("سایه یه نفر رو روی دیوار راهرو می‌بینم... داره میاد سمتم!", 2400) {
                        showChoices(
                            "آماده باش از خودت دفاع کنی!", 7,
                            "چراغ رو یهو روشن کن و غافلگیرش کن!", 7
                        )
                    }
                }
            }

            7 -> {
                showTypingAndSendMessage("داره دستگیره در اتاق رو فشار میده...", 1800) {
                    showTypingAndSendMessage("در باز شد... صورتش رو دیدم...", 2200) {
                        showTypingAndSendMessage("باورم نمیشه... این... این که تویی؟!! 😱", 2800) {
                            showPaywallDialog()
                        }
                    }
                }
            }
        }
    }

    private fun showTypingAndSendMessage(text: String, delayMs: Long, onDelivered: (() -> Unit)? = null) {
        textStatus.text = "در حال نوشتن..."
        handler.postDelayed({
            textStatus.text = "آنلاین"
            addMessage(text, sender = "ناشناس", isOutgoing = false)
            onDelivered?.invoke()
        }, delayMs)
    }

    private fun addMessage(text: String, sender: String, isOutgoing: Boolean) {
        val message = ChatMessage(
            text = text,
            sender = sender,
            isOutgoing = isOutgoing
        )
        messages.add(message)
        chatAdapter.notifyItemInserted(messages.size - 1)
        recyclerView.smoothScrollToPosition(messages.size - 1)
    }

    private fun showChoices(choice1Text: String, next1: Int, choice2Text: String, next2: Int) {
        choice1Button.text = choice1Text
        choice1Button.setOnClickListener { handleChoice(choice1Text, next1) }

        choice2Button.text = choice2Text
        choice2Button.setOnClickListener { handleChoice(choice2Text, next2) }

        choicesContainer.visibility = View.VISIBLE
    }

    private fun showPaywallDialog() {
        AlertDialog.Builder(this)
            .setTitle("🔓 پایان فصل اول (راز نیمه‌شب)")
            .setMessage("ادامه این داستان مهیج و پرونده‌های ترسناک دیگر در فصل دوم منتظر شماست!\n\nبا باز کردن نسخه کامل، به تمام فصل‌ها دسترسی داشته باشید.")
            .setCancelable(false)
            .setPositiveButton("خرید و باز کردن فصل دوم (۱۹,۰۰۰ تومان)") { dialog, _ ->
                Toast.makeText(this, "در حال اتصال به درگاه پرداخت...", Toast.LENGTH_LONG).show()
                dialog.dismiss()
            }
            .setNegativeButton("شروع دوباره") { dialog, _ ->
                messages.clear()
                chatAdapter.notifyDataSetChanged()
                startStory()
                dialog.dismiss()
            }
            .show()
    }
}
