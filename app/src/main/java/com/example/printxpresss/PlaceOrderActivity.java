package com.example.printxpresss;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class PlaceOrderActivity extends AppCompatActivity {

    private TextView tvProductName, tvProductDesc, tvBasePrice, tvTotalPrice, tvUploadStatus;
    private AutoCompleteTextView actSpecs;
    private TextInputEditText etQty, etInstructions, etDeliveryAddress;
    private TextInputLayout tilDeliveryAddress;
    private com.google.android.material.card.MaterialCardView cvFulfillmentPickup, cvFulfillmentDelivery;
    private String deliveryOption = "Store Pickup";
    private Button btnSubmitOrder;
    private View cvUploadFile;

    private DatabaseHelper dbHelper;
    private long userId;
    private String productName;
    private double basePrice = 0.0;
    private String uploadedFilePath = "";
    private static final int PICK_FILE_REQUEST = 2002;
    private TextInputEditText etPromoCode;
    private Button btnApplyPromo;
    private double discountValue = 0.0;
    private String discountType = "";
    private String appliedPromoCode = "";

    // Scheduling UI variables
    private TextView tvScheduleTitle, tvScheduleValue;
    private View cvScheduleTime;
    private Button btnPickSchedule;
    private String selectedScheduleDateTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_place_order);

        dbHelper = new DatabaseHelper(this);

        // Adjust layout insets to handle system bars AND keyboard dynamically
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, Math.max(systemBars.bottom, ime.bottom));
            return insets;
        });

        // Setup Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Extract Intent Data
        Intent intent = getIntent();
        userId = intent.getLongExtra("USER_ID", -1);
        productName = intent.getStringExtra("PRODUCT_NAME");
        String productDesc = intent.getStringExtra("PRODUCT_DESC");
        basePrice = intent.getDoubleExtra("PRODUCT_PRICE", 0.0);
        String specsString = intent.getStringExtra("PRODUCT_SPECS");

        // Initialize UI elements
        tvProductName = findViewById(R.id.tv_order_product_name);
        tvProductDesc = findViewById(R.id.tv_order_product_desc);
        tvBasePrice = findViewById(R.id.tv_order_product_base_price);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        tvUploadStatus = findViewById(R.id.tv_upload_status);
        actSpecs = findViewById(R.id.act_order_specs);
        etQty = findViewById(R.id.et_order_qty);
        etInstructions = findViewById(R.id.et_order_instructions);
        etDeliveryAddress = findViewById(R.id.et_delivery_address);
        tilDeliveryAddress = findViewById(R.id.til_delivery_address);

        // Pre-populate shipping address from user profile details
        android.database.Cursor userCursor = dbHelper.getUserDetails(userId);
        if (userCursor != null && userCursor.moveToFirst()) {
            int addrIdx = userCursor.getColumnIndex(DatabaseHelper.COLUMN_USER_ADDRESS);
            if (addrIdx != -1) {
                String profileAddr = userCursor.getString(addrIdx);
                if (profileAddr != null && !profileAddr.trim().isEmpty()) {
                    etDeliveryAddress.setText(profileAddr);
                }
            }
            userCursor.close();
        }

        cvFulfillmentPickup = findViewById(R.id.cv_fulfillment_pickup);
        cvFulfillmentDelivery = findViewById(R.id.cv_fulfillment_delivery);
        cvUploadFile = findViewById(R.id.cv_upload_file);
        btnSubmitOrder = findViewById(R.id.btn_submit_order);
        etPromoCode = findViewById(R.id.et_promo_code);
        btnApplyPromo = findViewById(R.id.btn_apply_promo);

        // Bind Scheduling views
        tvScheduleTitle = findViewById(R.id.tv_schedule_title);
        tvScheduleValue = findViewById(R.id.tv_schedule_value);
        cvScheduleTime = findViewById(R.id.cv_schedule_time);
        btnPickSchedule = findViewById(R.id.btn_pick_schedule);

        // Default schedule: tomorrow at 12:00 PM
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1);
        cal.set(java.util.Calendar.HOUR_OF_DAY, 12);
        cal.set(java.util.Calendar.MINUTE, 0);
        selectedScheduleDateTime = android.text.format.DateFormat.format("yyyy-MM-dd HH:mm", cal.getTime()).toString();
        tvScheduleValue.setText(selectedScheduleDateTime);

        // Set Date/Time Picker Dialog listener
        View.OnClickListener pickScheduleListener = v -> {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            new android.app.DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                calendar.set(java.util.Calendar.YEAR, year);
                calendar.set(java.util.Calendar.MONTH, month);
                calendar.set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth);

                new android.app.TimePickerDialog(this, (view1, hourOfDay, minute) -> {
                    calendar.set(java.util.Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(java.util.Calendar.MINUTE, minute);

                    selectedScheduleDateTime = android.text.format.DateFormat.format("yyyy-MM-dd HH:mm", calendar.getTime()).toString();
                    tvScheduleValue.setText(selectedScheduleDateTime);
                }, 12, 0, true).show();
            }, calendar.get(java.util.Calendar.YEAR), calendar.get(java.util.Calendar.MONTH), calendar.get(java.util.Calendar.DAY_OF_MONTH) + 1).show();
        };

        cvScheduleTime.setOnClickListener(pickScheduleListener);
        btnPickSchedule.setOnClickListener(pickScheduleListener);

        // Product Selection Dropdown setup
        View tilSelectProduct = findViewById(R.id.til_select_product);
        AutoCompleteTextView actSelectProduct = findViewById(R.id.act_select_product);

        boolean isQuickOrder = intent.getBooleanExtra("IS_QUICK_ORDER", false);
        if (isQuickOrder) {
            tilSelectProduct.setVisibility(View.VISIBLE);
            
            // Load products from DB
            java.util.List<ProductItem> productList = new java.util.ArrayList<>();
            android.database.Cursor productCursor = dbHelper.getAllProducts();
            if (productCursor != null) {
                int nameIdx = productCursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_NAME);
                int descIdx = productCursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_DESC);
                int priceIdx = productCursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_PRICE);
                int specsIdx = productCursor.getColumnIndex(DatabaseHelper.COLUMN_PRODUCT_SPECS);
                
                while (productCursor.moveToNext()) {
                    String name = nameIdx != -1 ? productCursor.getString(nameIdx) : "";
                    String desc = descIdx != -1 ? productCursor.getString(descIdx) : "";
                    double price = priceIdx != -1 ? productCursor.getDouble(priceIdx) : 0.0;
                    String specs = specsIdx != -1 ? productCursor.getString(specsIdx) : "";
                    productList.add(new ProductItem(name, desc, price, specs));
                }
                productCursor.close();
            }

            if (!productList.isEmpty()) {
                String[] productNames = new String[productList.size()];
                for (int i = 0; i < productList.size(); i++) {
                    productNames[i] = productList.get(i).name;
                }
                
                ArrayAdapter<String> productAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, productNames);
                actSelectProduct.setAdapter(productAdapter);
                
                // Select first product by default
                ProductItem defaultProduct = productList.get(0);
                productName = defaultProduct.name;
                basePrice = defaultProduct.price;
                tvProductName.setText(defaultProduct.name);
                tvProductDesc.setText(defaultProduct.desc);
                tvBasePrice.setText(String.format("Base Price: LKR %.2f each", defaultProduct.price));
                actSelectProduct.setText(defaultProduct.name, false);
                populateSpecs(defaultProduct.specs);
                updatePriceDisplay(10);
                
                // Dropdown click listener
                actSelectProduct.setOnItemClickListener((parent, view, position, id) -> {
                    String selectedName = (String) parent.getItemAtPosition(position);
                    for (ProductItem item : productList) {
                        if (item.name.equals(selectedName)) {
                            productName = item.name;
                            basePrice = item.price;
                            tvProductName.setText(item.name);
                            tvProductDesc.setText(item.desc);
                            tvBasePrice.setText(String.format("Base Price: LKR %.2f each", item.price));
                            populateSpecs(item.specs);
                            
                            // Update price based on current qty input
                            String qtyStr = etQty.getText().toString().trim();
                            int qty = 10;
                            if (!TextUtils.isEmpty(qtyStr)) {
                                try {
                                    qty = Integer.parseInt(qtyStr);
                                } catch (NumberFormatException ignored) {}
                            }
                            updatePriceDisplay(qty);
                            break;
                        }
                    }
                });
            }
        } else {
            // Set Product Data from Intent
            tvProductName.setText(productName);
            tvProductDesc.setText(productDesc);
            tvBasePrice.setText(String.format("Base Price: LKR %.2f each", basePrice));
            populateSpecs(specsString);
            updatePriceDisplay(10); // default qty is 10
        }

        // Qty Text Change Listener for live pricing
        etQty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String qtyStr = s.toString().trim();
                if (!TextUtils.isEmpty(qtyStr)) {
                    try {
                        int qty = Integer.parseInt(qtyStr);
                        updatePriceDisplay(qty);
                    } catch (NumberFormatException e) {
                        tvTotalPrice.setText("LKR 0.00");
                    }
                } else {
                    tvTotalPrice.setText("LKR 0.00");
                }
            }
        });

        // Real upload click
        cvUploadFile.setOnClickListener(v -> {
            Intent fileIntent = new Intent(Intent.ACTION_GET_CONTENT);
            fileIntent.setType("*/*");
            fileIntent.addCategory(Intent.CATEGORY_OPENABLE);
            try {
                startActivityForResult(Intent.createChooser(fileIntent, "Select Print Design Artwork"), PICK_FILE_REQUEST);
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(this, "Please install a File Manager.", Toast.LENGTH_SHORT).show();
            }
        });

        // Fulfillment options listener (Segmented Card Selectors)
        cvFulfillmentPickup.setOnClickListener(v -> {
            deliveryOption = "Store Pickup";
            tilDeliveryAddress.setVisibility(View.GONE);
            tvScheduleTitle.setText("Preferred Pickup Date & Time");
            
            // Highlight Pickup
            cvFulfillmentPickup.setStrokeColor(getResources().getColor(R.color.premium_primary));
            cvFulfillmentPickup.setStrokeWidth((int) (2 * getResources().getDisplayMetrics().density));
            cvFulfillmentPickup.setCardBackgroundColor(android.graphics.Color.parseColor("#0D00ADEF"));
            ((android.widget.ImageView) findViewById(R.id.iv_fulfillment_pickup_icon)).setColorFilter(getResources().getColor(R.color.premium_primary));
            ((android.widget.TextView) findViewById(R.id.tv_fulfillment_pickup_title)).setTextColor(getResources().getColor(R.color.premium_primary));

            // Reset Delivery
            cvFulfillmentDelivery.setStrokeColor(getResources().getColor(R.color.premium_stroke));
            cvFulfillmentDelivery.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
            cvFulfillmentDelivery.setCardBackgroundColor(getResources().getColor(R.color.white));
            ((android.widget.ImageView) findViewById(R.id.iv_fulfillment_delivery_icon)).setColorFilter(getResources().getColor(R.color.text_secondary));
            ((android.widget.TextView) findViewById(R.id.tv_fulfillment_delivery_title)).setTextColor(getResources().getColor(R.color.text_secondary));
        });

        cvFulfillmentDelivery.setOnClickListener(v -> {
            deliveryOption = "Home Delivery";
            tilDeliveryAddress.setVisibility(View.VISIBLE);
            tvScheduleTitle.setText("Preferred Delivery Date & Time");

            // Highlight Delivery
            cvFulfillmentDelivery.setStrokeColor(getResources().getColor(R.color.premium_primary));
            cvFulfillmentDelivery.setStrokeWidth((int) (2 * getResources().getDisplayMetrics().density));
            cvFulfillmentDelivery.setCardBackgroundColor(android.graphics.Color.parseColor("#0D00ADEF"));
            ((android.widget.ImageView) findViewById(R.id.iv_fulfillment_delivery_icon)).setColorFilter(getResources().getColor(R.color.premium_primary));
            ((android.widget.TextView) findViewById(R.id.tv_fulfillment_delivery_title)).setTextColor(getResources().getColor(R.color.premium_primary));

            // Reset Pickup
            cvFulfillmentPickup.setStrokeColor(getResources().getColor(R.color.premium_stroke));
            cvFulfillmentPickup.setStrokeWidth((int) (1 * getResources().getDisplayMetrics().density));
            cvFulfillmentPickup.setCardBackgroundColor(getResources().getColor(R.color.white));
            ((android.widget.ImageView) findViewById(R.id.iv_fulfillment_pickup_icon)).setColorFilter(getResources().getColor(R.color.text_secondary));
            ((android.widget.TextView) findViewById(R.id.tv_fulfillment_pickup_title)).setTextColor(getResources().getColor(R.color.text_secondary));
        });

        // Apply Promo listener
        btnApplyPromo.setOnClickListener(v -> {
            String codeInput = etPromoCode.getText().toString().trim();
            if (TextUtils.isEmpty(codeInput)) {
                Toast.makeText(this, "Please enter a coupon code", Toast.LENGTH_SHORT).show();
                return;
            }

            android.database.Cursor promoCursor = dbHelper.getPromoDetails(codeInput);
            if (promoCursor != null && promoCursor.moveToFirst()) {
                int discountIdx = promoCursor.getColumnIndex(DatabaseHelper.COLUMN_PROMO_DISCOUNT);
                int codeIdx = promoCursor.getColumnIndex(DatabaseHelper.COLUMN_PROMO_CODE);
                
                String discountStr = discountIdx != -1 ? promoCursor.getString(discountIdx) : "";
                String dbCode = codeIdx != -1 ? promoCursor.getString(codeIdx) : "";
                
                appliedPromoCode = dbCode;
                
                // Parse discount details
                if (discountStr.contains("%")) {
                    discountType = "PERCENT";
                    try {
                        discountValue = Double.parseDouble(discountStr.replaceAll("[^0-9.]", ""));
                    } catch (NumberFormatException e) {
                        discountValue = 15.0;
                    }
                } else if (discountStr.contains("LKR")) {
                    discountType = "FIXED";
                    try {
                        discountValue = Double.parseDouble(discountStr.replaceAll("[^0-9.]", ""));
                    } catch (NumberFormatException e) {
                        discountValue = 200.0;
                    }
                } else {
                    discountType = "FREEBIE";
                    discountValue = 0.0;
                }
                
                promoCursor.close();
                
                Toast.makeText(this, "Coupon applied: " + discountStr, Toast.LENGTH_SHORT).show();
                
                // Recalculate price
                String qtyStr = etQty.getText().toString().trim();
                int qty = 10;
                if (!TextUtils.isEmpty(qtyStr)) {
                    try {
                        qty = Integer.parseInt(qtyStr);
                    } catch (NumberFormatException ignored) {}
                }
                updatePriceDisplay(qty);
            } else {
                if (promoCursor != null) {
                    promoCursor.close();
                }
                Toast.makeText(this, "Invalid coupon code", Toast.LENGTH_SHORT).show();
            }
        });

        // Submit Button
        btnSubmitOrder.setOnClickListener(v -> placePrintOrder());
    }

    private void updatePriceDisplay(int qty) {
        double baseTotal = basePrice * qty;
        double discountAmount = 0.0;
        if (discountType.equals("PERCENT")) {
            discountAmount = baseTotal * (discountValue / 100.0);
        } else if (discountType.equals("FIXED")) {
            discountAmount = discountValue;
        }
        
        double finalTotal = Math.max(0.0, baseTotal - discountAmount);
        
        if (discountAmount > 0.0) {
            tvTotalPrice.setText(String.format("LKR %.2f (applied %s)", finalTotal, appliedPromoCode));
        } else {
            tvTotalPrice.setText(String.format("LKR %.2f", finalTotal));
        }
    }

    private void placePrintOrder() {
        String specs = actSpecs.getText().toString().trim();
        String qtyStr = etQty.getText().toString().trim();
        String instructions = etInstructions.getText().toString().trim();
        String deliveryAddress = etDeliveryAddress.getText().toString().trim();

        int qty = 0;
        try {
            qty = Integer.parseInt(qtyStr);
        } catch (NumberFormatException ignored) {}

        if (TextUtils.isEmpty(specs)) {
            Toast.makeText(this, "Please select specifications option", Toast.LENGTH_SHORT).show();
            return;
        }

        if (qty <= 0) {
            etQty.setError("Quantity must be greater than 0");
            return;
        }

        if (deliveryOption.equals("Home Delivery")) {
            if (TextUtils.isEmpty(deliveryAddress)) {
                etDeliveryAddress.setError("Delivery address is required");
                return;
            }
        }

        if (TextUtils.isEmpty(uploadedFilePath)) {
            Toast.makeText(this, "Please upload your print design artwork", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!TextUtils.isEmpty(appliedPromoCode)) {
            if (TextUtils.isEmpty(instructions)) {
                instructions = "[Applied Promo: " + appliedPromoCode + "]";
            } else {
                instructions = instructions + "\n[Applied Promo: " + appliedPromoCode + "]";
            }
        }

        // Insert order record
        boolean success = dbHelper.placeOrder(userId, productName, specs, qty, instructions,
                uploadedFilePath, deliveryOption, deliveryAddress, selectedScheduleDateTime);

        if (success) {
            Toast.makeText(this, "Order Placed Successfully!", Toast.LENGTH_LONG).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void populateSpecs(String specsString) {
        if (!TextUtils.isEmpty(specsString)) {
            String[] specsArray = specsString.split(";");
            String[] options = specsArray[0].split(",");
            for (int i = 0; i < options.length; i++) {
                options[i] = options[i].trim();
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, options);
            actSpecs.setAdapter(adapter);
            if (options.length > 0) {
                actSpecs.setText(options[0], false);
            }
        } else {
            actSpecs.setAdapter(null);
            actSpecs.setText("", false);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @androidx.annotation.Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            android.net.Uri fileUri = data.getData();
            String displayName = getFileName(fileUri);
            uploadedFilePath = fileUri.toString();
            tvUploadStatus.setText(displayName + " (Selected)");
            Toast.makeText(this, "Artwork file attached successfully", Toast.LENGTH_SHORT).show();
        }
    }

    private String getFileName(android.net.Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null);
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIdx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                    if (nameIdx != -1) {
                        result = cursor.getString(nameIdx);
                    }
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private static class ProductItem {
        String name;
        String desc;
        double price;
        String specs;

        ProductItem(String name, String desc, double price, String specs) {
            this.name = name;
            this.desc = desc;
            this.price = price;
            this.specs = specs;
        }
    }
}
