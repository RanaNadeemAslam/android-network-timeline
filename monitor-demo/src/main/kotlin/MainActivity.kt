package dev.nadeemaslam.monitordemo

import android.app.Activity
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.*
import dev.nadeemaslam.handoff.*
import java.io.Closeable

class MainActivity : Activity() {
    private var observer: Closeable? = null
    private lateinit var output: TextView
    private val lines = ArrayDeque<String>()
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(62), dp(22), dp(48))
        }
        fun label(value: String, size: Float) = TextView(this).apply {
            text = value
            textSize = size
            setPadding(0, 0, 0, dp(18))
            column.addView(this)
        }
        label("ANDROID    /    CONNECTIVITY", 12f).letterSpacing = .12f
        label("Network timeline", 30f).setTextColor(-1)
        label("Switch between Wi-Fi and mobile data. Times show when Android reports validation. VPN traffic is not tested.", 16f)
        column.addView(Button(this).apply {
            setText(R.string.restart)
            isAllCaps = false
            setOnClickListener { record() }
        })
        output = label("", 14f).apply {
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            setLineSpacing(dp(5).toFloat(), 1f)
            setPadding(0, dp(24), 0, dp(24))
        }
        setContentView(ScrollView(this).apply { addView(column) })
    }

    private fun record() {
        observer?.close()
        lines.clear()
        output.setText(R.string.waiting)
        observer = getSystemService(ConnectivityManager::class.java).observeDefault {
            if (lines.size == 100) lines.removeLast()
            lines.addFirst("+${it.elapsedMs} ms\n${it.message}")
            output.text = lines.joinToString("\n\n")
        }
    }

    override fun onStart() { super.onStart(); record() }
    override fun onStop() { observer?.close(); super.onStop() }
}
