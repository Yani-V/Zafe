package com.zafe.app;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Único lugar donde está la URL base de la API.
 * Para apuntar a otra instalación del backend, se cambia solo URL_BASE.
 * Tiene que terminar en "/".
 */
public class ApiCliente {

    public static final String URL_BASE = "https://zafe-app-upso-g20.onrender.com/";

    private static ProductosApi api;

    private ApiCliente() { }

    public static ProductosApi get() {
        if (api == null) {
            // El servicio gratuito de Render se duerme: la primera respuesta
            // puede tardar 50 segundos o más, por eso los tiempos largos.
            OkHttpClient cliente = new OkHttpClient.Builder()
                    .connectTimeout(90, TimeUnit.SECONDS)
                    .readTimeout(90, TimeUnit.SECONDS)
                    .writeTimeout(90, TimeUnit.SECONDS)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .client(cliente)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            api = retrofit.create(ProductosApi.class);
        }
        return api;
    }
}
