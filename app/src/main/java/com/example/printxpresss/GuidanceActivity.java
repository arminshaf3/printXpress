package com.example.printxpresss;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.appbar.MaterialToolbar;

public class GuidanceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_guidance);

        // Adjust padding for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Design Guidelines");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Setup Support Contacts Action Buttons
        setupSupportTriggers();
    }

    private void setupSupportTriggers() {
        android.widget.Button btnEmail = findViewById(R.id.btn_support_email);
        android.widget.Button btnCall = findViewById(R.id.btn_support_call);

        if (btnEmail != null) {
            btnEmail.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SENDTO);
                intent.setData(android.net.Uri.parse("mailto:support@printxpress.lk"));
                startActivity(intent);
            });
        }

        if (btnCall != null) {
            btnCall.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_DIAL);
                intent.setData(android.net.Uri.parse("tel:+94112345678"));
                startActivity(intent);
            });
        }
    }
}
