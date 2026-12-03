package com.zafe.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {
    Button home_btnSalirZafe;
    TextView home_btnProductoZafe, home_numProductosZafe, home_numStockBajoZafe,
            home_numVencidosZafe, home_mensaje;
    EditText home_buscarZafe;
    RecyclerView home_listaProductos;
    ProgressBar home_progreso;

    ProductoAdapter adapter;
    Call<List<Producto>> llamada;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        home_btnSalirZafe = findViewById(R.id.home_btnSalirZafe);
        home_btnProductoZafe = findViewById(R.id.home_btnProductoZafe);
        home_buscarZafe = findViewById(R.id.home_buscarZafe);
        home_numProductosZafe = findViewById(R.id.home_numProductosZafe);
        home_numStockBajoZafe = findViewById(R.id.home_numStockBajoZafe);
        home_numVencidosZafe = findViewById(R.id.home_numVencidosZafe);
        home_listaProductos = findViewById(R.id.home_listaProductos);
        home_progreso = findViewById(R.id.home_progreso);
        home_mensaje = findViewById(R.id.home_mensaje);

        adapter = new ProductoAdapter(this::abrirDetalle);
        home_listaProductos.setLayoutManager(new LinearLayoutManager(this));
        home_listaProductos.setAdapter(adapter);

        home_btnSalirZafe.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, IniciarActivity.class));
            finish();
        });

        home_btnProductoZafe.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, NuevoProductoActivity.class)));

        // El buscador filtra en vivo, sin pedirle nada a la API
        home_buscarZafe.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                adapter.filtrar(s.toString());
                mostrarVacioSiHaceFalta();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // Al volver al Home se pide la lista de nuevo, así se ve lo agregado, editado o borrado
    @Override
    protected void onResume() {
        super.onResume();
        cargarProductos();
    }

    // Cancela la llamada si se sale de la pantalla, para no filtrar memoria ni actualizar vistas muertas
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (llamada != null) {
            llamada.cancel();
        }
    }

    private void cargarProductos() {
        home_progreso.setVisibility(View.VISIBLE);
        home_mensaje.setVisibility(View.GONE);

        llamada = ApiCliente.get().listar();
        llamada.enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> call, Response<List<Producto>> response) {
                home_progreso.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setProductos(response.body());
                    adapter.filtrar(home_buscarZafe.getText().toString());
                    actualizarContadores();
                    mostrarVacioSiHaceFalta();
                } else {
                    mostrarMensaje(mensajeDeLaApi(response));
                }
            }

            @Override
            public void onFailure(Call<List<Producto>> call, Throwable t) {
                // Si la llamada fue cancelada a propósito, no mostramos error
                if (call.isCanceled()) {
                    return;
                }
                home_progreso.setVisibility(View.GONE);
                // IOException = problema de red / servidor dormido (Render)
                if (t instanceof IOException) {
                    mostrarMensaje("Sin conexión o el servidor no responde. Revisá internet e intentá de nuevo en unos segundos.");
                } else {
                    mostrarMensaje("No se pudieron leer los productos.");
                }
            }
        });
    }

    // Devuelve el mensaje de error que mandó la API ({"error": "..."}) o uno genérico
    private String mensajeDeLaApi(Response<?> response) {
        String mensaje = "Error del servidor (" + response.code() + ")";
        try {
            if (response.errorBody() != null) {
                JsonObject json = JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
                if (json.has("error")) {
                    mensaje = json.get("error").getAsString();
                }
            }
        } catch (Exception ignorada) {
            // se queda con el mensaje genérico
        }
        return mensaje;
    }

    // Los contadores cuentan todos los productos, aunque el buscador esconda alguno
    private void actualizarContadores() {
        int vencidos = 0;
        int stockBajo = 0;
        List<Producto> todos = adapter.getTodos();

        for (Producto p : todos) {
            String stock = String.valueOf(p.getCantidadStock());
            String minimo = String.valueOf(p.getStockMinimo());
            String vencimiento = ProductoUtil.fechaApiAUi(p.getFechaVencimiento());

            if (ProductoUtil.VENCIDO.equals(ProductoUtil.estado(stock, minimo, vencimiento))) {
                vencidos++;
            }
            if (ProductoUtil.stockBajo(stock, minimo)) {
                stockBajo++;
            }
        }

        home_numProductosZafe.setText(String.valueOf(todos.size()));
        home_numStockBajoZafe.setText(String.valueOf(stockBajo));
        home_numVencidosZafe.setText(String.valueOf(vencidos));
    }

    private void mostrarMensaje(String texto) {
        home_mensaje.setText(texto);
        home_mensaje.setVisibility(View.VISIBLE);
    }

    private void mostrarVacioSiHaceFalta() {
        if (adapter.cantidadVisibles() == 0) {
            mostrarMensaje("No hay productos para mostrar.");
        } else {
            home_mensaje.setVisibility(View.GONE);
        }
    }

    // Se mandan los mismos extras de siempre; el Detalle los usa para mostrar el producto
    private void abrirDetalle(Producto p) {
        Intent i = new Intent(HomeActivity.this, DetalleProductoActivity.class);
        i.putExtra("id", String.valueOf(p.getId()));
        i.putExtra("nombre", p.getNombre());
        i.putExtra("codigo", p.getCodigoBarras());
        i.putExtra("stock", String.valueOf(p.getCantidadStock()));
        i.putExtra("minimo", String.valueOf(p.getStockMinimo()));
        i.putExtra("precio", String.valueOf(p.getPrecioUnitario()));
        i.putExtra("vencimiento", ProductoUtil.fechaApiAUi(p.getFechaVencimiento()));
        i.putExtra("proveedor", p.getProveedor());
        i.putExtra("ubicacion", p.getUbicacion());
        startActivity(i);
    }
}