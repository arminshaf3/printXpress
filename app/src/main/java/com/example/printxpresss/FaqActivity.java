package com.example.printxpresss;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.appbar.MaterialToolbar;

public class FaqActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_faq);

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
            getSupportActionBar().setTitle("Frequently Asked Questions");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Setup Interactive Collapsible FAQ Items
        setupFaqItem(R.id.cv_faq_1, R.id.tv_faq_answer_1, R.id.v_faq_separator_1, R.id.iv_faq_chevron_1);
        setupFaqItem(R.id.cv_faq_2, R.id.tv_faq_answer_2, R.id.v_faq_separator_2, R.id.iv_faq_chevron_2);
        setupFaqItem(R.id.cv_faq_3, R.id.tv_faq_answer_3, R.id.v_faq_separator_3, R.id.iv_faq_chevron_3);
        setupFaqItem(R.id.cv_faq_4, R.id.tv_faq_answer_4, R.id.v_faq_separator_4, R.id.iv_faq_chevron_4);
    }

    private void setupFaqItem(int cardId, int answerId, int separatorId, int chevronId) {
        com.google.android.material.card.MaterialCardView card = findViewById(cardId);
        android.widget.TextView answer = findViewById(answerId);
        android.view.View separator = findViewById(separatorId);
        android.widget.ImageView chevron = findViewById(chevronId);

        if (card != null && answer != null && separator != null && chevron != null) {
            card.setOnClickListener(v -> {
                if (answer.getVisibility() == android.view.View.GONE) {
                    answer.setVisibility(android.view.View.VISIBLE);
                    separator.setVisibility(android.view.View.VISIBLE);
                    chevron.animate().rotation(270).setDuration(200).start(); // points up
                    card.setStrokeColor(android.graphics.Color.parseColor("#00ADEF")); // Cyan highlight when expanded
                } else {
                    answer.setVisibility(android.view.View.GONE);
                    separator.setVisibility(android.view.View.GONE);
                    chevron.animate().rotation(90).setDuration(200).start(); // points down
                    card.setStrokeColor(android.graphics.Color.parseColor("#E2E8F0")); // Reset stroke outline
                }
            });
        }
    }
}
