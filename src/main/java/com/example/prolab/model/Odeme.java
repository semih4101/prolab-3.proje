package com.example.prolab.model;

public abstract class Odeme {
    private String odemeTipi;

    public Odeme(String odemeTipi) {
        this.odemeTipi = odemeTipi;
    }

    public String getOdemeTipi() {
        return odemeTipi;
    }

    public void setOdemeTipi(String odemeTipi) {
        this.odemeTipi = odemeTipi;
    }

    public abstract boolean odemeYap(double miktar);
    public abstract double ekUcretUygula(double ucret);
} 