package com.example.prolab.model;

public class Genel extends Yolcu {
    public Genel(String ad, String soyad) {
        super(ad, soyad, "Genel", 0.0); // Genel yolcu için indirim yok
    }

    @Override
    public double indirimUygula(double ucret) {
        return ucret; // İndirim yok
    }
} 