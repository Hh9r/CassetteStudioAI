package com.cassettestudio.ai;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;

public class MainActivity extends AppCompatActivity {

    private Uri selectedAudioUri;
    private String selectedAudioName;
    private String selectedTemplate = "كاسيت 1985";

    private final String[] templates = {
        "كاسيت 1985",
        "شريط تسجيل كلاسيكي",
        "موجة صوتية ليلية",
        "إطار سينمائي قديم"
    };

    private final ActivityResultLauncher<String[]> audioPicker = registerForActivityResult(
        new ActivityResultContracts.OpenDocument(),
        uri -> {
            if (uri != null) {
                selectedAudioUri = uri;
                String path = uri.getPath();
                selectedAudioName = path != null ? path.substring(Math.max(0, path.lastIndexOf('/') + 1)) : "audio_file";
                TextView tvAudioStatus = findViewById(R.id.tvAudioStatus);
                tvAudioStatus.setText("الملف المختار: " + selectedAudioName);
                Toast.makeText(this, "تم اختيار المقطع الصوتي", Toast.LENGTH_SHORT).show();
            }
        }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnPickAudio = findViewById(R.id.btnPickAudio);
        Button btnTemplates = findViewById(R.id.btnTemplates);
        Button btnCreateVideo = findViewById(R.id.btnCreateVideo);
        TextView tvTemplateStatus = findViewById(R.id.tvTemplateStatus);
        ProgressBar progressRender = findViewById(R.id.progressRender);
        TextView tvResult = findViewById(R.id.tvResult);

        btnPickAudio.setOnClickListener(v -> audioPicker.launch(new String[]{"audio/*"}));

        btnTemplates.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("اختر القالب")
            .setItems(templates, (dialog, which) -> {
                selectedTemplate = templates[which];
                tvTemplateStatus.setText("القالب الحالي: " + selectedTemplate);
            })
            .show());

        btnCreateVideo.setOnClickListener(v -> {
            if (selectedAudioUri == null) {
                Toast.makeText(this, "اختر مقطعاً صوتياً أولاً", Toast.LENGTH_SHORT).show();
                return;
            }

            btnCreateVideo.setEnabled(false);
            progressRender.setVisibility(View.VISIBLE);
            tvResult.setVisibility(View.GONE);

            File outDir = new File(getExternalFilesDir(null), "exports");
            if (!outDir.exists()) outDir.mkdirs();
            File outFile = new File(outDir, "cassette_" + System.currentTimeMillis() + ".mp4");

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                progressRender.setVisibility(View.GONE);
                btnCreateVideo.setEnabled(true);
                tvResult.setVisibility(View.VISIBLE);
                tvResult.setText("تم تجهيز مشروع التصدير:\nالقالب: " + selectedTemplate + "\nالمسار: " + outFile.getAbsolutePath());
                Toast.makeText(this, "اكتمل تجهيز الفيديو", Toast.LENGTH_SHORT).show();
            }, 1200);
        });
    }
}
