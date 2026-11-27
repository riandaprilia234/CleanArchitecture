package com.rianda.teh_kota.data.model;

import com.rianda.teh_kota.data.entity.MenuEntity;

public class CartItem {
    private MenuEntity menu;
    private String catatanTopping;
    private int qty;

    public CartItem(MenuEntity menu, String catatanTopping, int qty) {
        this.menu = menu;
        this.catatanTopping = catatanTopping != null ? catatanTopping : "Normal";
        this.qty = qty;
    }

    public MenuEntity getMenu() {
        return menu;
    }

    public void setMenu(MenuEntity menu) {
        this.menu = menu;
    }

    public String getCatatanTopping() {
        return catatanTopping;
    }

    public void setCatatanTopping(String catatanTopping) {
        this.catatanTopping = catatanTopping;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public double getSubtotal() {
        if (menu == null) return 0.0;
        return menu.getHarga() * qty;
    }
}
