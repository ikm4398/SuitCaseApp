package np.com.indrakumarmehta.suitcaseapp.Adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection.SQLiteDatabaseClassHelper;
import np.com.indrakumarmehta.suitcaseapp.Activity.ProductListActivity;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductCategoryDbModel;
import np.com.indrakumarmehta.suitcaseapp.R;

import java.util.ArrayList;

public class ProductCategoryListAdapter extends RecyclerView.Adapter<ProductCategoryListAdapter.ViewHolder>{

    Context context;
    ArrayList<ProductCategoryDbModel> categoryArrayModel;

    public ProductCategoryListAdapter(Context context, ArrayList<ProductCategoryDbModel> categoryArrayModel) {
        this.context = context;
        this.categoryArrayModel = categoryArrayModel;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView cCategoryName;
        ImageView cCategoryEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cCategoryName = itemView.findViewById(R.id.designcatname);
            cCategoryEdit = itemView.findViewById(R.id.catedit);
        }
    }

    //oncreate view method
    @NonNull
    @Override
    public ProductCategoryListAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //view generate, from is method, path define, group, use false to scroll
        View view = LayoutInflater.from(context).inflate(R.layout.design_category_recyclerview, parent, false);
        return new ViewHolder(view);
    }
    // onbind method
    @Override
    public void onBindViewHolder(@NonNull ProductCategoryListAdapter.ViewHolder holder, int position) {

        //get data
        ProductCategoryDbModel cModel = categoryArrayModel.get(position);
        // set data
        holder.cCategoryName.setText(cModel.getProductCategoryName());
        // set click listener
        holder.cCategoryName.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductListActivity.class);
            intent.putExtra("idd", cModel.getProductCategoryId());
            context.startActivity(intent);
        });

        holder.cCategoryEdit.setOnClickListener(v -> {
            AlertDialog.Builder editCategName = new AlertDialog.Builder(context);
            View view = LayoutInflater.from(context).inflate(R.layout.alertdialoge_category_update, null);
            editCategName.setCancelable(true);
            editCategName.setView(view);
            editCategName.setTitle("Update Product Category Name");

            EditText editTextCategName = view.findViewById(R.id.edittextcatname);
            editTextCategName.setText(cModel.getProductCategoryName()); // Prefill the existing category name

            editCategName.setPositiveButton("Update", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    String newCategoryName = editTextCategName.getText().toString().trim();

                    if (newCategoryName.isEmpty()) {
                        Toast.makeText(context, "Category name cannot be empty", Toast.LENGTH_SHORT).show();
                        return; // Prevent the dialog from closing
                    }
                    // Update the category name in the database
                    SQLiteDatabaseClassHelper Sdb = new SQLiteDatabaseClassHelper(context);
                    // Create a ProductCategoryDbModel object to store the updated category name
                    cModel.productCategoryName = newCategoryName;
                    // Update the category name in the database
                    int resultEdit = Sdb.updateProductCategoryName(cModel.productCategoryName, cModel.productCategoryId);
                    // Check if the update was successful
                    if (resultEdit > 0) {
                        Toast.makeText(context, "Successfully updated", Toast.LENGTH_SHORT).show();
                        notifyDataSetChanged();
                    } else {
                        Toast.makeText(context, "Failed to update", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            // Set the cancel button click listener
            editCategName.setNegativeButton("Cancel", null);
            editCategName.create().show();
        });
    }

    @Override
    public int getItemCount() {
        return categoryArrayModel.size();
    }

}
