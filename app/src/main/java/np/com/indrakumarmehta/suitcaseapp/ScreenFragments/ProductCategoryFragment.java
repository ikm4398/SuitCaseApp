package np.com.indrakumarmehta.suitcaseapp.ScreenFragments;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Canvas;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import np.com.indrakumarmehta.suitcaseapp.Adapters.ProductCategoryListAdapter;
import np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection.SQLiteDatabaseClassHelper;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductCategoryDbModel;


import java.util.ArrayList;

import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;
import np.com.indrakumarmehta.suitcaseapp.R;

public class ProductCategoryFragment extends Fragment {

    public ProductCategoryFragment() {
        // Required empty public constructor
    }

    //Variable for Recyclerview and Adapter
    RecyclerView recycler_category;
    ProductCategoryListAdapter categoryAdapterQ;
    ArrayList<ProductCategoryDbModel> allCategData;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_product_category, container, false);

        //Insert category button
        Button addnewcat = view.findViewById(R.id.cataddbtn);

        //Add new cateogry
        addnewcat.setOnClickListener(v -> {
            //call insert method
            addnewcategorydailoge();
        });

        //recycler view for category
        recycler_category = view.findViewById(R.id.recy_view_cat);
        recycler_category.setHasFixedSize(false);

        //set layout manager for recycler view
        recycler_category.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, true));

        //connect swipe to recycler
        new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(recycler_category);

        //CategoryListAdapter object
        categoryAdapterQ = new ProductCategoryListAdapter(getContext(), catdata());
        //set Recyclerview to Adapter
        recycler_category.setAdapter(categoryAdapterQ);

        return view;
    }

    //method to get category item from database
    private ArrayList<ProductCategoryDbModel> catdata() {

        SQLiteDatabaseClassHelper catdb = new SQLiteDatabaseClassHelper(getActivity());
        allCategData = catdb.productCategoryFetchData();
        return allCategData;
    }

    //method to add new category
    private void addnewcategorydailoge() {

        // Create an AlertDialog.Builder object
        AlertDialog.Builder addcat = new AlertDialog.Builder(getActivity());
        View viewalert = LayoutInflater.from(getActivity()).inflate(R.layout.alertdialoge_category_update, null);
        addcat.setCancelable(false);
        addcat.setView(viewalert);
        addcat.setTitle("Add New Product Category");
        EditText newcategoryname = viewalert.findViewById(R.id.edittextcatname);

        //new category add button
        addcat.setPositiveButton("Add", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String categoryName = newcategoryname.getText().toString().trim();

                if (categoryName.isEmpty()) {
                    Toast.makeText(getActivity(), "Category name cannot be empty", Toast.LENGTH_SHORT).show();
                    return; // Exit the onClick method
                }

                SQLiteDatabaseClassHelper db_cat = new SQLiteDatabaseClassHelper(getActivity());
                long insertCat = db_cat.productCategoryAdd(categoryName);
                if (insertCat == -1) {
                    Toast.makeText(getActivity(), "Failed to Update", Toast.LENGTH_SHORT).show();

                } else {
                    Toast.makeText(getActivity(), "Successfully Updated", Toast.LENGTH_SHORT).show();
                    // Collections.reverse(allCategData);
                    ProductCategoryListAdapter adapter = new ProductCategoryListAdapter(getContext(), catdata());
                    recycler_category.setAdapter(adapter);
                }
            }
        });
        //cancel button
        addcat.setNegativeButton("Cancel", null);
        addcat.create().show();
    }

    //swipe method only left to delete category
    ItemTouchHelper.SimpleCallback itemTouchHelperCallback = new ItemTouchHelper.
            SimpleCallback(0,ItemTouchHelper.LEFT ) {

        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.
                ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
            return false;
        }

        @Override
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {

            //get position
            int position = viewHolder.getAdapterPosition();
            // get category id
            SQLiteDatabaseClassHelper db = new SQLiteDatabaseClassHelper(getActivity());
            //get all data
            ArrayList<ProductCategoryDbModel> alldataswipe = db.productCategoryFetchData();
            int categoryidforswipe = alldataswipe.get(position).getProductCategoryId();
            //delete
            db.deleteCategory(categoryidforswipe);
            db.deleteProductByProductCategoryId(categoryidforswipe);
            ProductCategoryListAdapter adapter = new ProductCategoryListAdapter(getContext(), catdata());
            recycler_category.setAdapter(adapter);
            Toast.makeText(getActivity(), "Successfully deleted", Toast.LENGTH_SHORT).show();

        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                @NonNull RecyclerView.ViewHolder viewHolder, float dX,
                                float dY, int actionState, boolean isCurrentlyActive) {
            //Swipe method
            new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY,
                    actionState, isCurrentlyActive)
                    .addSwipeLeftLabel("Delete")
                    .setSwipeLeftLabelColor(getResources().getColor(R.color.white))
                    .addSwipeLeftActionIcon(R.drawable.baseline_delete_24)
                    .setSwipeLeftActionIconTint(getResources().getColor(R.color.white))
                    .addSwipeLeftBackgroundColor(getResources().getColor(R.color.colorRed))
                    .create()
                    .decorate();
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    };
}