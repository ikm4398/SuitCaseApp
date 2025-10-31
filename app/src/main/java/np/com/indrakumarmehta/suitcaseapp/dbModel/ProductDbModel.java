package np.com.indrakumarmehta.suitcaseapp.dbModel;

import android.graphics.Bitmap;
public class ProductDbModel {

    Bitmap ImageDataInBitmap;
    public Integer productId;
    public String productName;
    public Integer productQuantity;
    public Double productPrice;
    public String productDescription;
    Integer productStatus;
    byte[] productImage;
    Integer productCategoryId;

    public Bitmap getImageDataInBitmap() {
        return ImageDataInBitmap;
    }

    public void setImageDataInBitmap(Bitmap imageDataInBitmap) {
        ImageDataInBitmap = imageDataInBitmap;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getProductQuantity() {
        return productQuantity;
    }

    public void setProductQuantity(Integer productQuantity) {
        this.productQuantity = productQuantity;
    }

    public Double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(Double productPrice) {
        this.productPrice = productPrice;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public Integer getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(Integer productStatus) {
        this.productStatus = productStatus;
    }

    public byte[] getProductImage() {
        return productImage;
    }

    public void setProductImage(byte[] productImage) {
        this.productImage = productImage;
    }

    public Integer getProductCategoryId() {
        return productCategoryId;
    }

    public void setProductCategoryId(Integer productCategoryId) {
        this.productCategoryId = productCategoryId;
    }
}
