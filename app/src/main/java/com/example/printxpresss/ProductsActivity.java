package com.example.printxpresss;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

public class ProductsActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PLACE_ORDER = 1001;

    private DatabaseHelper dbHelper;
    private long userId = -1;
    private LinearLayout llProductsList;
    private EditText etSearch;
    private View cvSearchSuggestions;
    private LinearLayout llSuggestionsList;
    private ImageView ivClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_products);

        // Adjust padding to handle system bars gracefully
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Database
        dbHelper = new DatabaseHelper(this);

        // Retrieve extras
        userId = getIntent().getLongExtra("USER_ID", -1);
        String initialQuery = getIntent().getStringExtra("SEARCH_QUERY");

        if (userId == -1) {
            Toast.makeText(this, "Session error, please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Setup Header Back Button
        ImageView ivBack = findViewById(R.id.iv_back_button);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });
        }

        // Bind Views
        llProductsList = findViewById(R.id.ll_products_list);
        etSearch = findViewById(R.id.et_search_products);
        cvSearchSuggestions = findViewById(R.id.cv_search_suggestions);
        llSuggestionsList = findViewById(R.id.ll_search_suggestions_list);
        ivClear = findViewById(R.id.iv_search_clear);

        // Setup Search Input Text Watcher
        if (etSearch != null) {
            if (ivClear != null) {
                ivClear.setOnClickListener(v -> etSearch.setText(""));
            }

            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(android.text.Editable s) {
                    String query = s.toString().trim();
                    if (ivClear != null) {
                        ivClear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                    }
                    if (cvSearchSuggestions != null && llSuggestionsList != null) {
                        updateSearchSuggestions(query, cvSearchSuggestions, llSuggestionsList, etSearch);
                    }
                    renderProductsList(query, llProductsList);
                }
            });
        }

        // Setup Bottom Navigation
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigation = findViewById(R.id.bottom_navigation);
        if (bottomNavigation != null) {
            bottomNavigation.setOnApplyWindowInsetsListener(null);
            bottomNavigation.setSelectedItemId(R.id.menu_products);
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.menu_products) {
                    return true;
                } else {
                    Intent data = new Intent();
                    data.putExtra("NAVIGATE_TAB_ID", itemId);
                    setResult(RESULT_OK, data);
                    finish();
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    return true;
                }
            });
            updateBottomNavProfileIcon(bottomNavigation);
        }

        // Apply initial search query if provided, otherwise render full catalog
        if (initialQuery != null && !initialQuery.trim().isEmpty()) {
            if (etSearch != null) {
                etSearch.setText(initialQuery);
                etSearch.setSelection(initialQuery.length());
            }
            renderProductsList(initialQuery.trim(), llProductsList);
        } else {
            renderProductsList("", llProductsList);
        }
    }

    private void renderProductsList(String query, LinearLayout llProductsList) {
        llProductsList.removeAllViews();
        Cursor cursor = dbHelper.getAllProducts();
        if (cursor != null) {
            int nameIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_NAME);
            int descIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_DESC);
            int priceIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_PRICE);
            int specsIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_SPECS);
            int categoryIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_CATEGORY);

            while (cursor.moveToNext()) {
                String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
                String desc = descIdx != -1 ? cursor.getString(descIdx) : "";
                double price = priceIdx != -1 ? cursor.getDouble(priceIdx) : 0.0;
                String specs = specsIdx != -1 ? cursor.getString(specsIdx) : "";
                String category = categoryIdx != -1 ? cursor.getString(categoryIdx) : "";

                // Search query filtering
                if (!query.isEmpty()) {
                    if (!name.toLowerCase().contains(query.toLowerCase()) &&
                        !desc.toLowerCase().contains(query.toLowerCase())) {
                        continue;
                    }
                }

                View cardView = LayoutInflater.from(this).inflate(R.layout.item_product_card, llProductsList, false);

                TextView tvTitle = cardView.findViewById(R.id.tv_product_title);
                TextView tvDesc = cardView.findViewById(R.id.tv_product_description);
                TextView tvPrice = cardView.findViewById(R.id.tv_product_price);
                Button btnOrder = cardView.findViewById(R.id.btn_product_order);
                ImageView ivProductImage = cardView.findViewById(R.id.iv_product_image);

                tvTitle.setText(name);
                tvDesc.setText(desc);
                tvPrice.setText(String.format("LKR %.2f each", price));
                if (ivProductImage != null) {
                    if (name.equalsIgnoreCase("Business Cards")) {
                        ivProductImage.setImageResource(R.drawable.ic_prod_business_card);
                    } else if (name.equalsIgnoreCase("Posters")) {
                        ivProductImage.setImageResource(R.drawable.ic_prod_poster);
                    } else if (name.equalsIgnoreCase("Flyers & Brochures")) {
                        ivProductImage.setImageResource(R.drawable.ic_prod_flyer);
                    } else if (name.equalsIgnoreCase("Stickers")) {
                        ivProductImage.setImageResource(R.drawable.ic_prod_sticker);
                    } else if (name.equalsIgnoreCase("Custom T-Shirts")) {
                        ivProductImage.setImageResource(R.drawable.ic_prod_tshirt);
                    } else if (name.equalsIgnoreCase("Custom Mugs")) {
                        ivProductImage.setImageResource(R.drawable.ic_prod_mug);
                    } else {
                        ivProductImage.setImageResource(R.drawable.logo);
                    }
                }

                btnOrder.setOnClickListener(v -> {
                    Intent intent = new Intent(ProductsActivity.this, PlaceOrderActivity.class);
                    intent.putExtra("USER_ID", userId);
                    intent.putExtra("PRODUCT_NAME", name);
                    intent.putExtra("PRODUCT_DESC", desc);
                    intent.putExtra("PRODUCT_PRICE", price);
                    intent.putExtra("PRODUCT_SPECS", specs);
                    startActivityForResult(intent, REQUEST_CODE_PLACE_ORDER);
                });

                llProductsList.addView(cardView);
            }
            cursor.close();
        }
    }

    private void updateSearchSuggestions(String query, View cvSuggestions, LinearLayout llSuggestionsList, EditText etSearch) {
        if (query.isEmpty()) {
            cvSuggestions.setVisibility(View.GONE);
            return;
        }

        llSuggestionsList.removeAllViews();
        Cursor cursor = dbHelper.getAllProducts();
        int count = 0;
        if (cursor != null) {
            int nameIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_NAME);
            while (cursor.moveToNext() && count < 4) {
                String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
                if (name.toLowerCase().contains(query.toLowerCase()) && !name.equalsIgnoreCase(query)) {
                    count++;
                    // Create suggestion row container
                    LinearLayout row = new LinearLayout(this);
                    row.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT));
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    row.setPadding(dpToPx(16), dpToPx(10), dpToPx(16), dpToPx(10));
                    row.setClickable(true);
                    row.setFocusable(true);

                    // Add background ripple effect
                    android.util.TypedValue outValue = new android.util.TypedValue();
                    getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
                    row.setBackgroundResource(outValue.resourceId);

                    // Add search icon
                    android.widget.ImageView ivSearch = new android.widget.ImageView(this);
                    LinearLayout.LayoutParams ivParams = new LinearLayout.LayoutParams(dpToPx(18), dpToPx(18));
                    ivParams.setMarginEnd(dpToPx(12));
                    ivSearch.setLayoutParams(ivParams);
                    ivSearch.setImageResource(android.R.drawable.ic_menu_search);
                    ivSearch.setImageTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#94A3B8")));
                    row.addView(ivSearch);

                    // Add text view
                    TextView tv = new TextView(this);
                    tv.setLayoutParams(new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1.0f));
                    tv.setText(name);
                    tv.setTextColor(Color.parseColor("#1E293B"));
                    tv.setTextSize(14);
                    row.addView(tv);

                    // Click listener to set query
                    row.setOnClickListener(v -> {
                        etSearch.setText(name);
                        etSearch.setSelection(name.length()); // Move cursor to end
                        cvSuggestions.setVisibility(View.GONE);
                    });

                    llSuggestionsList.addView(row);
                }
            }
            cursor.close();
        }

        if (count > 0) {
            cvSuggestions.setVisibility(View.VISIBLE);
        } else {
            cvSuggestions.setVisibility(View.GONE);
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PLACE_ORDER && resultCode == RESULT_OK) {
            // Pass the success result back to MainActivity and finish this activity
            setResult(RESULT_OK);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    private void updateBottomNavProfileIcon(com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigation) {
        if (bottomNavigation == null) return;
        android.view.MenuItem profileItem = bottomNavigation.getMenu().findItem(R.id.menu_profile);
        if (profileItem == null) return;

        Cursor cursor = dbHelper.getUserDetails(userId);
        if (cursor != null && cursor.moveToFirst()) {
            int avatarIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_AVATAR);
            if (avatarIdx != -1) {
                String avatarPath = cursor.getString(avatarIdx);
                if (avatarPath != null && !avatarPath.isEmpty()) {
                    java.io.File file = new java.io.File(avatarPath);
                    if (file.exists()) {
                        android.graphics.drawable.Drawable circularDrawable = getCircularDrawable(avatarPath);
                        if (circularDrawable != null) {
                            profileItem.setIcon(circularDrawable);
                            profileItem.setIconTintList(null); // Stop tinting for custom photo icon
                            clearBottomNavIconTint(bottomNavigation, R.id.menu_profile); // Force clear active tint on view
                            cursor.close();
                            return;
                        }
                    }
                }
            }
            cursor.close();
        }

        // Fallback to default silhouette
        profileItem.setIcon(R.drawable.ic_account);
        profileItem.setIconTintList(bottomNavigation.getItemIconTintList()); // Restore default item tint
        restoreBottomNavIconTint(bottomNavigation, R.id.menu_profile);
    }

    private void clearBottomNavIconTint(com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigation, int menuItemId) {
        if (bottomNavigation == null) return;
        bottomNavigation.post(() -> {
            android.view.View menuView = bottomNavigation.findViewById(menuItemId);
            if (menuView != null) {
                android.widget.ImageView iconView = menuView.findViewById(com.google.android.material.R.id.navigation_bar_item_icon_view);
                if (iconView != null) {
                    iconView.setImageTintList(null);
                }
            }
        });
    }

    private void restoreBottomNavIconTint(com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigation, int menuItemId) {
        if (bottomNavigation == null) return;
        bottomNavigation.post(() -> {
            android.view.View menuView = bottomNavigation.findViewById(menuItemId);
            if (menuView != null) {
                android.widget.ImageView iconView = menuView.findViewById(com.google.android.material.R.id.navigation_bar_item_icon_view);
                if (iconView != null) {
                    iconView.setImageTintList(bottomNavigation.getItemIconTintList());
                }
            }
        });
    }

    private android.graphics.drawable.Drawable getCircularDrawable(String imagePath) {
        try {
            android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeFile(imagePath);
            if (bitmap == null) return null;

            int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
            android.graphics.Bitmap square = android.graphics.Bitmap.createBitmap(bitmap,
                    (bitmap.getWidth() - size) / 2,
                    (bitmap.getHeight() - size) / 2,
                    size, size);

            android.graphics.Bitmap output = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(output);

            android.graphics.Paint paint = new android.graphics.Paint();
            paint.setAntiAlias(true);

            canvas.drawARGB(0, 0, 0, 0);
            paint.setColor(android.graphics.Color.WHITE);
            canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);

            paint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(square, 0, 0, paint);

            return new android.graphics.drawable.BitmapDrawable(getResources(), output);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
