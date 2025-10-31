package np.com.indrakumarmehta.suitcaseapp.Adapters;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import np.com.indrakumarmehta.suitcaseapp.Activity.ProductListActivity;
import np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection.SQLiteDatabaseClassHelper;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductDbModel;
import java.util.ArrayList;

import np.com.indrakumarmehta.suitcaseapp.R;

public class ProductListAdapter extends RecyclerView.Adapter<ProductListAdapter.ViewHolder> {
    // variable declaration
    Context context;
    ArrayList<ProductDbModel> arrayList;

    // constructor
    public ProductListAdapter(Context context, ArrayList<ProductDbModel> arrayList) {
        this.context = context;
        this.arrayList = arrayList;
    }
    // view holder class
    public class ViewHolder extends RecyclerView.ViewHolder {

        // variable declaration
        TextView producttitle, productdes, productprice, productquantity;
        CheckBox productstatuscheckbox;
        ImageView pedit, pdelete, productimage;
        CardView productcardview;

        //for Delegation SMS
        ImageView pShareViaSMS;
        TextView SMSmobileNumber, SMSproductName, SMSproductDesc, SMSproductPrice, SMSproductQuantity;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // variable initialization
            producttitle = itemView.findViewById(R.id.product_title_id);
            productdes = itemView.findViewById(R.id.product_des_id);
            productprice = itemView.findViewById(R.id.product_price_id);
            productquantity = itemView.findViewById(R.id.product_quantity_id);
            productstatuscheckbox = itemView.findViewById(R.id.productpurchased);
            productimage = itemView.findViewById(R.id.product_img_id);
            pedit = itemView.findViewById(R.id.productlistedit);
            pShareViaSMS = itemView.findViewById(R.id.productShare);
            productcardview = itemView.findViewById(R.id.cardview_id);
        }
    }
    // create view holder
    @NonNull
    @Override
    public ProductListAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.design_product_recyclerview, parent, false);
        ProductListAdapter.ViewHolder viewHolder = new ProductListAdapter.ViewHolder(v);
        return viewHolder;
    }
    // bind view holder
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // get data
        ProductDbModel pdm = arrayList.get(position);
        // set data
        holder.producttitle.setText(pdm.getProductName());
        holder.productdes.setText(pdm.getProductDescription());
        holder.productprice.setText(String.valueOf(pdm.getProductPrice()));
        holder.productquantity.setText(String.valueOf(pdm.getProductQuantity()));
        Bitmap ImageDataInBitmap = BitmapFactory.decodeByteArray(pdm.getProductImage(), 0, pdm.getProductImage().length);
        holder.productimage.setImageBitmap(ImageDataInBitmap);
        // set status
        if (pdm.getProductStatus() > 0) {
            holder.productstatuscheckbox.setChecked(true);
        }
        // set checkbox
        holder.productstatuscheckbox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                int position = holder.getAdapterPosition();
                if (holder.productstatuscheckbox.isChecked()) {
                    int productstsvalue = 1;
                    SQLiteDatabaseClassHelper db = new SQLiteDatabaseClassHelper(context);
                    db.MarkAspurchased(productstsvalue, pdm.getProductId());
                    if (context instanceof ProductListActivity) {
                        ProductListActivity activity = (ProductListActivity) context;
                        activity.priceResult();
                    }

                } else {
                    int productstsvalue = -1;
                    SQLiteDatabaseClassHelper db = new SQLiteDatabaseClassHelper(context);
                    db.MarkAspurchased(productstsvalue, pdm.getProductId());
                    if (context instanceof ProductListActivity) {
                        ProductListActivity activity = (ProductListActivity) context;
                        activity.priceResult();
                    }
                }
            }
        });

        // open share option and send message
        holder.pShareViaSMS.setOnClickListener(v -> {
            // Get product details
            String productName = holder.producttitle.getText().toString();
            String productDescription = holder.productdes.getText().toString();
            String productPrice = holder.productprice.getText().toString();
            String productQuantity = holder.productquantity.getText().toString();

            // Create the share content

            String shareContent = "Check out this product!" + "\n"
                    + "Product Name: " + productName + "\n"
                    + "Description: " + productDescription + "\n"
                    + "Price: " + productPrice + "\n"
                    + "Quantity: " + productQuantity;

            // Create an intent to share the content
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareContent);

            // Show the share options
            context.startActivity(Intent.createChooser(shareIntent, "Share Product Details Via"));
        });

        // edit product
        holder.pedit.setOnClickListener(v -> {

            // Create an AlertDialog.Builder object
            AlertDialog.Builder productlistedit = new AlertDialog.Builder(context);
            View view = LayoutInflater.from(context).inflate(R.layout.alertdialogue_product_update, null);
            productlistedit.setCancelable(true);
            productlistedit.setView(view);
            productlistedit.setTitle("Update Product");

            // Initialize EditText fields
            EditText edittextproductname = view.findViewById(R.id.edittextproductname);
            EditText edittextproductdescription = view.findViewById(R.id.edittextproductdescription);
            EditText edittextproductprice = view.findViewById(R.id.edittextproductprice);
            EditText edittextproductquantity = view.findViewById(R.id.edittextproductquantity);

            // Set the current product details to the EditText fields
            edittextproductname.setText(holder.producttitle.getText().toString());
            edittextproductdescription.setText(holder.productdes.getText().toString());
            edittextproductprice.setText(holder.productprice.getText().toString());
            edittextproductquantity.setText(holder.productquantity.getText().toString());

            productlistedit.setPositiveButton("Update", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {

                    // Get the updated values from EditText fields
                    String productName = edittextproductname.getText().toString().trim();
                    String productDescription = edittextproductdescription.getText().toString().trim();
                    String productPriceStr = edittextproductprice.getText().toString().trim();
                    String productQuantityStr = edittextproductquantity.getText().toString().trim();

                    // Check if any field is empty
                    if (productName.isEmpty() || productDescription.isEmpty() || productPriceStr.isEmpty() || productQuantityStr.isEmpty()) {
                        Toast.makeText(context, "All fields are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double productPrice = Double.valueOf(productPriceStr);
                        int productQuantity = Integer.valueOf(productQuantityStr);

                        // Update the product in the database
                        SQLiteDatabaseClassHelper db = new SQLiteDatabaseClassHelper(context);

                        // Create a ProductDbModel object to store the updated values
                        pdm.productName = productName;
                        pdm.productDescription = productDescription;
                        pdm.productPrice = productPrice;
                        pdm.productQuantity = productQuantity;

                        // Update the product in the database
                        int resultedit = db.updateProductName(pdm.productName, pdm.productId, pdm.productDescription, pdm.productPrice, pdm.productQuantity);

                        if (resultedit > 0) {
                            Toast.makeText(context, "Product Updated Successfully", Toast.LENGTH_SHORT).show();
                            notifyDataSetChanged();
                        } else {
                            Toast.makeText(context, "Product Not Updated", Toast.LENGTH_SHORT).show();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(context, "Invalid price or quantity", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            // Set the cancel button click listener
            productlistedit.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.dismiss();
                }
            });
            // Show the AlertDialog
            productlistedit.show();
        });
    }
    // get item count
    @Override
    public int getItemCount() {
        return arrayList.size();
    }
}
