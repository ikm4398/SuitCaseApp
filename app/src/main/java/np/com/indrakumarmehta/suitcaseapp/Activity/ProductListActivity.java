package np.com.indrakumarmehta.suitcaseapp.Activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection.SQLiteDatabaseClassHelper;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductDbModel;
import np.com.indrakumarmehta.suitcaseapp.Adapters.ProductListAdapter;

import java.util.ArrayList;
import java.util.Objects;

import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;
import np.com.indrakumarmehta.suitcaseapp.R;

public class ProductListActivity extends AppCompatActivity {

    ImageButton backtocategoryy;
    Button addnewproduct;
    Integer procatid;
    TextView productname, totalpurchasedprice, totaltobuyprice;
    ArrayList<ProductDbModel> alldata;
    RecyclerView product_recy;
    ProductDbModel productDataModel;
    ProductListAdapter adapter;
    SQLiteDatabaseClassHelper db = new SQLiteDatabaseClassHelper(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        backtocategoryy = findViewById(R.id.backtocategory);
        addnewproduct = findViewById(R.id.productactivityaddbtn);
        productname = findViewById(R.id.productshowname);
        totalpurchasedprice = findViewById(R.id.totalpurchasedprice);
        totaltobuyprice = findViewById(R.id.totaltobuyprice);

        // getting value from Category Adapter using Intent
        procatid = getIntent().getExtras().getInt("idd");

        productDataModel = new ProductDbModel();

        alldata = db.productFetchData(procatid);

        // Object created using recyclerview and connected to id
        product_recy = findViewById(R.id.product_recy_view);
        // Layoutmanager setup
        product_recy.setLayoutManager(new LinearLayoutManager(this));
        // Swipe function
        new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(product_recy);
        // Add databaseClass data to adapter
        adapter = new ProductListAdapter(this, alldata);

        // Add adapter to view
        product_recy.setAdapter(adapter);

        // Add new product (redirecting to Addnewproduct activity)
        addnewproduct.setOnClickListener(v -> {
            Intent intent = new Intent(ProductListActivity.this, AddProductActivity.class);
            intent.putExtra("pcid", procatid);
            startActivity(intent);
        });

        backtocategoryy.setOnClickListener(v -> {
            redirectToCategory();
        });

        // Method to calculate price
        priceResult();
    }

    ItemTouchHelper.SimpleCallback itemTouchHelperCallback = new ItemTouchHelper.
            SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
        @Override
        public boolean onMove(RecyclerView recyclerView, RecyclerView.
                ViewHolder viewHolder, RecyclerView.ViewHolder target) {
            return false;
        }

        @SuppressLint("NotifyDataSetChanged")
        @Override
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
            int position = viewHolder.getAdapterPosition();
            SQLiteDatabaseClassHelper db = new SQLiteDatabaseClassHelper(ProductListActivity.this);
            ArrayList<ProductDbModel> alldataswipe = db.productFetchData(procatid);
            int productIdswipe = alldataswipe.get(position).getProductId();
            int productstsswipe = alldataswipe.get(position).getProductStatus();

            switch (direction) {
                case ItemTouchHelper.LEFT:
                    showDeleteConfirmationDialog(position, productIdswipe);
                    break;

                case ItemTouchHelper.RIGHT:
                    if (productstsswipe == -1) {
                        db.MarkAspurchased(1, productIdswipe);
                        ArrayList<ProductDbModel> recentdata = db.productFetchData(procatid);
                        Toast.makeText(ProductListActivity.this, "Item Purchased", Toast.LENGTH_SHORT).show();
                        Objects.requireNonNull(product_recy.getAdapter()).notifyDataSetChanged();
                        ProductListAdapter adapter = new ProductListAdapter(ProductListActivity.this, recentdata);
                        product_recy.setAdapter(adapter);
                        alldata.get(position).setProductStatus(1);
                        priceResult();

                    } else if (productstsswipe == 1) {
                        ArrayList<ProductDbModel> recentdata = db.productFetchData(procatid);
                        Toast.makeText(ProductListActivity.this, "Already purchased", Toast.LENGTH_SHORT).show();
                        ProductListAdapter adapter = new ProductListAdapter(ProductListActivity.this, recentdata);
                        product_recy.setAdapter(adapter);
                        Objects.requireNonNull(product_recy.getAdapter()).notifyDataSetChanged();

                    }
                    break;
            }
        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull
        RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {

            new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    // Swipe left to delete
                    .addSwipeLeftLabel("Delete")
                    .setSwipeLeftLabelColor(getResources().getColor(R.color.white))
                    .addSwipeLeftActionIcon(R.drawable.baseline_delete_24)
                    .setSwipeLeftActionIconTint(getResources().getColor(R.color.white))
                    .addSwipeLeftBackgroundColor(getResources().getColor(R.color.colorRed))
                    // Swipe right to mark as purchased
                    .addSwipeRightLabel("Mark as purchased")
                    .setSwipeRightLabelColor(getResources().getColor(R.color.white))
                    .addSwipeRightActionIcon(R.drawable.ic_purchase)
                    .setSwipeRightActionIconTint(getResources().getColor(R.color.white))
                    .addSwipeRightBackgroundColor(getResources().getColor(R.color.greencolor))
                    .create()
                    .decorate();
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    };

    private void showDeleteConfirmationDialog(int position, int productIdswipe) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Confirmation")
                .setMessage("Are you sure you want to delete this product?")
                .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                    db.deleteProduct(productIdswipe);
                    alldata.remove(position);
                    product_recy.getAdapter().notifyItemRemoved(position);
                    ArrayList<ProductDbModel> rrecentdata = db.productFetchData(procatid);
                    ProductListAdapter aadapter = new ProductListAdapter(ProductListActivity.this, rrecentdata);
                    product_recy.setAdapter(aadapter);
                    priceResult();
                    Toast.makeText(ProductListActivity.this, "Successfully deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.no, (dialog, which) -> {
                    adapter.notifyItemChanged(position);
                })
                .setIcon(R.drawable.error)
                .show();
    }

    // Calculate price
    public void priceResult() {
        try {
            totalpurchasedprice = findViewById(R.id.totalpurchasedprice);
            totaltobuyprice = findViewById(R.id.totaltobuyprice);
            alldata = db.productFetchData(procatid);
            Double totalPurchasedPrice = 0.0;
            Double totaltoBuyPrice = 0.0;
            for (int i = 0; i < alldata.size(); i++) {
                if (alldata.get(i).getProductStatus() == -1) {
                    totaltoBuyPrice += alldata.get(i).getProductPrice() * alldata.get(i).getProductQuantity();
                } else {
                    totalPurchasedPrice += alldata.get(i).getProductPrice() * alldata.get(i).getProductQuantity();
                }
            }
            totalpurchasedprice.setText(String.valueOf(totalPurchasedPrice));
            totaltobuyprice.setText(String.valueOf(totaltoBuyPrice));
        } catch (Exception ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void redirectToCategory() {
        startActivity(new Intent(ProductListActivity.this, DashboardActivity.class));
    }

}
