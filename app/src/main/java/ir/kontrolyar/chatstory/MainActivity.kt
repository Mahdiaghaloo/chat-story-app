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

        recyclerView = findViewById(R.id.chatRecyclerView)
        choice1Button = findViewById(R.id.choice1Button)
        choice2Button = findViewById(R.id.choice2Button)
        choicesContainer = findViewById(R.id.choicesContainer)
        textStatus = findViewById(R.id.textStatus)

        chatAdapter = ChatAdapter(messages)
        recyclerView.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        recyclerView.adapter = chatAdapter

        // شروع داستان
        startStory()
    }

    private fun startStory() {
        showTypingAndSendMessage("سلام... تویی؟ بالاخره آنلاین شدی!", 1200) {
            showTypingAndSendMessage("خواهش می‌کنم جواب بده، فکر کنم یکی پشت در حیاطه... صدای پا می‌شنوم!", 2200) {
                showChoices(
                    StoryChoice("داری شوخی می‌کنی؟ کی می‌تونه باشه؟", "step_ask_who"),
                    StoryChoice("سریع درها رو قفل کن و چراغ‌ها رو خاموش کن!", "step_lock_doors")
                )
            }
        }
    }

    private fun handleChoice(choice: StoryChoice) {
        // مخفی کردن گزینه‌ها
        choicesContainer.visibility = View.GONE

        // اضافه کردن پیام ارسال شده توسط کاربر
        addMessage(choice.text, MessageSender.USER)

        when (choice.targetNodeId) {
            "step_ask_who" -> {
                showTypingAndSendMessage("شوخی چیه؟! نفسم بند اومده...", 1500) {
                    showTypingAndSendMessage("از پنجره نگاه کردم، یه نفر با کاپشن سیاه و ماسک ایستاده و زل زده به پنجره اتاقم!", 2500) {
                        showChoices(
                            StoryChoice("همین الان زنگ بزن به ۱۱۰!", "step_police"),
                            StoryChoice("پرده رو بکش و برو توی کمد قایم شو!", "step_hide")
                        )
                    }
                }
            }

            "step_lock_doors" -> {
                showTypingAndSendMessage("در ورودی رو قفل کردم... وایستا، چراغ‌ها رو خاموش کردم.", 1800) {
                    showTypingAndSendMessage("صدا قطع شد... ولی حس می‌کنم یکی داره دستگیره در رو تکون میده!!", 2400) {
                        showChoices(
                            StoryChoice("جیغ بزن و بگو زنگ زدی به پلیس!", "step_scream"),
                            StoryChoice("ساکت بمون و آروم برو سمت آشپزخونه یه چاقو بردار!", "step_knife")
                        )
                    }
                }
            }

            "step_police" -> {
                showTypingAndSendMessage("گوشی خط نمی‌ده! فقط اینترنت این برنامه به زور کار می‌کنه!", 1800) {
                    showTypingAndSendMessage("وای خدای من... صدای شکستن شیشه اومد! وارد خونه شد!!", 2300) {
                        showChoices(
                            StoryChoice("فرار کن سمت بالکن و کمک بخواه!", "step_climax"),
                            StoryChoice("زیر تخت قایم شو و اصلاً نفس نکش!", "step_climax")
                        )
                    }
                }
            }

            "step_hide" -> {
                showTypingAndSendMessage("رفتم توی کمد... صدای باز شدن در هال اومد.", 2000) {
                    showTypingAndSendMessage("داره قدم می‌زنه... قدم‌هاش دارن میان سمت اتاق خواب!", 2500) {
                        showChoices(
                            StoryChoice("همونجا بمون و تکون نخور!", "step_climax"),
                            StoryChoice("در کمد رو محکم نگه دار!", "step_climax")
                        )
                    }
                }
            }

            "step_scream" -> {
                showTypingAndSendMessage("فریاد زدم... یکهو صدای در زدن قطع شد.", 1600) {
                    showTypingAndSendMessage("اما بعدش یه پیامک اومد روی گوشیم: «می‌دونم کجایی، در رو باز کن!»", 2500) {
                        showChoices(
                            StoryChoice("پیامک از چه شماره‌ای اومده؟", "step_climax"),
                            StoryChoice("یا خدا! یعنی کی می‌تونه باشه؟", "step_climax")
                        )
                    }
                }
            }

            "step_knife" -> {
                showTypingAndSendMessage("رسیدم آشپزخونه... چاقو رو برداشتم.", 1800) {
                    showTypingAndSendMessage("سایه یه نفر رو روی دیوار راهرو می‌بینم... داره میاد سمتم!", 2400) {
                        showChoices(
                            StoryChoice("آماده باش از خودت دفاع کنی!", "step_climax"),
                            StoryChoice("چراغ رو یهو روشن کن و غافلگیرش کن!", "step_climax")
                        )
                    }
                }
            }

            "step_climax" -> {
                showTypingAndSendMessage("داره دستگیره در رو فشار میده...", 1800) {
                    showTypingAndSendMessage("در داره باز می‌شه... صورتش رو دیدم...", 2200) {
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
            addMessage(text, MessageSender.OTHER)
            onDelivered?.invoke()
        }, delayMs)
    }

    private fun addMessage(text: String, sender: MessageSender) {
        messages.add(ChatMessage(text = text, sender = sender))
        chatAdapter.notifyItemInserted(messages.size - 1)
        recyclerView.smoothScrollToPosition(messages.size - 1)
    }

    private fun showChoices(choice1: StoryChoice, choice2: StoryChoice) {
        choice1Button.text = choice1.text
        choice1Button.setOnClickListener { handleChoice(choice1) }

        choice2Button.text = choice2.text
        choice2Button.setOnClickListener { handleChoice(choice2) }

        choicesContainer.visibility = View.VISIBLE
    }

    private fun showPaywallDialog() {
        AlertDialog.Builder(this)
            .setTitle("🔓 پایان فصل اول (راز نیمه‌شب)")
            .setMessage("ادامه این داستان مهیج و پرونده‌های ترسناک دیگر در فصل دوم منتظر شماست!\n\nبا باز کردن نسخه کامل، به تمام فصل‌ها و پایان‌های مخفی دسترسی داشته باشید.")
            .setCancelable(false)
            .setPositiveButton("خرید و باز کردن فصل دوم (۱۹,۰۰۰ تومان)") { dialog, _ ->
                Toast.makeText(this, "در حال اتصال به درگاه پرداخت بازار...", Toast.LENGTH_LONG).show()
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
