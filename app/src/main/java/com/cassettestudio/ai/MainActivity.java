package com.cassettestudio.ai;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private Uri selectedAudioUri;

    private final ActivityResultLauncher<String[]> pickAudioLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    selectedAudioUri = uri;
                    getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                    tvStatus.setText("تم اختيار المقطع الصوتي بنجاح");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        Button btnPickAudio = findViewById(R.id.btnPickAudio);
        Button btnTemplates = findViewById(R.id.btnTemplates);

        btnPickAudio.setOnClickListener(v ->
                pickAudioLauncher.launch(new String[]{"audio/*"})
        );

        btnTemplates.setOnClickListener(v -> {
            String msg = (selectedAudioUri == null)
                    ? "أنماط الثمانينات، الأسود الذهبي، والقماش الأزرق جاهزة"
                    : "جاهز لتطبيق القالب على المقطع المختار";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });
    }
}
