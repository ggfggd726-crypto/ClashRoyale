package com.example.clashroyaleai

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("capture_state", Context.MODE_PRIVATE) }
    private val projectionRequest = 4101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 4102)
        buildUi()
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    private fun buildUi() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
            setBackgroundColor(0xFF101820.toInt())
        }
        content.addView(TextView(this).apply {
            text = "皇室战争 AI 实验室"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
        })
        content.addView(TextView(this).apply {
            text = "第一阶段：安卓端屏幕采集与运行环境验证"
            textSize = 15f
            setTextColor(0xFFB9C7D3.toInt())
            setPadding(0, 12, 0, 24)
        })
        status = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 12, 0, 24)
        }
        content.addView(status)
        content.addView(makeButton("授权并开始屏幕采集") { requestCapture() })
        content.addView(makeButton("停止屏幕采集") {
            stopService(Intent(this, ScreenCaptureService::class.java))
            refreshStatus()
        })
        content.addView(makeButton("打开无障碍设置（可选）") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        content.addView(makeButton("刷新状态") { refreshStatus() })
        content.addView(TextView(this).apply {
            text = "\n重要说明\n当前是可编译的工程原型，不是已经训练完成的游戏 AI。此版本验证屏幕采集、前台服务和权限状态；尚未实现卡牌/兵种视觉识别、强化学习或自动出牌。请先只在训练营或允许的测试环境验证，并遵守游戏服务条款。"
            textSize = 14f
            setTextColor(0xFFFFD18A.toInt())
            setPadding(0, 24, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(content) })
    }

    private fun makeButton(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 10 }
        }

    private fun requestCapture() {
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), projectionRequest)
    }

    @Deprecated("Deprecated API retained for broad compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == projectionRequest && resultCode == RESULT_OK && data != null) {
            val service = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service) else startService(service)
            status.postDelayed({ refreshStatus() }, 800)
        }
    }

    private fun refreshStatus() {
        val frames = prefs.getLong("frames_seen", 0L)
        val enabled = GameAccessibilityService.isEnabled(this)
        status.text = """
            屏幕采集帧数：$frames
            无障碍服务：${if (enabled) "已开启" else "未开启"}
            训练策略：尚未接入（当前原型）

            屏幕采集每次都需要你在系统弹窗中授权。
        """.trimIndent()
    }
}
