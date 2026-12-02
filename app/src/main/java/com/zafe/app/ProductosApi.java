package com.zafe.app;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

/**
 * Endpoints de la API del TP N.º 1 (api/productos.php).
 * La URL base NO va acá: está en ApiCliente.URL_BASE.
 */
public interface ProductosApi {

    // GET /api/productos.php  -> lista completa
    @GET("api/productos.php")
    Call<List<Producto>> listar();

    // GET /api/productos.php?id=1  -> un producto
    @GET("api/productos.php")
    Call<Producto> obtener(@Query("id") int id);

    // POST /api/productos.php  -> alta (201 si sale bien)
    @POST("api/productos.php")
    Call<ResponseBody> crear(@Body Producto producto);

    // PUT /api/productos.php?id=1  -> editar
    @PUT("api/productos.php")
    Call<ResponseBody> editar(@Query("id") int id, @Body Producto producto);

    // DELETE /api/productos.php?id=1  -> eliminar
    @DELETE("api/productos.php")
    Call<ResponseBody> eliminar(@Query("id") int id);
}