package com.zafe.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleProductoActivity extends AppCompatActivity {
    TextView txtNombreDetalle, txtEstado, txtAlerta, txtStock, txtStockMinimo, txtCodigo, txtPrecio, txtVencimiento, txtProveedor, txtUbicacion;
    ImageView btnVolver;
    Button btnEliminarr, btnEditar;
    String idProducto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_producto);

        txtNombreDetalle = findViewById(R.id.txtNombreDetalle);
        txtAlerta = findViewById(R.id.txtAlerta);
        txtEstado = findViewById(R.id.txtEstado);
        txtStock = findViewById(R.id.txtStock);
        txtStockMinimo = findViewById(R.id.txtStockMinimo);
        txtCodigo = findViewById(R.id.txtCodigo);
        txtPrecio = findViewById(R.id.txtPrecio);
        txtVencimiento = findViewById(R.id.txtVencimiento);
        txtProveedor = findViewById(R.id.txtProveedor);
        txtUbicacion = findViewById(R.id.txtUbicacion);
        btnVolver = findViewById(R.id.btnVolver);
        btnEliminarr = findViewById(R.id.btnEliminarr);
        btnEditar = findViewById(R.id.btnEditar);

        // El detalle no pide nada a la API: usa los extras que le mandó el Home
        Intent intent = getIntent();
        idProducto = intent.getStringExtra("id");
        String nombre = intent.getStringExtra("nombre");
        if (nombre != null) {
            txtNombreDetalle.setText(nombre);
            txtCodigo.setText(intent.getStringExtra("codigo"));
            txtStock.setText(intent.getStringExtra("stock"));
            txtStockMinimo.setText(intent.getStringExtra("minimo"));
            txtPrecio.setText(intent.getStringExtra("precio"));
            txtVencimiento.setText(intent.getStringExtra("vencimiento"));
            txtProveedor.setText(intent.getStringExtra("proveedor"));
            txtUbicacion.setText(intent.getStringExtra("ubicacion"));

            String vencimiento = intent.getStringExtra("vencimiento");
            String estado = ProductoUtil.estado(intent.getStringExtra("stock"), intent.getStringExtra("minimo"), vencimiento);
            ProductoUtil.aplicarEstado(txtEstado, estado);

            // Solo muestra la alerta si está vencido, con cuántos días
            if (ProductoUtil.VENCIDO.equals(estado)) {
                long dias = ProductoUtil.diasVencido(ProductoUtil.parseFecha(vencimiento));
                txtAlerta.setText("Venció el " + vencimiento + ", hace " + dias + (dias == 1 ? " día." : " días."));
                txtAlerta.setVisibility(View.VISIBLE);
            } else {
                txtAlerta.setVisibility(View.GONE);
            }
        }

        btnVolver.setOnClickListener(v -> finish());

        btnEliminarr.setOnClickListener(v -> {
            // Evita doble borrado si se toca dos veces rápido
            btnEliminarr.setEnabled(false);
            int id = 0;
            try {
                id = Integer.parseInt(idProducto);
            } catch (Exception e) {
                Toast.makeText(this, "ID inválido", Toast.LENGTH_SHORT).show();
                btnEliminarr.setEnabled(true);
                return;
            }

            ApiCliente.get().eliminar(id).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(DetalleProductoActivity.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                        // Al volver al Home, onResume recarga la lista y ya no aparece
                        finish();
                    } else {
                        btnEliminarr.setEnabled(true);
                        Toast.makeText(DetalleProductoActivity.this, "Error al eliminar: " + response.code(), Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    btnEliminarr.setEnabled(true);
                    Toast.makeText(DetalleProductoActivity.this, "Error al eliminar: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        btnEditar.setOnClickListener(v -> {
            // Reutiliza los mismos extras: NuevoProductoActivity detecta que es edición
            Intent i = new Intent(DetalleProductoActivity.this, NuevoProductoActivity.class);
            i.putExtras(intent.getExtras() != null ? intent.getExtras() : new Bundle());
            startActivity(i);
        });
    }
}