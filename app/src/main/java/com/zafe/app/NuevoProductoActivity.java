package com.zafe.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NuevoProductoActivity extends AppCompatActivity {
    EditText nuevoInputNombre, nuevoInputCodigoBarras, nuevoInputCantidadStock, nuevoInputStockMinimo, nuevoInputPrecio, nuevoInputVencimiento, nuevoInputProveedor, nuevoInputUbicacion;
    TextView nuevoErrorNombre, nuevoLabelTitulo;
    Button nuevoBtnCancelar, nuevoBtnGuardar;
    ImageView nuevoBtnVolver;

    String idEditar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nuevo_producto);

        nuevoInputNombre = findViewById(R.id.nuevoInputNombre);
        nuevoInputCodigoBarras = findViewById(R.id.nuevoInputCodigoBarras);
        nuevoInputCantidadStock = findViewById(R.id.nuevoInputCantidadStock);
        nuevoInputStockMinimo = findViewById(R.id.nuevoInputStockMinimo);
        nuevoInputPrecio = findViewById(R.id.nuevoInputPrecio);
        nuevoInputVencimiento = findViewById(R.id.nuevoInputVencimiento);
        nuevoInputProveedor = findViewById(R.id.nuevoInputProveedor);
        nuevoInputUbicacion = findViewById(R.id.nuevoInputUbicacion);
        nuevoErrorNombre = findViewById(R.id.nuevoErrorNombre);
        nuevoLabelTitulo = findViewById(R.id.nuevoLabelTitulo);
        nuevoBtnCancelar = findViewById(R.id.nuevoBtnCancelar);
        nuevoBtnGuardar = findViewById(R.id.nuevoBtnGuardar);
        nuevoBtnVolver = findViewById(R.id.nuevoBtnVolver);

        // Si viene con extras, es edición: se precargan los datos y se guarda el id
        if (getIntent().hasExtra("nombre")) {
            idEditar = getIntent().getStringExtra("id");
            nuevoLabelTitulo.setText("Editar producto");
            nuevoInputNombre.setText(getIntent().getStringExtra("nombre"));
            nuevoInputCodigoBarras.setText(getIntent().getStringExtra("codigo"));
            nuevoInputCantidadStock.setText(getIntent().getStringExtra("stock"));
            nuevoInputStockMinimo.setText(getIntent().getStringExtra("minimo"));
            nuevoInputPrecio.setText(getIntent().getStringExtra("precio"));
            nuevoInputVencimiento.setText(getIntent().getStringExtra("vencimiento"));
            nuevoInputProveedor.setText(getIntent().getStringExtra("proveedor"));
            nuevoInputUbicacion.setText(getIntent().getStringExtra("ubicacion"));
        }

        nuevoBtnVolver.setOnClickListener(v -> finish());
        nuevoBtnCancelar.setOnClickListener(v -> finish());

        nuevoBtnGuardar.setOnClickListener(v -> {
            String nombre = nuevoInputNombre.getText().toString().trim();
            if (nombre.isEmpty()) {
                nuevoErrorNombre.setVisibility(View.VISIBLE);
                return;
            }
            nuevoErrorNombre.setVisibility(View.GONE);
            String codigo = nuevoInputCodigoBarras.getText().toString().trim();
            // Solo valida si se escribió algo: el código es opcional, pero si está, debe ser EAN-13
            if (!codigo.isEmpty() && codigo.length() != 13) {
                Toast.makeText(this, "El código debe tener 13 dígitos", Toast.LENGTH_SHORT).show();
                return;
            }
            String vencimientoUi = nuevoInputVencimiento.getText().toString().trim();
            // El vencimiento es opcional, pero si se escribe debe ser dd/mm/aaaa
            if (!vencimientoUi.isEmpty() && ProductoUtil.parseFecha(vencimientoUi) == null) {
                Toast.makeText(this, "El vencimiento debe tener el formato dd/mm/aaaa", Toast.LENGTH_SHORT).show();
                return;
            }

            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setCodigoBarras(codigo);
            producto.setCantidadStock((int)ProductoUtil.parseNumero(nuevoInputCantidadStock.getText().toString()));
            producto.setStockMinimo((int)ProductoUtil.parseNumero(nuevoInputStockMinimo.getText().toString()));
            producto.setPrecioUnitario(ProductoUtil.parseNumero(nuevoInputPrecio.getText().toString()));
            // La UI usa dd/mm/aaaa, la API usa AAAA-MM-DD
            producto.setFechaVencimiento(ProductoUtil.fechaUiAApi(vencimientoUi));
            producto.setProveedor(nuevoInputProveedor.getText().toString().trim());
            producto.setUbicacion(nuevoInputUbicacion.getText().toString().trim());

            // Evita doble guardado si se toca dos veces rápido
            nuevoBtnGuardar.setEnabled(false);

            Call<ResponseBody> llamada;
            // Misma pantalla para crear y editar: cambia solo la llamada
            if (idEditar == null) {
                llamada = ApiCliente.get().crear(producto);
            } else {
                int id = Integer.parseInt(idEditar);
                llamada = ApiCliente.get().editar(id, producto);
            }

            llamada.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    nuevoBtnGuardar.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(NuevoProductoActivity.this, "Producto guardado", Toast.LENGTH_SHORT).show();
                        // CLEAR_TOP evita apilar varios Home al guardar
                        Intent i = new Intent(NuevoProductoActivity.this, HomeActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(i);
                        finish();
                    } else {
                        Toast.makeText(NuevoProductoActivity.this, "Error del servidor (" + response.code() + ")", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    nuevoBtnGuardar.setEnabled(true);
                    Toast.makeText(NuevoProductoActivity.this, "Error al guardar: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}