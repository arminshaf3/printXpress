package com.example.printxpresss;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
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

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_PLACE_ORDER = 1001;
    private static final int REQUEST_CODE_PRODUCTS = 1002;
    private static final int REQUEST_CODE_EDIT_PROFILE = 1003;

    private DatabaseHelper dbHelper;
    private long userId = -1;
    private FrameLayout tabContainer;
    private BottomNavigationView bottomNavigation;
    private androidx.drawerlayout.widget.DrawerLayout drawerLayout;
    private com.google.android.material.navigation.NavigationView navigationView;

    // Cache product prices to calculate order totals
    private final Map<String, Double> productPricesMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Adjust padding to handle system bars gracefully
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Database
        dbHelper = new DatabaseHelper(this);

        // Load intent extras
        userId = getIntent().getLongExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "Session error, please log in again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Cache product prices
        loadProductPrices();

        // Bind Views
        tabContainer = findViewById(R.id.tab_container);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        bottomNavigation.setOnApplyWindowInsetsListener(null);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);

        // Setup Navigation Drawer Menu items click actions
        navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_settings) {
                Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            } else if (itemId == R.id.nav_guidance) {
                Intent intent = new Intent(MainActivity.this, GuidanceActivity.class);
                startActivity(intent);
            } else if (itemId == R.id.nav_faq) {
                Intent intent = new Intent(MainActivity.this, FaqActivity.class);
                startActivity(intent);
            }
            drawerLayout.closeDrawer(androidx.core.view.GravityCompat.START);
            return true;
        });

        // Setup Tab switching
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            boolean result = false;
            if (itemId == R.id.menu_home) {
                loadHomeTab();
                result = true;
            } else if (itemId == R.id.menu_products) {
                openCatalogWithQuery("");
                result = false; // Return false so "Products" tab does not stay selected.
            } else if (itemId == R.id.menu_orders) {
                loadOrdersTab();
                result = true;
            } else if (itemId == R.id.menu_offers) {
                loadOffersTab();
                result = true;
            } else if (itemId == R.id.menu_profile) {
                loadProfileTab();
                result = true;
            }
            updateBottomNavProfileIcon();
            return result;
        });

        // Default to Home tab
        bottomNavigation.setSelectedItemId(R.id.menu_home);
        updateBottomNavProfileIcon();
    }

    private void loadProductPrices() {
        productPricesMap.clear();
        Cursor cursor = dbHelper.getAllProducts();
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_NAME);
            int priceIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_PRICE);
            while (cursor.moveToNext()) {
                if (nameIndex != -1 && priceIndex != -1) {
                    productPricesMap.put(cursor.getString(nameIndex), cursor.getDouble(priceIndex));
                }
            }
            cursor.close();
        }
    }

    private void loadHomeTab() {
        android.transition.TransitionManager.beginDelayedTransition(tabContainer);
        tabContainer.removeAllViews();
        View tabView = LayoutInflater.from(this).inflate(R.layout.tab_products, tabContainer, false);
        tabContainer.addView(tabView);

        // Bind Hamburger Menu Toggle Button
        android.widget.ImageView ivMenuToggle = tabView.findViewById(R.id.iv_menu_toggle);
        if (ivMenuToggle != null) {
            ivMenuToggle.setOnClickListener(v -> {
                if (drawerLayout != null) {
                    drawerLayout.openDrawer(androidx.core.view.GravityCompat.START);
                }
            });
        }

        // Quick Order Price tag action
        TextView tvQuickOrderPrice = tabView.findViewById(R.id.tv_quick_order_price);
        if (tvQuickOrderPrice != null) {
            tvQuickOrderPrice.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, PlaceOrderActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("IS_QUICK_ORDER", true);
                startActivityForResult(intent, REQUEST_CODE_PLACE_ORDER);
            });
        }

        // Quick Order Now Button action
        Button btnQuickOrderNow = tabView.findViewById(R.id.btn_quick_order_now);
        if (btnQuickOrderNow != null) {
            btnQuickOrderNow.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, PlaceOrderActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("IS_QUICK_ORDER", true);
                startActivityForResult(intent, REQUEST_CODE_PLACE_ORDER);
            });
        }

        // Claim Offer Button action
        Button btnClaimOffer = tabView.findViewById(R.id.btn_claim_offer);
        if (btnClaimOffer != null) {
            btnClaimOffer.setOnClickListener(v -> {
                bottomNavigation.setSelectedItemId(R.id.menu_offers);
                Toast.makeText(MainActivity.this, "15% Discount Offer applied! Copy your code below.", Toast.LENGTH_LONG).show();
            });
        }



        // Bind Search suggestions views
        View cvSearchSuggestions = tabView.findViewById(R.id.cv_search_suggestions);
        LinearLayout llSuggestionsList = tabView.findViewById(R.id.ll_search_suggestions_list);
        android.widget.ImageView ivClear = tabView.findViewById(R.id.iv_search_clear);

        // Setup Search Input Text Watcher
        android.widget.EditText etSearch = tabView.findViewById(R.id.et_search_products);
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
                }
            });

            // If user presses Search or Go on keyboard
            etSearch.setOnEditorActionListener((v, actionId, event) -> {
                String query = etSearch.getText().toString().trim();
                openCatalogWithQuery(query);
                return true;
            });
        }
    }

    private void openCatalogWithQuery(String query) {
        Intent intent = new Intent(this, ProductsActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("SEARCH_QUERY", query);
        startActivityForResult(intent, REQUEST_CODE_PRODUCTS);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void updateSearchSuggestions(String query, View cvSuggestions, LinearLayout llSuggestionsList, android.widget.EditText etSearch) {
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
                        openCatalogWithQuery(name);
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



    private void loadOrdersTab() {
        android.transition.TransitionManager.beginDelayedTransition(tabContainer);
        tabContainer.removeAllViews();
        View tabView = LayoutInflater.from(this).inflate(R.layout.tab_orders, tabContainer, false);
        tabContainer.addView(tabView);

        TextView tvOrdersEmpty = tabView.findViewById(R.id.tv_orders_empty);
        LinearLayout llOrdersList = tabView.findViewById(R.id.ll_orders_list);
        llOrdersList.removeAllViews();

        Cursor cursor = dbHelper.getUserOrders(userId);
        if (cursor == null || cursor.getCount() == 0) {
            tvOrdersEmpty.setVisibility(View.VISIBLE);
            if (cursor != null) cursor.close();
            return;
        }

        tvOrdersEmpty.setVisibility(View.GONE);

        int idIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
        int nameIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_PRODUCT_NAME);
        int specsIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_SPECS);
        int qtyIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_QTY);
        int dateIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_DATE);
        int deliveryIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_DELIVERY_OPT);
        int statusIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_STATUS);
        int schedIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_SCHEDULED_DATE);
        int fileIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_ORDER_FILE_PATH);

        int totalOrdersCount = cursor.getCount();
        int orderIndex = 0;

        while (cursor.moveToNext()) {
            View cardView = LayoutInflater.from(this).inflate(R.layout.item_order_card, llOrdersList, false);

            TextView tvTitle = cardView.findViewById(R.id.tv_order_title);
            TextView tvQuickDate = cardView.findViewById(R.id.tv_order_quick_date);
            TextView tvStatus = cardView.findViewById(R.id.tv_order_status);
            TextView tvSpecs = cardView.findViewById(R.id.tv_order_specs);
            TextView tvDate = cardView.findViewById(R.id.tv_order_date);
            TextView tvDelivery = cardView.findViewById(R.id.tv_order_delivery);
            TextView tvScheduled = cardView.findViewById(R.id.tv_order_scheduled);
            TextView tvFile = cardView.findViewById(R.id.tv_order_file);
            TextView tvTotalCost = cardView.findViewById(R.id.tv_order_total_cost);
            Button btnCancel = cardView.findViewById(R.id.btn_order_cancel);

            // Collapsible container views
            View llExpanded = cardView.findViewById(R.id.ll_expanded_details);
            View vSeparator = cardView.findViewById(R.id.v_card_separator);
            ImageView ivChevron = cardView.findViewById(R.id.iv_expand_chevron);

            // Stepper widgets
            TextView tvStep1Circle = cardView.findViewById(R.id.tv_step1_circle);
            TextView tvStep2Circle = cardView.findViewById(R.id.tv_step2_circle);
            TextView tvStep3Circle = cardView.findViewById(R.id.tv_step3_circle);
            TextView tvStep4Circle = cardView.findViewById(R.id.tv_step4_circle);

            TextView tvStep1Label = cardView.findViewById(R.id.tv_step1_label);
            TextView tvStep2Label = cardView.findViewById(R.id.tv_step2_label);
            TextView tvStep3Label = cardView.findViewById(R.id.tv_step3_label);
            TextView tvStep4Label = cardView.findViewById(R.id.tv_step4_label);

            View vStepLine1 = cardView.findViewById(R.id.v_step_line1);
            View vStepLine2 = cardView.findViewById(R.id.v_step_line2);
            View vStepLine3 = cardView.findViewById(R.id.v_step_line3);

            long orderId = idIdx != -1 ? cursor.getLong(idIdx) : -1;
            String name = nameIdx != -1 ? cursor.getString(nameIdx) : "";
            String specs = specsIdx != -1 ? cursor.getString(specsIdx) : "";
            int qty = qtyIdx != -1 ? cursor.getInt(qtyIdx) : 0;
            String date = dateIdx != -1 ? cursor.getString(dateIdx) : "";
            String delivery = deliveryIdx != -1 ? cursor.getString(deliveryIdx) : "";
            String status = statusIdx != -1 ? cursor.getString(statusIdx) : "Processing";
            String scheduledDate = schedIdx != -1 ? cursor.getString(schedIdx) : "";
            String filePath = fileIdx != -1 ? cursor.getString(fileIdx) : "";

            // Display sequential order numbers (e.g. Order #1, Order #2, etc.)
            int orderNumber = totalOrdersCount - orderIndex;
            tvTitle.setText("Order #" + orderNumber + " - " + name);
            tvQuickDate.setText("Placed: " + date);

            tvSpecs.setText(String.format("%s; %d copies", specs, qty));
            tvDate.setText(String.format("Order Date: %s", date));
            tvDelivery.setText(String.format("Fulfillment: %s", delivery));
            tvScheduled.setText(String.format("Scheduled: %s", (scheduledDate != null && !scheduledDate.isEmpty()) ? scheduledDate : "Pending"));

            // Parse file name from filePath URI
            String fileName = "artwork.pdf";
            if (filePath != null && !filePath.isEmpty()) {
                android.net.Uri uri = android.net.Uri.parse(filePath);
                String path = uri.getPath();
                if (path != null) {
                    int cut = path.lastIndexOf('/');
                    if (cut != -1) {
                        fileName = path.substring(cut + 1);
                    } else {
                        fileName = path;
                    }
                }
            }
            tvFile.setText("File: " + fileName);

            // Dynamic Step labels based on fulfillment type
            if ("Store Pickup".equalsIgnoreCase(delivery)) {
                tvStep3Label.setText("Ready");
                tvStep4Label.setText("Picked Up");
            } else {
                tvStep3Label.setText("Shipped");
                tvStep4Label.setText("Delivered");
            }

            // Reset all stepper states to default (Inactive)
            tvStep1Circle.setBackgroundResource(R.drawable.circle_inactive);
            tvStep1Circle.setText("1");
            tvStep1Circle.setTextColor(Color.parseColor("#475569"));
            tvStep1Label.setTypeface(null, android.graphics.Typeface.NORMAL);
            tvStep1Label.setTextColor(Color.parseColor("#475569"));

            tvStep2Circle.setBackgroundResource(R.drawable.circle_inactive);
            tvStep2Circle.setText("2");
            tvStep2Circle.setTextColor(Color.parseColor("#475569"));
            tvStep2Label.setTypeface(null, android.graphics.Typeface.NORMAL);
            tvStep2Label.setTextColor(Color.parseColor("#475569"));

            tvStep3Circle.setBackgroundResource(R.drawable.circle_inactive);
            tvStep3Circle.setText("3");
            tvStep3Circle.setTextColor(Color.parseColor("#475569"));
            tvStep3Label.setTypeface(null, android.graphics.Typeface.NORMAL);
            tvStep3Label.setTextColor(Color.parseColor("#475569"));

            tvStep4Circle.setBackgroundResource(R.drawable.circle_inactive);
            tvStep4Circle.setText("4");
            tvStep4Circle.setTextColor(Color.parseColor("#475569"));
            tvStep4Label.setTypeface(null, android.graphics.Typeface.NORMAL);
            tvStep4Label.setTextColor(Color.parseColor("#475569"));

            vStepLine1.setBackgroundColor(Color.parseColor("#CBD5E1"));
            vStepLine2.setBackgroundColor(Color.parseColor("#CBD5E1"));
            vStepLine3.setBackgroundColor(Color.parseColor("#CBD5E1"));

            View vStatusIndicator = cardView.findViewById(R.id.v_status_indicator);

            // Set stepper highlights and actions visibility depending on order status
            if ("Processing".equalsIgnoreCase(status)) {
                tvStatus.setText("Processing");
                tvStatus.setBackgroundColor(Color.parseColor("#E0F2FE")); // soft blue
                tvStatus.setTextColor(Color.parseColor("#0369A1"));
                if (vStatusIndicator != null) {
                    vStatusIndicator.setBackgroundColor(Color.parseColor("#00ADEF")); // Cyan
                }

                // Step 1 Active
                tvStep1Circle.setBackgroundResource(R.drawable.circle_active);
                tvStep1Circle.setText("1");
                tvStep1Circle.setTextColor(Color.WHITE);
                tvStep1Label.setTypeface(null, android.graphics.Typeface.BOLD);
                tvStep1Label.setTextColor(Color.parseColor("#0F172A"));

                btnCancel.setVisibility(View.VISIBLE);
            } else if ("Printing".equalsIgnoreCase(status)) {
                tvStatus.setText("Printing");
                tvStatus.setBackgroundColor(Color.parseColor("#FCE7F3")); // soft pink
                tvStatus.setTextColor(Color.parseColor("#BE185D"));
                if (vStatusIndicator != null) {
                    vStatusIndicator.setBackgroundColor(Color.parseColor("#ED008C")); // Magenta
                }

                // Step 1 Completed
                tvStep1Circle.setBackgroundResource(R.drawable.circle_completed);
                tvStep1Circle.setText("✓");
                tvStep1Circle.setTextColor(Color.WHITE);
                
                vStepLine1.setBackgroundColor(Color.parseColor("#ED008C")); // Magenta line

                // Step 2 Active
                tvStep2Circle.setBackgroundResource(R.drawable.circle_active);
                tvStep2Circle.setText("2");
                tvStep2Circle.setTextColor(Color.WHITE);
                tvStep2Label.setTypeface(null, android.graphics.Typeface.BOLD);
                tvStep2Label.setTextColor(Color.parseColor("#0F172A"));

                // Cancel is no longer allowed after printing begins
                btnCancel.setVisibility(View.GONE);
            } else if ("Ready for Pickup".equalsIgnoreCase(status) || "Ready".equalsIgnoreCase(status) || "Shipped".equalsIgnoreCase(status)) {
                tvStatus.setText("Ready".equalsIgnoreCase(status) ? "Ready" : status);
                tvStatus.setBackgroundColor(Color.parseColor("#FEF9C3")); // soft yellow
                tvStatus.setTextColor(Color.parseColor("#A16207"));
                if (vStatusIndicator != null) {
                    vStatusIndicator.setBackgroundColor(Color.parseColor("#E59E00")); // Dark yellow
                }

                // Step 1 & 2 Completed
                tvStep1Circle.setBackgroundResource(R.drawable.circle_completed);
                tvStep1Circle.setText("✓");
                tvStep1Circle.setTextColor(Color.WHITE);

                vStepLine1.setBackgroundColor(Color.parseColor("#ED008C"));

                tvStep2Circle.setBackgroundResource(R.drawable.circle_completed);
                tvStep2Circle.setText("✓");
                tvStep2Circle.setTextColor(Color.WHITE);

                vStepLine2.setBackgroundColor(Color.parseColor("#ED008C"));

                // Step 3 Active
                tvStep3Circle.setBackgroundResource(R.drawable.circle_active);
                tvStep3Circle.setText("3");
                tvStep3Circle.setTextColor(Color.WHITE);
                tvStep3Label.setTypeface(null, android.graphics.Typeface.BOLD);
                tvStep3Label.setTextColor(Color.parseColor("#0F172A"));

                btnCancel.setVisibility(View.GONE);
            } else if ("Completed".equalsIgnoreCase(status)) {
                tvStatus.setText("Completed");
                tvStatus.setBackgroundColor(Color.parseColor("#DCFCE7")); // soft green
                tvStatus.setTextColor(Color.parseColor("#15803D"));
                if (vStatusIndicator != null) {
                    vStatusIndicator.setBackgroundColor(Color.parseColor("#15803D"));
                }

                // All steps Completed
                tvStep1Circle.setBackgroundResource(R.drawable.circle_completed);
                tvStep1Circle.setText("✓");
                tvStep1Circle.setTextColor(Color.WHITE);

                vStepLine1.setBackgroundColor(Color.parseColor("#ED008C"));

                tvStep2Circle.setBackgroundResource(R.drawable.circle_completed);
                tvStep2Circle.setText("✓");
                tvStep2Circle.setTextColor(Color.WHITE);

                vStepLine2.setBackgroundColor(Color.parseColor("#ED008C"));

                tvStep3Circle.setBackgroundResource(R.drawable.circle_completed);
                tvStep3Circle.setText("✓");
                tvStep3Circle.setTextColor(Color.WHITE);

                vStepLine3.setBackgroundColor(Color.parseColor("#ED008C"));

                tvStep4Circle.setBackgroundResource(R.drawable.circle_completed);
                tvStep4Circle.setText("✓");
                tvStep4Circle.setTextColor(Color.WHITE);
                tvStep4Label.setTypeface(null, android.graphics.Typeface.BOLD);
                tvStep4Label.setTextColor(Color.parseColor("#0F172A"));

                btnCancel.setVisibility(View.GONE);
            }

            // Calculate Order Total Cost
            double basePrice = productPricesMap.containsKey(name) ? productPricesMap.get(name) : 0.0;
            tvTotalCost.setText(String.format("LKR %.2f", basePrice * qty));

            // Expand/Collapse click listener on the card view
            if (llExpanded != null && vSeparator != null && ivChevron != null) {
                cardView.setOnClickListener(v -> {
                    if (llExpanded.getVisibility() == View.GONE) {
                        llExpanded.setVisibility(View.VISIBLE);
                        vSeparator.setVisibility(View.VISIBLE);
                        ivChevron.animate().rotation(270).setDuration(200).start(); // points up
                    } else {
                        llExpanded.setVisibility(View.GONE);
                        vSeparator.setVisibility(View.GONE);
                        ivChevron.animate().rotation(90).setDuration(200).start(); // points down
                    }
                });
            }

            // Cancel Button listener
            btnCancel.setOnClickListener(v -> {
                View dialogView = LayoutInflater.from(MainActivity.this).inflate(R.layout.dialog_confirm_cancel, null);
                androidx.appcompat.app.AlertDialog alertDialog = new MaterialAlertDialogBuilder(MainActivity.this)
                        .setView(dialogView)
                        .create();

                if (alertDialog.getWindow() != null) {
                    alertDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
                }

                Button btnKeep = dialogView.findViewById(R.id.btn_dialog_cancel_keep);
                Button btnConfirm = dialogView.findViewById(R.id.btn_dialog_cancel_confirm);

                btnKeep.setOnClickListener(v1 -> alertDialog.dismiss());
                btnConfirm.setOnClickListener(v1 -> {
                    alertDialog.dismiss();
                    boolean cancelled = dbHelper.cancelOrder(orderId);
                    if (cancelled) {
                        Toast.makeText(MainActivity.this, "Order cancelled successfully.", Toast.LENGTH_SHORT).show();
                        loadOrdersTab();
                    } else {
                        Toast.makeText(MainActivity.this, "Failed to cancel order.", Toast.LENGTH_SHORT).show();
                    }
                });

                alertDialog.show();
            });

            llOrdersList.addView(cardView);
            orderIndex++;
        }
        cursor.close();
    }

    private void loadOffersTab() {
        android.transition.TransitionManager.beginDelayedTransition(tabContainer);
        tabContainer.removeAllViews();
        View tabView = LayoutInflater.from(this).inflate(R.layout.tab_offers, tabContainer, false);
        tabContainer.addView(tabView);

        LinearLayout llOffersList = tabView.findViewById(R.id.ll_offers_list);
        llOffersList.removeAllViews();

        Cursor cursor = dbHelper.getAllPromotions();
        if (cursor != null) {
            int titleIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PROMO_TITLE);
            int descIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PROMO_DESC);
            int discountIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PROMO_DISCOUNT);
            int codeIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_PROMO_CODE);

            while (cursor.moveToNext()) {
                View cardView = LayoutInflater.from(this).inflate(R.layout.item_offer_card, llOffersList, false);

                TextView tvTitle = cardView.findViewById(R.id.tv_offer_title);
                TextView tvDiscount = cardView.findViewById(R.id.tv_offer_discount);
                TextView tvDesc = cardView.findViewById(R.id.tv_offer_desc);
                TextView tvCode = cardView.findViewById(R.id.tv_offer_code);
                View btnCopyCode = cardView.findViewById(R.id.btn_copy_code);

                String title = titleIdx != -1 ? cursor.getString(titleIdx) : "";
                String discount = discountIdx != -1 ? cursor.getString(discountIdx) : "";
                String desc = descIdx != -1 ? cursor.getString(descIdx) : "";
                final String promoCode = (codeIdx != -1) ? cursor.getString(codeIdx) : "";

                tvTitle.setText(title);
                tvDiscount.setText(discount);
                tvDesc.setText(desc);
                if (tvCode != null) {
                    tvCode.setText(promoCode);
                }

                if (btnCopyCode != null) {
                    btnCopyCode.setOnClickListener(v -> {
                        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                        android.content.ClipData clip = android.content.ClipData.newPlainText("Promo Code", promoCode);
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(MainActivity.this, "Promo Code " + promoCode + " copied to clipboard!", Toast.LENGTH_SHORT).show();
                    });
                }

                llOffersList.addView(cardView);
            }
            cursor.close();
        }
    }



    private void loadProfileTab() {
        android.transition.TransitionManager.beginDelayedTransition(tabContainer);
        tabContainer.removeAllViews();
        View tabView = LayoutInflater.from(this).inflate(R.layout.tab_profile, tabContainer, false);
        tabContainer.addView(tabView);

        TextView tvName = tabView.findViewById(R.id.tv_profile_name);
        TextView tvProfileSubtitle = tabView.findViewById(R.id.tv_profile_subtitle);
        ImageView ivProfileAvatar = tabView.findViewById(R.id.iv_profile_avatar);

        // Load Name and Avatar in Profile Header
        Cursor cursor = dbHelper.getUserDetails(userId);
        if (cursor != null && cursor.moveToFirst()) {
            int nameIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_NAME);
            int avatarIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_USER_AVATAR);
            
            tvName.setText(nameIdx != -1 ? cursor.getString(nameIdx) : "Customer");
            
            if (ivProfileAvatar != null && avatarIdx != -1) {
                String avatarPath = cursor.getString(avatarIdx);
                ivProfileAvatar.setImageURI(null);
                ivProfileAvatar.setImageDrawable(null);
                if (avatarPath != null && !avatarPath.isEmpty()) {
                    java.io.File file = new java.io.File(avatarPath);
                    if (file.exists()) {
                        ivProfileAvatar.setImageURI(android.net.Uri.fromFile(file));
                        ivProfileAvatar.setImageTintList(null); // Clear tint for photo
                        ivProfileAvatar.setPadding(0, 0, 0, 0); // Remove padding to fit circle
                    } else {
                        ivProfileAvatar.setImageResource(R.drawable.ic_person);
                        ivProfileAvatar.setImageTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#ED008C")));
                        int paddingPx = (int) (12 * getResources().getDisplayMetrics().density);
                        ivProfileAvatar.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
                    }
                } else {
                    ivProfileAvatar.setImageResource(R.drawable.ic_person);
                    ivProfileAvatar.setImageTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#ED008C")));
                    int paddingPx = (int) (12 * getResources().getDisplayMetrics().density);
                    ivProfileAvatar.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
                }
            }
            cursor.close();
        }

        // Account Information click (opens EditProfileActivity)
        View.OnClickListener accountDetailsListener = v -> {
            Intent intent = new Intent(MainActivity.this, EditProfileActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivityForResult(intent, REQUEST_CODE_EDIT_PROFILE);
        };

        View cvMenuAccount = tabView.findViewById(R.id.cv_menu_account);
        if (cvMenuAccount != null) {
            cvMenuAccount.setOnClickListener(accountDetailsListener);
        }
        if (tvProfileSubtitle != null) {
            tvProfileSubtitle.setOnClickListener(accountDetailsListener);
        }

        View cvAvatar = tabView.findViewById(R.id.cv_avatar_container);
        if (cvAvatar != null) {
            cvAvatar.setOnClickListener(accountDetailsListener);
        }


        // Password click (opens ChangePasswordActivity)
        View cvMenuPassword = tabView.findViewById(R.id.cv_menu_password);
        if (cvMenuPassword != null) {
            cvMenuPassword.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ChangePasswordActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }

        // Settings click
        View cvMenuSettings = tabView.findViewById(R.id.cv_menu_settings);
        if (cvMenuSettings != null) {
            cvMenuSettings.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            });
        }

        // Help & Support click (opens Faq list)
        View cvMenuHelp = tabView.findViewById(R.id.cv_menu_help);
        if (cvMenuHelp != null) {
            cvMenuHelp.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, FaqActivity.class);
                startActivity(intent);
            });
        }

        // Logout Menu Option click
        View cvMenuLogout = tabView.findViewById(R.id.cv_menu_logout);
        if (cvMenuLogout != null) {
            cvMenuLogout.setOnClickListener(v -> {
                Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PLACE_ORDER && resultCode == RESULT_OK) {
            // Switch to Orders tab on successful placement
            bottomNavigation.setSelectedItemId(R.id.menu_orders);
        } else if (requestCode == REQUEST_CODE_PRODUCTS && resultCode == RESULT_OK) {
            if (data != null && data.hasExtra("NAVIGATE_TAB_ID")) {
                int tabId = data.getIntExtra("NAVIGATE_TAB_ID", R.id.menu_home);
                bottomNavigation.setSelectedItemId(tabId);
            } else {
                // Switch to Orders tab if order was successfully placed from the separate catalog activity
                bottomNavigation.setSelectedItemId(R.id.menu_orders);
            }
        } else if (requestCode == REQUEST_CODE_EDIT_PROFILE && resultCode == RESULT_OK) {
            // Refresh Profile tab details
            loadProfileTab();
            updateBottomNavProfileIcon();
        }
    }

    private void updateBottomNavProfileIcon() {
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
                            clearBottomNavIconTint(R.id.menu_profile); // Force clear active tint on view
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
        restoreBottomNavIconTint(R.id.menu_profile);
    }

    private void clearBottomNavIconTint(int menuItemId) {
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

    private void restoreBottomNavIconTint(int menuItemId) {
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
