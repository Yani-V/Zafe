package com.zafe.app;

import android.graphics.Color;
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
        h.precio.setText("$" + p.getPrecioUnitario());
        h.vencimiento.setText("Vence: " + vencimiento);
        h.stock.setText("Stock: " + stock + " / mín. " + minimo);
        h.proveedor.setText("Proveedor: " + p.getProveedor());

        String estado = String.valueOf(ProductoUtil.estado(stock, minimo, vencimiento));
        h.estado.setText(estado);

        if (estado.equals("Vencido")) {
            h.estado.setBackgroundResource(R.drawable.bg_badge_vencido);
            h.estado.setTextColor(Color.parseColor("#c0392b"));
        } else if (estado.equals("Stock bajo")) {
            h.estado.setBackgroundResource(R.drawable.bg_badge_stock_bajo);
            h.estado.setTextColor(Color.parseColor("#b7791f"));
        } else {
            h.estado.setBackgroundResource(R.drawable.bg_badge_vigente);
            h.estado.setTextColor(Color.parseColor("#1e8449"));
        }

        h.itemView.setOnClickListener(v -> listener.abrir(p));
    }

    @Override
    public int getItemCount() {
        return visibles.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView nombre, stock, estado, precio, vencimiento, proveedor;

        VH(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.item_nombre);
            stock = itemView.findViewById(R.id.item_stock);
            estado = itemView.findViewById(R.id.item_estado);
            precio = itemView.findViewById(R.id.item_precio);
            vencimiento = itemView.findViewById(R.id.item_vencimiento);
            proveedor = itemView.findViewById(R.id.item_proveedor);
        }
    }
}