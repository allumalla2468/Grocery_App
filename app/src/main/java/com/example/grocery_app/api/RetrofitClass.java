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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClass {

    //    public static String PRE_ROOT_URL = "https://e-commerce-1-7acq.onrender.com/api/auth/";
    public static String PRE_ROOT_URL = "https://e-commerce-1-7acq.onrender.com/api/";

    private static RetrofitClass retrofitClass;
    private Retrofit retrofit;

    private RetrofitClass(String rootUrl) {
        Gson gson = new GsonBuilder().setLenient().create();
        retrofit = new Retrofit.Builder().baseUrl(rootUrl).addConverterFactory(GsonConverterFactory.create(gson)).client(getUnsafeOkHttpClient()).build();
    }

    private static OkHttpClient getUnsafeOkHttpClient() {
        try {
            // Create a trust manager that does not validate certificate chains
            final TrustManager[] trustAllCerts = new TrustManager[]{new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) throws java.security.cert.CertificateException {

                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) throws java.security.cert.CertificateException {

                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[]{};
                }
            }};

            // Install the all-trusting trust manager
            final SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, trustAllCerts, new SecureRandom());
            // Create an ssl socket factory with our all-trusting manager
            final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            OkHttpClient.Builder builder = new OkHttpClient.Builder();

            builder.sslSocketFactory(sslSocketFactory);
            builder.hostnameVerifier(new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            });

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            // set your desired log level
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);
            builder.addInterceptor(logging);

            OkHttpClient okHttpClient = builder.readTimeout(2, TimeUnit.MINUTES)
                    .connectTimeout(2, TimeUnit.MINUTES).build();


            return okHttpClient;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static RetrofitClass getRetrofit() {
        if (retrofitClass == null) {
            retrofitClass = new RetrofitClass(PRE_ROOT_URL);
        }
        return retrofitClass;
    }

    public void loginAuth(Callback<LoginResponse> cb, JsonObject jsonObject) {
        API apiService = retrofit.create(API.class);
        Call<LoginResponse> call = apiService.loginAuth(jsonObject);
        call.enqueue(cb);
    }

    public void create(Callback<LoginResponse> cb,
                       RequestBody name,
                       RequestBody email,
                       RequestBody mobileNumber,
                       RequestBody password,
                       MultipartBody.Part profileImage) {

        API apiService = retrofit.create(API.class);
        Call<LoginResponse> call = apiService.create(name, email, mobileNumber, password, profileImage);
        call.enqueue(cb);
    }

    public void getAllProducts(String token, Callback<List<ApiProduct>> cb) {
        API apiService = retrofit.create(API.class);
        apiService.getAllProducts(token).enqueue(cb);
    }

    public void getProductsByCategory(String token, Callback<List<ApiProduct>> cb, String category) {
        API apiService = retrofit.create(API.class);
        apiService.getProductsByCategory(token, category).enqueue(cb);
    }

    // CART
    public void addToCart(String token, Callback<SimpleMessageResponse> cb, JsonObject body) {
        API apiService = retrofit.create(API.class);
        apiService.addToCart(token, body).enqueue(cb);
    }

    public void getCart(String token, Callback<CartResponse> cb, String userId) {
        API apiService = retrofit.create(API.class);
        apiService.getCart(token, userId).enqueue(cb);
    }

    public void updateCartQty(String token, Callback<SimpleMessageResponse> cb, JsonObject body) {
        API apiService = retrofit.create(API.class);
        apiService.updateCartQty(token, body).enqueue(cb);
    }

    public void removeCartItem(String token, Callback<SimpleMessageResponse> cb, JsonObject body) {
        API apiService = retrofit.create(API.class);
        apiService.removeCartItem(token, body).enqueue(cb);
    }


    public void addAddress(String token, Callback<AddAddressResponse> cb, JsonObject body) {
        API apiService = retrofit.create(API.class);
        apiService.addAddress(token, body).enqueue(cb);
    }

    public void getUserAddresses(String token, Callback<List<ApiAddress>> cb, String userId) {
        API apiService = retrofit.create(API.class);
        apiService.getUserAddresses(token, userId).enqueue(cb);
    }


    public void placeOrder(String token, Callback<SimpleMessageResponse> cb, JsonObject body) {
        API apiService = retrofit.create(API.class);
        apiService.placeOrder(token, body).enqueue(cb);
    }

    public void getOrderHistory(String token, Callback<OrderHistoryResponse> cb, String userId) {
        API apiService = retrofit.create(API.class);
        apiService.getOrderHistory(token, userId).enqueue(cb);
    }


    public void getSingleUser(String token, Callback<SingleUserResponse> cb, String userId) {
        API apiService = retrofit.create(API.class);
        apiService.getSingleUser(token, userId).enqueue(cb);
    }


    public void getSingleProduct(String token, Callback<ApiProduct> cb, String userId) {
        API apiService = retrofit.create(API.class);
        apiService.getSingleProduct(token, userId).enqueue(cb);
    }

    public void toggleWishlist(String token,
                               Callback<WishlistToggleResponse> cb,
                               JsonObject body) {
        API apiService = retrofit.create(API.class);
        apiService.toggleWishlist(token, body).enqueue(cb);
    }

    public void getWishlist(
            String token,
            String userId,
            Callback<List<WishlistItem>> callback
    ) {
        API apiService = retrofit.create(API.class);

        apiService.getWishlist(token, userId).enqueue(callback);
    }


}