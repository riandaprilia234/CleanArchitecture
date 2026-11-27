package com.rianda.mydrawer;

import java.io.Serializable;

public class TransaksiModel implements Serializable {
    private String kodeTr;
    private String tanggal;
    private double grandTotal;

    public TransaksiModel(String kodeTr, String tanggal, double grandTotal) {
        this.kodeTr = kodeTr;
        this.tanggal = tanggal;
        this.grandTotal = grandTotal;
    }

    public String getKodeTr() { return kodeTr; }
    public String getTanggal() { return tanggal; }
    public double getGrandTotal() { return grandTotal; }
}