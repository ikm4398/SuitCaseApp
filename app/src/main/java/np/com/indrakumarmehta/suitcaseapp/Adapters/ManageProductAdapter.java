package np.com.indrakumarmehta.suitcaseapp.Adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import np.com.indrakumarmehta.suitcaseapp.SQLiteDatabaseConnection.SQLiteDatabaseClassHelper;
import np.com.indrakumarmehta.suitcaseapp.dbModel.ProductDbModel;
import java.util.ArrayList;

import np.com.indrakumarmehta.suitcaseapp.R;

public class ManageProductAdapter extends RecyclerView.Adapter<ManageProductAdapter.ViewHolder> {

    Context context;
    ArrayList<ProductDbModel> arrayList;

    public ManageProductAdapter(Context context, ArrayList<ProductDbModel> arrayList) {
        this.context = context;
        this.arrayList = arrayList;

    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView productTitle, productDesc, productPrice, productQuantity;
        CheckBox productstatuscheckbox;
        ImageView pedit, pdelete, productimage;
        CardView productcardview;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productTitle = itemView.findViewById(R.id.product_title_id);
            productDesc = itemView.findViewById(R.id.product_des_id);
            productPrice = itemView.findViewById(R.id.product_price_id);
            productQuantity = itemView.findViewById(R.id.product_quantity_id);
            productstatuscheckbox = itemView.findViewById(R.id.productpurchased);
            productimage = itemView.findViewById(R.id.product_img_id);
            pedit = itemView.findViewById(R.id.productlistedit);

            productcardview = itemView.findViewById(R.id.cardview_id);

        }
    }

    @NonNull
    @Override
    public ManageProductAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.design_product_recyclerview, parent, false);
        ManageProductAdapter.ViewHolder viewHolder = new ManageProductAdapter.ViewHolder(v);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductDbModel productdm = arrayList.get(position);

        holder.productTitle.setText(productdm.getProductName());
        holder.productDesc.setText(productdm.getProductDescription());
        holder.productPrice.setText(String.valueOf(productdm.getProductPrice()));
        holder.productQuantity.setText(String.valueOf(productdm.getProductQuantity()));
        Bitmap ImageDataInBitmap = BitmapFactory.decodeByteArray(productdm.getProductImage(), 0, productdm.getProductImage().length);
        holder.productimage.setImageBitmap(ImageDataInBitmap);

        if (productdm.getProductStatus() > 0) {
            holder.productstatuscheckbox.setChecked(true);
        }

        holder.productstatuscheckbox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {

                int position = holder.getAdapterPosition();
                if (holder.productstatuscheckbox.isChecked()) {
                    int productStatusValue = 1;
                    SQLiteDatabaseClassHelper Sdb = new SQLiteDatabaseClassHelper(context);
                    Sdb.MarkAspurchased(productStatusValue, productdm.getProductId());
                    arrayList.remove(position);
                    notifyItemRemoved(position);
                } else {
                    int productStatValue = -1;
                    SQLiteDatabaseClassHelper db = new SQLiteDatabaseClassHelper(context);
                    db.MarkAspurchased(productStatValue, productdm.getProductId());
                    arrayList.remove(position);
                    notifyItemRemoved(position);
                }
            }
        });


    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

}
