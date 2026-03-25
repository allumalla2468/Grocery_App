package com.example.grocery_app.api;

import com.example.grocery_app.model.AddAddressResponse;
import com.example.grocery_app.model.ApiAddress;
import com.example.grocery_app.model.ApiProduct;
import com.example.grocery_app.model.CartResponse;
import com.example.grocery_app.model.LoginResponse;
import com.example.grocery_app.model.OrderHistoryResponse;
import com.example.grocery_app.model.SimpleMessageResponse;
import com.example.grocery_app.model.SingleUserResponse;
import com.example.grocery_app.model.WishlistItem;
import com.example.grocery_app.model.WishlistToggleResponse;
import com.google.gson.JsonObject;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface API {

    @Headers({"Content-type: application/json",
            "Accept:  application/json"})
    @POST("auth/login")
    Call<LoginResponse> loginAuth(@Body JsonObject jsonObject);

    @Multipart
    @POST("auth/signup")
    Call<LoginResponse> create(
            @Part("name") RequestBody name,
            @Part("email") RequestBody email,
            @Part("mobileNumber") RequestBody mobileNumber,
            @Part("password") RequestBody password,
            @Part MultipartBody.Part profileImage
    );


    @GET("product/allproducts")
    Call<List<ApiProduct>> getAllProducts(@Header("Authorization") String token);


    // PRODUCTS
    @GET("product/allproducts")
    Call<List<ApiProduct>> getProductsByCategory(
            @Header("Authorization") String token,
            @Query("category") String category
    );

    // CART
    @POST("cart/add")
    Call<SimpleMessageResponse> addToCart(
            @Header("Authorization") String token,
            @Body JsonObject body
    );

    @GET("cart/user/{userId}")
    Call<CartResponse> getCart(
            @Header("Authorization") String token,
            @Path("userId") String userId
    );

    @POST("cart/update")
    Call<SimpleMessageResponse> updateCartQty(
            @Header("Authorization") String token,
            @Body JsonObject body
    );

    @POST("cart/remove")
    Call<SimpleMessageResponse> removeCartItem(
            @Header("Authorization") String token,
            @Body JsonObject body
    );


    @POST("address/add")
    Call<AddAddressResponse> addAddress(
            @Header("Authorization") String token,
            @Body JsonObject body
    );

    @GET("address/useraddress/{userId}")
    Call<List<ApiAddress>> getUserAddresses(
            @Header("Authorization") String token,
            @Path("userId") String userId
    );


    @POST("order/place")
    Call<SimpleMessageResponse> placeOrder(
            @Header("Authorization") String token,
            @Body JsonObject body
    );


    @GET("order/orderhistory/{userId}")
    Call<OrderHistoryResponse> getOrderHistory(
            @Header("Authorization") String token,
            @Path("userId") String userId
    );


    @GET("auth/singleuser/{userId}")
    Call<SingleUserResponse> getSingleUser(
            @Header("Authorization") String token,
            @Path("userId") String userId
    );


    @GET("product/singleProduct/{id}")
    Call<ApiProduct> getSingleProduct(
            @Header("Authorization") String token,
            @Path("id") String productId);

    // Toggle wishlist (add/remove)
    @POST("wishlist/toggle")
    Call<WishlistToggleResponse> toggleWishlist(
            @Header("Authorization") String token,

            @Body JsonObject body
    );

    // Get wishlist by user
    @GET("wishlist/{userId}")
    Call<List<WishlistItem>> getWishlist(
            @Header("Authorization") String token,
            @Path("userId") String userId
    );


}
