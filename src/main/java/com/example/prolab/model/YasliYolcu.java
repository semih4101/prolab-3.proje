package com.example.prolab.model;

public class YasliYolcu extends Yolcu {
    public YasliYolcu(String ad, String soyad) {
        super(ad, soyad, "Yaşlı", 0.3); // Yaşlı için %30 indirim
    }
} 