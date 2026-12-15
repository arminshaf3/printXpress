package com.example.printxpresss;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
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

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone, etAddress;
    private Button btnSave;
    private ImageView ivBack, ivAvatar;
    private com.google.android.material.card.MaterialCardView cvAvatarContainer;
    private DatabaseHelper dbHelper;
    private long userId = -1;
    
    private String selectedAvatarPath = null;
    private static final int REQUEST_CODE_PICK_IMAGE = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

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

        etName = findViewById(R.id.et_edit_name);
        etPhone = findViewById(R.id.et_edit_phone);
        etAddress = findViewById(R.id.et_edit_address);
        btnSave = findViewById(R.id.btn_save_profile);
        ivBack = findViewById(R.id.iv_back_button);
        ivAvatar = findViewById(R.id.iv_edit_profile_avatar);
        cvAvatarContainer = findViewById(R.id.cv_avatar_container);

        loadUserData();

        ivBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProfileDetails());
        cvAvatarContainer.setOnClickListener(v -> showPhotoActionsDialog());
    }

    private void loadUserData() {
        Cursor cursor = dbHelper.getUserDetails(userId);
        if (cursor != null && cursor.moveToFirst()) {
            int nameIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_NAME);
            int phoneIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_PHONE);
            int addrIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_ADDRESS);
            int avatarIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_AVATAR);

            if (nameIdx != -1) etName.setText(cursor.getString(nameIdx));
            if (phoneIdx != -1) etPhone.setText(cursor.getString(phoneIdx));
            if (addrIdx != -1) etAddress.setText(cursor.getString(addrIdx));
            
            if (avatarIdx != -1) {
                String avatarPath = cursor.getString(avatarIdx);
                ivAvatar.setImageURI(null);
                ivAvatar.setImageDrawable(null);
                if (avatarPath != null && !avatarPath.isEmpty()) {
                    selectedAvatarPath = avatarPath;
                    File file = new File(avatarPath);
                    if (file.exists()) {
                        ivAvatar.setImageURI(Uri.fromFile(file));
                        ivAvatar.setImageTintList(null); // Clear default tint
                        ivAvatar.setPadding(0, 0, 0, 0); // Fill the entire circular canvas
                    } else {
                        resetAvatarToPlaceholder();
                    }
                } else {
                    resetAvatarToPlaceholder();
                }
            }
            cursor.close();
        }
    }

    private static class DialogItem {
        String text;
        int iconRes;

        DialogItem(String text, int iconRes) {
            this.text = text;
            this.iconRes = iconRes;
        }
    }

    private void showPhotoActionsDialog() {
        boolean hasPhoto = selectedAvatarPath != null && !selectedAvatarPath.isEmpty() && new File(selectedAvatarPath).exists();

        final java.util.List<DialogItem> items = new java.util.ArrayList<>();
        if (hasPhoto) {
            items.add(new DialogItem("Edit Profile Photo", R.drawable.ic_edit));
            items.add(new DialogItem("Delete Current Photo", android.R.drawable.ic_menu_delete));
        } else {
            items.add(new DialogItem("Add Profile Photo", R.drawable.ic_edit));
        }
        items.add(new DialogItem("Cancel", android.R.drawable.ic_menu_close_clear_cancel));

        android.widget.ListAdapter adapter = new android.widget.ArrayAdapter<DialogItem>(
                this, R.layout.dialog_item_with_icon, R.id.tv_dialog_text, items) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                ImageView ivIcon = view.findViewById(R.id.iv_dialog_icon);
                TextView tvText = view.findViewById(R.id.tv_dialog_text);

                DialogItem item = getItem(position);
                if (item != null && ivIcon != null && tvText != null) {
                    tvText.setText(item.text);
                    ivIcon.setImageResource(item.iconRes);
                    if (item.text.equals("Delete Current Photo")) {
                        ivIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#EF4444")));
                        tvText.setTextColor(Color.parseColor("#EF4444"));
                    } else if (item.text.equals("Cancel")) {
                        ivIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#64748B")));
                        tvText.setTextColor(Color.parseColor("#64748B"));
                    } else {
                        ivIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#00ADEF")));
                        tvText.setTextColor(Color.parseColor("#0F172A"));
                    }
                }
                return view;
            }
        };

        android.view.View dialogView = android.view.LayoutInflater.from(this).inflate(R.layout.dialog_profile_photo_options, null);
        android.widget.ListView lvOptions = dialogView.findViewById(R.id.lv_options);
        lvOptions.setAdapter(adapter);

        androidx.appcompat.app.AlertDialog alertDialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        if (alertDialog.getWindow() != null) {
            alertDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        }

        lvOptions.setOnItemClickListener((parent, view, position, id) -> {
            alertDialog.dismiss();
            DialogItem selection = items.get(position);
            if ("Add Profile Photo".equals(selection.text) || "Edit Profile Photo".equals(selection.text)) {
                Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
            } else if ("Delete Current Photo".equals(selection.text)) {
                selectedAvatarPath = "";
                ivAvatar.setImageURI(null);
                ivAvatar.setImageDrawable(null);
                ivAvatar.setImageResource(R.drawable.ic_person);
                ivAvatar.setImageTintList(ColorStateList.valueOf(Color.parseColor("#ED008C"))); // Magenta placeholder tint
                int paddingPx = (int) (12 * getResources().getDisplayMetrics().density);
                ivAvatar.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
                Toast.makeText(this, "Photo marked for removal. Click 'Save' to commit.", Toast.LENGTH_SHORT).show();
            }
        });

        alertDialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                String savedPath = saveAvatarToInternalStorage(imageUri);
                if (savedPath != null) {
                    selectedAvatarPath = savedPath;
                    ivAvatar.setImageURI(null);
                    ivAvatar.setImageDrawable(null);
                    ivAvatar.setImageURI(Uri.fromFile(new File(selectedAvatarPath)));
                    ivAvatar.setImageTintList(null); // Clear tint for raw photo
                    ivAvatar.setPadding(0, 0, 0, 0); // Fill the circular layout
                    Toast.makeText(this, "Photo updated. Click 'Save' to commit.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to load selected image.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private String saveAvatarToInternalStorage(Uri uri) {
        try {
            java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            
            File file = new File(getFilesDir(), "avatar_" + userId + ".jpg");
            java.io.FileOutputStream outputStream = new java.io.FileOutputStream(file);
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void resetAvatarToPlaceholder() {
        selectedAvatarPath = "";
        ivAvatar.setImageResource(R.drawable.ic_person);
        ivAvatar.setImageTintList(ColorStateList.valueOf(Color.parseColor("#ED008C"))); // Magenta placeholder tint
        int paddingPx = (int) (12 * getResources().getDisplayMetrics().density);
        ivAvatar.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
    }

    private void saveProfileDetails() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name cannot be empty");
            etName.postDelayed(() -> etName.setError(null), 3000);
            return;
        }

        dbHelper.updateUserDetails(userId, name, phone, address);
        if (selectedAvatarPath != null) {
            dbHelper.updateUserAvatar(userId, selectedAvatarPath);
            if (selectedAvatarPath.isEmpty()) {
                try {
                    File file = new File(getFilesDir(), "avatar_" + userId + ".jpg");
                    if (file.exists()) {
                        file.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        Toast.makeText(this, "Profile updated successfully.", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}
