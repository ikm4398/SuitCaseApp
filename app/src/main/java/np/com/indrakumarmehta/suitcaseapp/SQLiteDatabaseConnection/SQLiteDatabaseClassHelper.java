package np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductDbModel;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductCategoryDbModel;

public class SQLiteDatabaseClassHelper extends SQLiteOpenHelper{
    private static final String TAG = "databaseClass";
    // Create database variable
    public static final String DB_NAME = "suitcase.db";

    // Utility method to hash a password using MD5
    public String md5Hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            digest.update(password.getBytes());
            byte[] messageDigest = digest.digest();

            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xFF & b);
                while (hex.length() < 2) {
                    hex = "0" + hex;
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
    }
    //create user table for registration
    public static final String AUTH_TABLE = "auth";
    public static final String AUTH_ID = "id";
    public static final String AUTH_COL_1 = "firstname";
    public static final String AUTH_COL_2 = "lastname";
    public static final String AUTH_COL_3 = "email";
    public static final String AUTH_COL_4 = "password";
    public static final String AUTH_COL_5 = "image";
    public static final String AUTH_TABLE_CREATE = "CREATE TABLE IF NOT EXISTS " + AUTH_TABLE +
            "(" + AUTH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + AUTH_COL_1 + " varchar(100), "
            + AUTH_COL_2 + " varchar(100), "
            + AUTH_COL_3 + " varchar(100), "
            + AUTH_COL_4 + " varchar(100), "
            + AUTH_COL_5 + " BLOB)";


    //create table for Category Table
    public static final String CATEGORY_TABLE = "category";
    public static final String CATEGORY_ID = "categoryid";
    public static final String CATEGORY_COL_1 = "categoryname";
    public static final String CATEGORY_TABLE_CREATE =
            "CREATE TABLE IF NOT EXISTS " + CATEGORY_TABLE +
                    "(" + CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + CATEGORY_COL_1 + " varchar(100))";


    //create table for product
    public static final String PRODUCT_TABLE = "product";
    public static final String PRODUCT_ID = "productid";
    public static final String PRODUCT_COL_1 = "productname";
    public static final String PRODUCT_COL_2 = "productquantity";
    public static final String PRODUCT_COL_3 = "productprice";
    public static final String PRODUCT_COL_4 = "productdescription";
    public static final String PRODUCT_COL_5 = "productstatus";
    public static final String PRODUCT_COL_6 = "productimage";
    public static final String PRODUCT_COL_7 = "productcategoryid";
    public static final String PRODUCT_TABLE_CREATE = "CREATE TABLE IF NOT EXISTS " + PRODUCT_TABLE +
            "(" + PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + PRODUCT_COL_1 + " varchar(100), "
            + PRODUCT_COL_2 + " INTEGER, "
            + PRODUCT_COL_3 + " real, "
            + PRODUCT_COL_4 + " varchar(100), "
            + PRODUCT_COL_5 + " INTEGER, "
            + PRODUCT_COL_6 + " BLOB, "
            + PRODUCT_COL_7 + " INTEGER REFERENCES " + CATEGORY_TABLE + "(" + CATEGORY_COL_1 + " ))";


    //Constructor for databaseClass class
    public SQLiteDatabaseClassHelper(Context context) {
        super(context, DB_NAME, null, 1);
    }


    //Method for table creation
    @Override
    public void onCreate(SQLiteDatabase db) {
        //execute above query
        db.execSQL(AUTH_TABLE_CREATE);
        db.execSQL(CATEGORY_TABLE_CREATE);
        db.execSQL(PRODUCT_TABLE_CREATE);
    }


    //Method for table upgrade
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + AUTH_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + CATEGORY_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + PRODUCT_TABLE);
        onCreate(db);
    }

    //Insert query for Registration
    public boolean insertUserData(String firstname, String lastname, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(AUTH_COL_1, firstname);
        v.put(AUTH_COL_2, lastname);
        v.put(AUTH_COL_3, email);
        v.put(AUTH_COL_4, md5Hash(password));
        long res = db.insert(AUTH_TABLE, null, v);
        Log.d(TAG, "Inserted user data: " + firstname + " " + lastname + ", Email: " + email+", Password:"+ password+",hashes password:"+ md5Hash(password));
        if (res == -1) {
            return false;
        }else{
            return true;
        }
    }
    //Method for login validation
    public Boolean checkUserEmailAndPassword(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("select * from " + AUTH_TABLE + " where" +
                " email = ? and password = ?", new String[]{email,
                md5Hash(password)});
        Log.d(TAG, "checkUserEmailAndPassword: " + email + " " + password+", hashes password:"+ md5Hash(password));
        if (cursor.getCount() > 0) {

            return true;
        }else{
            return false;
        }

    }

    //Method for preventing multiple registration using same email address
    public Boolean checkUserEmail(String email) {
        SQLiteDatabase getDatabase = this.getWritableDatabase();
        Cursor getListEmail = getDatabase.rawQuery("select * from " + AUTH_TABLE + " where " +
                "email = ?", new String[]{email});
        if (getListEmail.getCount() > 0)
            return false;
        else
            return true;
    }
    // get full name from first name and last name
    public String getUserFullName(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor getdata = db.rawQuery("select * from " + AUTH_TABLE + " where " + AUTH_COL_3 + " = ?", new String[]{email});
        String fullname = "";
        while (getdata.moveToNext()) {
            String firstname = getdata.getString(1);
            String lastname = getdata.getString(2);
            fullname = firstname + " " + lastname;
        }

        return fullname;
    }


    //insert method for category
    public long productCategoryAdd(String catName) {
        SQLiteDatabase categoryDatabase = getWritableDatabase();
        ContentValues catv = new ContentValues();
        catv.put(CATEGORY_COL_1, catName);
        return categoryDatabase.insert(CATEGORY_TABLE, null, catv);
    }


    // Retrieve method for product category
    public ArrayList<ProductCategoryDbModel> productCategoryFetchData() {
        SQLiteDatabase getDatabase = this.getWritableDatabase();
        Cursor getData = getDatabase.rawQuery("select * from " + CATEGORY_TABLE, null);
        ArrayList<ProductCategoryDbModel> productCategoryArray = new ArrayList<>();
        while (getData.moveToNext()) {
            ProductCategoryDbModel cat = new ProductCategoryDbModel();
            cat.productCategoryId = getData.getInt(0);
            cat.productCategoryName = getData.getString(1);
            productCategoryArray.add(cat);
        }
        return productCategoryArray;
    }


    //update method for product category
    public int updateProductCategoryName(String catname, int catid) {
        SQLiteDatabase Sdb = getWritableDatabase();
        ContentValues cvs = new ContentValues();
        cvs.put(CATEGORY_COL_1, catname);
        return Sdb.update(CATEGORY_TABLE, cvs, "categoryid = ?",
                new String[]{String.valueOf(catid)});
    }
    // delete method for category
    public int deleteCategory(int catid) {
        SQLiteDatabase ddb = getWritableDatabase();
        return ddb.delete(CATEGORY_TABLE, CATEGORY_ID + " = ?",
                new String[]{String.valueOf(catid)});
    }

    //insert method for product
    public long InsertProduct(ProductDbModel productDataModel) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(PRODUCT_COL_1, productDataModel.getProductName());
        v.put(PRODUCT_COL_2, productDataModel.getProductQuantity());
        v.put(PRODUCT_COL_3, productDataModel.getProductPrice());
        v.put(PRODUCT_COL_4, productDataModel.getProductDescription());
        v.put(PRODUCT_COL_5, productDataModel.getProductStatus());
        v.put(PRODUCT_COL_6, productDataModel.getProductImage());
        v.put(PRODUCT_COL_7, productDataModel.getProductCategoryId());
        return db.insert(PRODUCT_TABLE, null, v);
    }
    //Retrieve method for product
    public ArrayList<ProductDbModel> productFetchData(int id) {
        SQLiteDatabase Sdb = this.getWritableDatabase();
        Cursor getdata = Sdb.rawQuery("select * from " + PRODUCT_TABLE +
                " where productcategoryid = ?", new String[]{String.valueOf(id)});
        ArrayList<ProductDbModel> productarray = new ArrayList<>();
        while (getdata.moveToNext()) {
            ProductDbModel prod = new ProductDbModel();
            prod.setProductId(getdata.getInt(0));
            prod.setProductName(getdata.getString(1));
            prod.setProductQuantity(getdata.getInt(2));
            prod.setProductPrice(getdata.getDouble(3));
            prod.setProductDescription(getdata.getString(4));
            prod.setProductStatus(getdata.getInt(5));
            prod.setProductImage(getdata.getBlob(6));
            productarray.add(prod);
        }
        return productarray;
    }
    //Update method for product
    public int updateProductName(String productName, int productId,
                                 String productDescription, double productPrice, int productQuantity) {
        SQLiteDatabase udb = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(PRODUCT_COL_1, productName);
        cv.put(PRODUCT_COL_2, productQuantity);
        cv.put(PRODUCT_COL_3, productPrice);
        cv.put(PRODUCT_COL_4, productDescription);
        return udb.update(PRODUCT_TABLE, cv, "productId = ?",
                new String[]{String.valueOf(productId)});
    }

    //delete method for product
    public int deleteProduct(int id) {
        SQLiteDatabase ddb = getWritableDatabase();
        return ddb.delete(PRODUCT_TABLE, PRODUCT_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    //change status of product purchased or not
    public int MarkAspurchased(int productstsid, int productid) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(PRODUCT_COL_5, productstsid);
        return db.update(PRODUCT_TABLE, v, PRODUCT_ID + " = ?",
                new String[]{String.valueOf(productid)});
    }

    //purchased product list for manage product fragment
    public ArrayList<ProductDbModel> productfetchdataforpurchased(int productsts) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor getData = db.rawQuery("select * from " + PRODUCT_TABLE + " where " +
                PRODUCT_COL_5 + " = ?", new String[]{String.valueOf(productsts)});
        ArrayList<ProductDbModel> productArrayList = new ArrayList<>();
        while (getData.moveToNext()) {
            ProductDbModel prod = new ProductDbModel();
            prod.setProductId(getData.getInt(0));
            prod.setProductName(getData.getString(1));
            prod.setProductQuantity(getData.getInt(2));
            prod.setProductPrice(getData.getDouble(3));
            prod.setProductDescription(getData.getString(4));
            prod.setProductStatus(getData.getInt(5));
            prod.setProductImage(getData.getBlob(6));
            productArrayList.add(prod);
        }
        return productArrayList;
    }

    //delete product items when category delete
    public int deleteProductByProductCategoryId(int procatid) {
        SQLiteDatabase ddb = getWritableDatabase();
        return ddb.delete(PRODUCT_TABLE, PRODUCT_COL_7 + " = ?",
                new String[]{String.valueOf(procatid)});
    }
}
