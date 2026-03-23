package com.example.prolab.model;

public class Nakit extends Odeme {
    private double miktar;

    public Nakit(double miktar) {
        super("Nakit");
        this.miktar = miktar;
    }

    public double getMiktar() {
        return miktar;
    }

    public void setMiktar(double miktar) {
        this.miktar = miktar;
    }

    @Override
    public boolean odemeYap(double tutar) {
        if (miktar >= tutar) {
            miktar -= tutar;
            return true;
        }
        return false;
    }

    @Override
    public double ekUcretUygula(double ucret) {
        return ucret; // Nakit ödemede ek ücret yok
    }
} 