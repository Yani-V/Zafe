package com.zafe.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.VH> {

    public interface AlHacerClic {
        void abrir(Producto p);
    }

    private final AlHacerClic listener;
    // todos = lista completa de la API. visibles = la que se muestra según el buscador
    private final List<Producto> todos = new ArrayList<>();
    private final List<Producto> visibles = new ArrayList<>();

    public ProductoAdapter(AlHacerClic listener) {
        this.listener = listener;
    }

    public void setProductos(List<Producto> lista) {
        todos.clear();
        todos.addAll(lista);
        visibles.clear();
        visibles.addAll(lista);
        notifyDataSetChanged();
    }

    // Filtra sin pedirle nada a la API: busca por nombre o código, sin importar mayúsculas
    public void filtrar(String texto) {
        String q = texto == null ? "" : texto.trim().toLowerCase(Locale.getDefault());
        visibles.clear();
        for (Producto p : todos) {
            String nombre = p.getNombre() == null ? "" : p.getNombre().toLowerCase(Locale.getDefault());
            String codigo = p.getCodigoBarras() == null ? "" : p.getCodigoBarras().toLowerCase(Locale.getDefault());
            if (q.isEmpty() || nombre.contains(q) || codigo.contains(q)) {
                visibles.add(p);
            }
        }
        notifyDataSetChanged();
    }

    public List<Producto> getTodos() {
        return todos;
    }

    public int cantidadVisibles() {
        return visibles.size();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Producto p = visibles.get(position);
        String stock = String.valueOf(p.getCantidadStock());
        String minimo = String.valueOf(p.getStockMinimo());
        String vencimiento = ProductoUtil.fechaApiAUi(p.getFechaVencimiento());

        h.nombre.setText(p.getNombre());
        h.stock.setText("Stock: " + stock);
        h.estado.setText(String.valueOf(ProductoUtil.estado(stock, minimo, vencimiento)));
        h.itemView.setOnClickListener(v -> listener.abrir(p));
    }

    @Override
    public int getItemCount() {
        return visibles.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView nombre, stock, estado;

        VH(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.item_nombre);
            stock = itemView.findViewById(R.id.item_stock);
            estado = itemView.findViewById(R.id.item_estado);
        }
    }
}