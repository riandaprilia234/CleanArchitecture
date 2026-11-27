package com.rianda.teh_kota.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.MenuEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;
import com.rianda.teh_kota.data.entity.UserEntity;
import com.rianda.teh_kota.data.model.CartItem;
import com.rianda.teh_kota.data.repository.MenuRepository;
import com.rianda.teh_kota.data.repository.TransaksiRepository;

import java.util.ArrayList;
import java.util.List;

public class KasirViewModel extends AndroidViewModel {

    private final MenuRepository menuRepository;
    private final TransaksiRepository transaksiRepository;

    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Double> totalTagihan = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> totalQty = new MutableLiveData<>(0);
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("Semua");

    public KasirViewModel(@NonNull Application application) {
        super(application);
        menuRepository = new MenuRepository(application);
        transaksiRepository = new TransaksiRepository(application);
    }

    public LiveData<List<MenuEntity>> getAllMenu() {
        return menuRepository.getAllMenu();
    }

    public LiveData<List<MenuEntity>> getMenuByKategori(String kategori) {
        return menuRepository.getMenuByKategori(kategori);
    }

    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }

    public LiveData<Double> getTotalTagihan() {
        return totalTagihan;
    }

    public LiveData<Integer> getTotalQty() {
        return totalQty;
    }

    public LiveData<String> getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(String category) {
        selectedCategory.setValue(category);
    }

    public void addToCart(MenuEntity menu, String topping) {
        if (menu == null) return;
        List<CartItem> currentList = cartItems.getValue() != null ? new ArrayList<>(cartItems.getValue()) : new ArrayList<>();
        String actualTopping = (topping != null && !topping.trim().isEmpty()) ? topping.trim() : "Normal";

        boolean found = false;
        for (CartItem item : currentList) {
            if (item.getMenu().getId_produk().equals(menu.getId_produk()) &&
                    item.getCatatanTopping().equalsIgnoreCase(actualTopping)) {
                item.setQty(item.getQty() + 1);
                found = true;
                break;
            }
        }

        if (!found) {
            currentList.add(new CartItem(menu, actualTopping, 1));
        }

        cartItems.setValue(currentList);
        recalculateTotals(currentList);
    }

    public void increaseQty(CartItem cartItem) {
        List<CartItem> currentList = cartItems.getValue() != null ? new ArrayList<>(cartItems.getValue()) : new ArrayList<>();
        for (CartItem item : currentList) {
            if (item == cartItem || (item.getMenu().getId_produk().equals(cartItem.getMenu().getId_produk())
                    && item.getCatatanTopping().equalsIgnoreCase(cartItem.getCatatanTopping()))) {
                item.setQty(item.getQty() + 1);
                break;
            }
        }
        cartItems.setValue(currentList);
        recalculateTotals(currentList);
    }

    public void decreaseQty(CartItem cartItem) {
        List<CartItem> currentList = cartItems.getValue() != null ? new ArrayList<>(cartItems.getValue()) : new ArrayList<>();
        CartItem toRemove = null;
        for (CartItem item : currentList) {
            if (item == cartItem || (item.getMenu().getId_produk().equals(cartItem.getMenu().getId_produk())
                    && item.getCatatanTopping().equalsIgnoreCase(cartItem.getCatatanTopping()))) {
                if (item.getQty() > 1) {
                    item.setQty(item.getQty() - 1);
                } else {
                    toRemove = item;
                }
                break;
            }
        }
        if (toRemove != null) {
            currentList.remove(toRemove);
        }
        cartItems.setValue(currentList);
        recalculateTotals(currentList);
    }

    public void removeFromCart(CartItem cartItem) {
        List<CartItem> currentList = cartItems.getValue() != null ? new ArrayList<>(cartItems.getValue()) : new ArrayList<>();
        currentList.remove(cartItem);
        cartItems.setValue(currentList);
        recalculateTotals(currentList);
    }

    public void clearCart() {
        cartItems.setValue(new ArrayList<>());
        totalTagihan.setValue(0.0);
        totalQty.setValue(0);
    }

    private void recalculateTotals(List<CartItem> list) {
        double total = 0.0;
        int qty = 0;
        for (CartItem item : list) {
            total += item.getSubtotal();
            qty += item.getQty();
        }
        totalTagihan.setValue(total);
        totalQty.setValue(qty);
    }

    public void processPayment(
            UserEntity kasir,
            String metodeBayar,
            double uangDiterima,
            TransaksiRepository.InsertCallback callback
    ) {
        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart == null || currentCart.isEmpty()) {
            callback.onError("Keranjang pesanan masih kosong");
            return;
        }

        double total = totalTagihan.getValue() != null ? totalTagihan.getValue() : 0.0;
        if (uangDiterima < total && "Tunai".equalsIgnoreCase(metodeBayar)) {
            callback.onError("Uang diterima kurang dari total tagihan");
            return;
        }

        double kembalian = ("Tunai".equalsIgnoreCase(metodeBayar)) ? (uangDiterima - total) : 0.0;
        long idUser = kasir != null && kasir.getId_user() != null ? kasir.getId_user() : 1L;
        long waktuNow = System.currentTimeMillis();

        TransaksiEntity transaksi = new TransaksiEntity(
                idUser,
                waktuNow,
                metodeBayar,
                total,
                uangDiterima,
                kembalian
        );

        List<DetailTransaksiEntity> detailList = new ArrayList<>();
        for (CartItem item : currentCart) {
            detailList.add(new DetailTransaksiEntity(
                    0L,
                    item.getMenu().getId_produk(),
                    item.getMenu().getNama_menu(),
                    item.getCatatanTopping(),
                    item.getQty(),
                    item.getMenu().getHarga(),
                    item.getSubtotal()
            ));
        }

        transaksiRepository.checkout(transaksi, detailList, callback);
    }
}
