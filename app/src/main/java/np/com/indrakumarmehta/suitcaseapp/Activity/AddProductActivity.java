package np.com.indrakumarmehta.suitcaseapp.Activity;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection.SQLiteDatabaseClassHelper;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductDbModel;


import java.io.ByteArrayOutputStream;

import np.com.indrakumarmehta.suitcaseapp.R;

public class AddProductActivity extends AppCompatActivity {
    //variable declaration
    TextView openCamera, openGallery;
    Button productAddButton;
    ImageView productAddImage, backIcon;
    EditText productAddName, productAddDesc, productAddQuantity, productAddPrice;
    final int CAMERA_CODE = 100;
    final int GALLERY_CODE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        //databaseClass connection
        SQLiteDatabaseClassHelper getDb = new SQLiteDatabaseClassHelper(this);

        //variable initialization
        productAddButton = findViewById(R.id.productaddbtnid);
        productAddName = findViewById(R.id.productaddtitleid);
        productAddQuantity = findViewById(R.id.productaddquantityid);
        productAddPrice = findViewById(R.id.productaddpriceid);
        productAddDesc = findViewById(R.id.productadddesid);
        productAddImage = findViewById(R.id.productaddimageid);
        openGallery = findViewById(R.id.productaddfromgallery);
        openCamera = findViewById(R.id.productaddfromcamera);
        backIcon = findViewById(R.id.backimgf);

        //category id value from Intent data pass
        int procatidlist = getIntent().getExtras().getInt("pcid");

        //add product image from gallery
        openGallery.setOnClickListener(v -> {
            Intent igallery = new Intent(Intent.ACTION_PICK);
            igallery.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(igallery, GALLERY_CODE);
        });

        // add product image from gallery
        productAddImage.setOnClickListener(v -> {
            Intent igallery = new Intent(Intent.ACTION_PICK);
            igallery.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(igallery, GALLERY_CODE);
        });

        //add product image from camera
        openCamera.setOnClickListener(v -> {
            Intent icamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(icamera, CAMERA_CODE);
        });

        //add product data to product table of database
        productAddButton.setOnClickListener(v -> {
            // input validation
            if (isInputValid()) {
                Integer prodStat = -1;
                //object creation
                ProductDbModel productDataModel = new ProductDbModel();
                productDataModel.setProductImage(convertImageViewToByteArray(productAddImage));
                productDataModel.setProductName(productAddName.getText().toString());
                productDataModel.setProductQuantity(Integer.parseInt(productAddQuantity.getText().toString()));
                productDataModel.setProductPrice(Double.parseDouble(productAddPrice.getText().toString()));
                productDataModel.setProductDescription(productAddDesc.getText().toString());
                productDataModel.setProductStatus(prodStat);
                productDataModel.setProductCategoryId(procatidlist);
                //insert data
                long result = getDb.InsertProduct(productDataModel);
                if (result == -1) {
                    Toast.makeText(this, "failed", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Succcess", Toast.LENGTH_SHORT).show();
                    //redirect to product list activity
                    Intent intent = new Intent(AddProductActivity.this, ProductListActivity.class);
                    intent.putExtra("idd", procatidlist);
                    startActivity(intent);
                }
            }
        });

        //back to product list activity
        backIcon.setOnClickListener(v -> {
            Intent intent = new Intent(AddProductActivity.this, ProductListActivity.class);
            intent.putExtra("idd", procatidlist);
            startActivity(intent);
        });
    }
    // for camera and gallery
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == CAMERA_CODE) {
                //for camera
                Bitmap img = (Bitmap) (data.getExtras().get("data"));
                productAddImage.setImageBitmap(img);
            } else if (requestCode == GALLERY_CODE) {
                //for gallery
                productAddImage.setImageURI(data.getData());
            }
        }
    }
    //input validation
    private boolean isInputValid() {
        if (productAddName.getText().toString().isEmpty() ||
                productAddQuantity.getText().toString().isEmpty() ||
                productAddPrice.getText().toString().isEmpty() ||
                productAddDesc.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (productAddImage.getDrawable() == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    //convert image to byte array
    private byte[] convertImageViewToByteArray(ImageView imageView) {
        Bitmap bitmap = ((BitmapDrawable) imageView.getDrawable()).getBitmap();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

}