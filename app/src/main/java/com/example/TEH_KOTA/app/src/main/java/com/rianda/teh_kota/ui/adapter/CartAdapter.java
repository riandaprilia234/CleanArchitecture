package com.rianda.teh_kota.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.model.CartItem;
import com.rianda.teh_kota.util.FormatHelper;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface CartActionListener {
        void onIncrease(CartItem item);
        void onDecrease(CartItem item);
        void onRemove(CartItem item);
    }

    private List<CartItem> cartItems = new ArrayList<>();
    private final CartActionListener listener;

    public CartAdapter(CartActionListener listener) {
        this.listener = listener;
    }

    public void setCartItems(List<CartItem> items) {
        this.cartItems = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvItemName;
        private final TextView tvItemNote;
        private final TextView tvItemSubtotal;
        private final TextView tvQty;
        private final ImageButton btnMinus;
        private final ImageButton btnPlus;
        private final ImageButton btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvCartItemName);
            tvItemNote = itemView.findViewById(R.id.tvCartItemNote);
            tvItemSubtotal = itemView.findViewById(R.id.tvCartItemSubtotal);
            tvQty = itemView.findViewById(R.id.tvCartQty);
            btnMinus = itemView.findViewById(R.id.btnCartMinus);
            btnPlus = itemView.findViewById(R.id.btnCartPlus);
            btnDelete = itemView.findViewById(R.id.btnCartDelete);
        }

        public void bind(CartItem item, CartActionListener listener) {
            tvItemName.setText(item.getMenu().getNama_menu());

            String note = item.getCatatanTopping();
            if (note != null && !note.trim().isEmpty() && !note.equalsIgnoreCase("Normal")) {
                tvItemNote.setVisibility(View.VISIBLE);
                tvItemNote.setText(note);
            } else {
                tvItemNote.setVisibility(View.GONE);
            }

            tvItemSubtotal.setText(FormatHelper.formatRupiah(item.getSubtotal()));
            tvQty.setText(String.valueOf(item.getQty()));

            btnPlus.setOnClickListener(v -> {
                if (listener != null) listener.onIncrease(item);
            });

            btnMinus.setOnClickListener(v -> {
                if (listener != null) listener.onDecrease(item);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onRemove(item);
            });
        }
    }
}
