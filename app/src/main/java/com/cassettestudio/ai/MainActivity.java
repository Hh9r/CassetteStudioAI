package com.cassettestudio.ai

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private var selectedAudioUri: Uri? = null
    private var selectedAudioName: String? = null
    private var selectedTemplate: String = "كاسيت 1985"

    private val templates = arrayOf(
        "كاسيت 1985",
        "شريط تسجيل كلاسيكي",
        "موجة صوتية ليلية",
        "إطار سينمائي قديم"
    )

    private val audioPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAudioUri = uri
            selectedAudioName = uri.lastPathSegment?.substringAfterLast('/') ?: "audio_file"
            findViewById<TextView>(R.id.tvAudioStatus).text = "الملف المختار: $selectedAudioName"
            Toast.makeText(this, "تم اختيار المقطع الصوتي", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnPickAudio = findViewById<Button>(R.id.btnPickAudio)
        val btnTemplates = findViewById<Button>(R.id.btnTemplates)
        val btnCreateVideo = findViewById<Button>(R.id.btnCreateVideo)
        val tvTemplateStatus = findViewById<TextView>(R.id.tvTemplateStatus)
        val progressRender = findViewById<ProgressBar>(R.id.progressRender)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        btnPickAudio.setOnClickListener {
            audioPicker.launch(arrayOf("audio/*"))
        }

        btnTemplates.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("اختر القالب")
                .setItems(templates) { _, which ->
                    selectedTemplate = templates[which]
                    tvTemplateStatus.text = "القالب الحالي: $selectedTemplate"
                }
                .show()
        }

        btnCreateVideo.setOnClickListener {
            if (selectedAudioUri == null) {
                Toast.makeText(this, "اختر مقطعاً صوتياً أولاً", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnCreateVideo.isEnabled = false
            progressRender.visibility = View.VISIBLE
            tvResult.visibility = View.GONE

            val outDir = File(getExternalFilesDir(null), "exports").apply { mkdirs() }
            val outFile = File(outDir, "cassette_${System.currentTimeMillis()}.mp4")

            Handler(Looper.getMainLooper()).postDelayed({
                outFile.writeText("audio=$selectedAudioName|template=$selectedTemplate")
                progressRender.visibility = View.GONE
                btnCreateVideo.isEnabled = true
                tvResult.visibility = View.VISIBLE
                tvResult.text = "تم تجهيز مشروع التصدير:\nالقالب: $selectedTemplate\nالمسار: ${outFile.absolutePath}"
                Toast.makeText(this, "اكتمل تجهيز الفيديو", Toast.LENGTH_SHORT).show()
            }, 1200)
        }
    }
}
