package com.example.printxpresss;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnReset;
    private TextView tvBackToLogin;
    private DatabaseHelper dbHelper;

    private final android.os.Handler clearErrorHandler = new android.os.Handler();
    private final Runnable clearErrorRunnable = new Runnable() {
        @Override
        public void run() {
            if (tilName != null) tilName.setError(null);
            if (tilEmail != null) tilEmail.setError(null);
            if (tilPassword != null) tilPassword.setError(null);
            if (tilConfirmPassword != null) tilConfirmPassword.setError(null);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = new DatabaseHelper(this);

        // Adjust padding to handle system bars AND the soft keyboard dynamically!
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, Math.max(systemBars.bottom, ime.bottom));
            return insets;
        });

        // Initialize Views
        tilName = findViewById(R.id.til_forgot_name);
        tilEmail = findViewById(R.id.til_forgot_email);
        tilPassword = findViewById(R.id.til_forgot_password);
        tilConfirmPassword = findViewById(R.id.til_forgot_confirm_password);

        etName = findViewById(R.id.et_forgot_name);
        etEmail = findViewById(R.id.et_forgot_email);
        etPassword = findViewById(R.id.et_forgot_password);
        etConfirmPassword = findViewById(R.id.et_forgot_confirm_password);

        btnReset = findViewById(R.id.btn_reset_password);
        tvBackToLogin = findViewById(R.id.tv_back_to_login);

        // Back to Login click
        if (tvBackToLogin != null) {
            tvBackToLogin.setOnClickListener(v -> {
                finish();
            });
        }

        // Reset click
        if (btnReset != null) {
            btnReset.setOnClickListener(v -> handleResetPassword());
        }
    }

    private void handleResetPassword() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            tilName.setError("Name is required");
            isValid = false;
        } else {
            tilName.setError(null);
        }

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            isValid = false;
        } else {
            tilEmail.setError(null);
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            tilPassword.setError(null);
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Confirm password is required");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            isValid = false;
        } else {
            tilConfirmPassword.setError(null);
        }

        if (isValid) {
            boolean success = dbHelper.resetPassword(name, email, password);
            if (success) {
                Toast.makeText(this, "Password Reset Successful! Please Login.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Incorrect Name or Email details.", Toast.LENGTH_LONG).show();
            }
        } else {
            clearErrorHandler.removeCallbacks(clearErrorRunnable);
            clearErrorHandler.postDelayed(clearErrorRunnable, 3000); // 3 seconds timeout
        }
    }
}
