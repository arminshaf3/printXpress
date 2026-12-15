package com.example.printxpresss;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputEditText etOldPassword, etNewPassword, etConfirmPassword;
    private Button btnUpdate;
    private ImageView ivBack;
    private DatabaseHelper dbHelper;
    private long userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_change_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getLongExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "Session error, please try again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etOldPassword = findViewById(R.id.et_old_password);
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnUpdate = findViewById(R.id.btn_update_password);
        ivBack = findViewById(R.id.iv_back_button);

        ivBack.setOnClickListener(v -> finish());
        btnUpdate.setOnClickListener(v -> updatePassword());
    }

    private void updatePassword() {
        String oldPass = etOldPassword.getText().toString();
        String newPass = etNewPassword.getText().toString();
        String confirmPass = etConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(oldPass) || TextUtils.isEmpty(newPass) || TextUtils.isEmpty(confirmPass)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            etConfirmPassword.setError("New passwords do not match");
            etConfirmPassword.postDelayed(() -> etConfirmPassword.setError(null), 3000);
            return;
        }

        boolean updated = dbHelper.updateUserPassword(userId, oldPass, newPass);
        if (updated) {
            Toast.makeText(this, "Password updated successfully.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Incorrect current password.", Toast.LENGTH_SHORT).show();
        }
    }
}
