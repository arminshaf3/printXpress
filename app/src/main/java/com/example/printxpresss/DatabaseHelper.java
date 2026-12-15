package com.example.printxpresss;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PrintXpress.db";
    private static final int DATABASE_VERSION = 5;

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_ORDERS = "orders";
    public static final String TABLE_PROMOTIONS = "promotions";

    // Common columns
    public static final String COLUMN_ID = "id";

    // USERS Table columns
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PHONE = "phone";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_ADDRESS = "address";
    public static final String COLUMN_USER_AVATAR = "avatar_uri";

    // PRODUCTS Table columns
    public static final String COLUMN_PRODUCT_NAME = "name";
    public static final String COLUMN_PRODUCT_CATEGORY = "category";
    public static final String COLUMN_PRODUCT_PRICE = "price";
    public static final String COLUMN_PRODUCT_DESC = "description";
    public static final String COLUMN_PRODUCT_SPECS = "specs";

    // ORDERS Table columns
    public static final String COLUMN_ORDER_USER_ID = "user_id";
    public static final String COLUMN_ORDER_PRODUCT_NAME = "product_name";
    public static final String COLUMN_ORDER_SPECS = "specs";
    public static final String COLUMN_ORDER_QTY = "quantity";
    public static final String COLUMN_ORDER_TEXT = "custom_text";
    public static final String COLUMN_ORDER_FILE_PATH = "file_path";
    public static final String COLUMN_ORDER_DELIVERY_OPT = "delivery_option";
    public static final String COLUMN_ORDER_DELIVERY_ADDR = "delivery_address";
    public static final String COLUMN_ORDER_STATUS = "status";
    public static final String COLUMN_ORDER_DATE = "order_date";
    public static final String COLUMN_ORDER_SCHEDULED_DATE = "scheduled_date";

    // PROMOTIONS Table columns
    public static final String COLUMN_PROMO_TITLE = "title";
    public static final String COLUMN_PROMO_DESC = "description";
    public static final String COLUMN_PROMO_DISCOUNT = "discount";
    public static final String COLUMN_PROMO_CODE = "code";

    // Table Create Statements
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_USER_NAME + " TEXT, "
            + COLUMN_USER_EMAIL + " TEXT UNIQUE, "
            + COLUMN_USER_PHONE + " TEXT UNIQUE, "
            + COLUMN_USER_PASSWORD + " TEXT, "
            + COLUMN_USER_ADDRESS + " TEXT, "
            + COLUMN_USER_AVATAR + " TEXT"
            + ")";

    private static final String CREATE_TABLE_PRODUCTS = "CREATE TABLE " + TABLE_PRODUCTS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_PRODUCT_NAME + " TEXT, "
            + COLUMN_PRODUCT_CATEGORY + " TEXT, "
            + COLUMN_PRODUCT_PRICE + " REAL, "
            + COLUMN_PRODUCT_DESC + " TEXT, "
            + COLUMN_PRODUCT_SPECS + " TEXT"
            + ")";

    private static final String CREATE_TABLE_ORDERS = "CREATE TABLE " + TABLE_ORDERS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_ORDER_USER_ID + " INTEGER, "
            + COLUMN_ORDER_PRODUCT_NAME + " TEXT, "
            + COLUMN_ORDER_SPECS + " TEXT, "
            + COLUMN_ORDER_QTY + " INTEGER, "
            + COLUMN_ORDER_TEXT + " TEXT, "
            + COLUMN_ORDER_FILE_PATH + " TEXT, "
            + COLUMN_ORDER_DELIVERY_OPT + " TEXT, "
            + COLUMN_ORDER_DELIVERY_ADDR + " TEXT, "
            + COLUMN_ORDER_STATUS + " TEXT, "
            + COLUMN_ORDER_DATE + " TEXT, "
            + COLUMN_ORDER_SCHEDULED_DATE + " TEXT"
            + ")";

    private static final String CREATE_TABLE_PROMOTIONS = "CREATE TABLE " + TABLE_PROMOTIONS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_PROMO_TITLE + " TEXT, "
            + COLUMN_PROMO_DESC + " TEXT, "
            + COLUMN_PROMO_DISCOUNT + " TEXT, "
            + COLUMN_PROMO_CODE + " TEXT"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create tables
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PRODUCTS);
        db.execSQL(CREATE_TABLE_ORDERS);
        db.execSQL(CREATE_TABLE_PROMOTIONS);

        // Pre-populate Print Products
        prepopulateProducts(db);

        // Pre-populate Active Promotions
        prepopulatePromotions(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop existing tables on version upgrade
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROMOTIONS);
        onCreate(db);
    }

    private void prepopulateProducts(SQLiteDatabase db) {
        insertProduct(db, "Business Cards", "Stationery", 15.00, "Premium matte/gloss finish cards", "Matte, Gloss; Standard, Rounded");
        insertProduct(db, "Posters", "Large Format", 450.00, "Vibrant large format prints", "A4, A3, A2, A1, A0; Matte, Glossy");
        insertProduct(db, "Flyers & Brochures", "Marketing", 25.00, "Double-sided promotional flyers", "120gsm, 150gsm, 250gsm; A5, A4");
        insertProduct(db, "Stickers", "Marketing", 8.00, "Custom contour cut indoor/outdoor stickers", "Die-Cut, Sheet; Gloss, Transparent");
        insertProduct(db, "Custom T-Shirts", "Merchandise", 1800.00, "100% cotton custom screen prints", "S, M, L, XL, XXL; Cotton; Black, White");
        insertProduct(db, "Custom Mugs", "Merchandise", 950.00, "Ceramic custom printed coffee mugs", "Standard Ceramic, Magic Mug; White, Black");
    }

    private void prepopulatePromotions(SQLiteDatabase db) {
        insertPromo(db, "Avurudu Bulk Print Offer", "Save 15% on bulk business card and flyer printing (above 100 copies)", "15% OFF", "BULK15");
        insertPromo(db, "First Order Discount", "Get LKR 200 off your first print order. Use coupon code: FIRSTPRINT", "LKR 200 OFF", "FIRSTPRINT");
        insertPromo(db, "Merchandise Bundle", "Get a free custom sticker set with every T-shirt + Mug order combo", "FREE STICKERS", "MERCHBUNDLE");
    }

    private void insertProduct(SQLiteDatabase db, String name, String category, double price, String desc, String specs) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_NAME, name);
        values.put(COLUMN_PRODUCT_CATEGORY, category);
        values.put(COLUMN_PRODUCT_PRICE, price);
        values.put(COLUMN_PRODUCT_DESC, desc);
        values.put(COLUMN_PRODUCT_SPECS, specs);
        db.insert(TABLE_PRODUCTS, null, values);
    }

    private void insertPromo(SQLiteDatabase db, String title, String desc, String discount, String code) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_PROMO_TITLE, title);
        values.put(COLUMN_PROMO_DESC, desc);
        values.put(COLUMN_PROMO_DISCOUNT, discount);
        values.put(COLUMN_PROMO_CODE, code);
        db.insert(TABLE_PROMOTIONS, null, values);
    }

    // --- Authentication Helper Methods ---

    public long registerUser(String name, String email, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PHONE, phone);
        values.put(COLUMN_USER_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_USER_EMAIL + " = ?", new String[]{email},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public boolean checkPhoneExists(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_USER_PHONE + " = ?", new String[]{phone},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public long checkUserCredentials(String loginTerm, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Check credentials matching email OR phone
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                "(" + COLUMN_USER_EMAIL + " = ? OR " + COLUMN_USER_PHONE + " = ?) AND " + COLUMN_USER_PASSWORD + " = ?",
                new String[]{loginTerm, loginTerm, password},
                null, null, null);

        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();
        db.close();
        return userId;
    }

    public Cursor getUserDetails(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null);
    }

    // --- Product Catalog Queries ---

    public Cursor getAllProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PRODUCTS, null, null, null, null, null, COLUMN_ID + " ASC");
    }

    // --- Promotions Queries ---

    public Cursor getAllPromotions() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PROMOTIONS, null, null, null, null, null, COLUMN_ID + " ASC");
    }

    // --- Order Placement and Tracking Queries ---

    public boolean placeOrder(long userId, String productName, String specs, int quantity,
                              String customText, String filePath, String deliveryOption, String deliveryAddress, String scheduledDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_USER_ID, userId);
        values.put(COLUMN_ORDER_PRODUCT_NAME, productName);
        values.put(COLUMN_ORDER_SPECS, specs);
        values.put(COLUMN_ORDER_QTY, quantity);
        values.put(COLUMN_ORDER_TEXT, customText);
        values.put(COLUMN_ORDER_FILE_PATH, filePath);
        values.put(COLUMN_ORDER_DELIVERY_OPT, deliveryOption);
        values.put(COLUMN_ORDER_DELIVERY_ADDR, deliveryAddress);
        values.put(COLUMN_ORDER_STATUS, "Processing"); // initial status
        values.put(COLUMN_ORDER_SCHEDULED_DATE, scheduledDate);

        String dateStr = android.text.format.DateFormat.format("yyyy-MM-dd HH:mm", new java.util.Date()).toString();
        values.put(COLUMN_ORDER_DATE, dateStr);

        long result = db.insert(TABLE_ORDERS, null, values);
        db.close();
        return result != -1;
    }

    public Cursor getUserOrders(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_ORDERS, null, COLUMN_ORDER_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, COLUMN_ID + " DESC");
    }

    public boolean cancelOrder(long orderId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ORDERS, COLUMN_ID + " = ? AND " + COLUMN_ORDER_STATUS + " = ?",
                new String[]{String.valueOf(orderId), "Processing"});
        db.close();
        return result > 0;
    }

    public boolean rescheduleOrder(long orderId, String newScheduledDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_SCHEDULED_DATE, newScheduledDate);
        // Can only reschedule if status is "Processing"
        int result = db.update(TABLE_ORDERS, values, COLUMN_ID + " = ? AND " + COLUMN_ORDER_STATUS + " = ?",
                new String[]{String.valueOf(orderId), "Processing"});
        db.close();
        return result > 0;
    }

    public boolean updateOrderStatusDemo(long orderId, String newStatus) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_STATUS, newStatus);
        int result = db.update(TABLE_ORDERS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(orderId)});
        db.close();
        return result > 0;
    }

    public boolean updateUserDetails(long userId, String name, String phone, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_PHONE, phone);
        values.put(COLUMN_USER_ADDRESS, address);
        int rows = db.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }

    public boolean updateUserAvatar(long userId, String avatarUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_AVATAR, avatarUri);
        int rows = db.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }

    public boolean updateUserPassword(long userId, String oldPassword, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_ID + " = ? AND " + COLUMN_USER_PASSWORD + " = ?",
                new String[]{String.valueOf(userId), oldPassword}, null, null, null);
        
        boolean success = false;
        if (cursor.getCount() > 0) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_PASSWORD, newPassword);
            int rows = db.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
            success = rows > 0;
        }
        cursor.close();
        db.close();
        return success;
    }

    public boolean resetPassword(String name, String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID},
                COLUMN_USER_NAME + " = ? AND " + COLUMN_USER_EMAIL + " = ?",
                new String[]{name, email}, null, null, null);

        boolean success = false;
        if (cursor.moveToFirst()) {
            long userId = cursor.getLong(0);
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_PASSWORD, newPassword);
            int rows = db.update(TABLE_USERS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
            success = rows > 0;
        }
        cursor.close();
        db.close();
        return success;
    }

    public boolean deleteUserAccount(long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ORDERS, COLUMN_ORDER_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        int result = db.delete(TABLE_USERS, COLUMN_ID + " = ?", new String[]{String.valueOf(userId)});
        db.close();
        return result > 0;
    }

    public Cursor getPromoDetails(String code) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PROMOTIONS, null, COLUMN_PROMO_CODE + " = ?",
                new String[]{code.trim()}, null, null, null);
    }
}
