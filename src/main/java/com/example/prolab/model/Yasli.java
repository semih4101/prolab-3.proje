package com.example.prolab.model;

public class Yasli extends Yolcu {
    private int yas;

    public Yasli(String ad, String soyad) {
        super(ad, soyad, "Yaşlı", 0.3); // Yaşlı için %30 indirim
    }

    public Yasli(String ad, String soyad, int yas) {
        super(ad, soyad, "Yaşlı", 0.3); // Yaşlı için %30 indirim
        this.yas = yas;
    }

    public int getYas() {
        return yas;
    }

    public void setYas(int yas) {
        this.yas = yas;
    }

    @Override
    public double indirimUygula(double ucret) {
        return ucret * 0.7; // %30 indirim
    }
} 