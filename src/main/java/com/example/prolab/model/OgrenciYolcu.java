package com.example.prolab.model;

public class OgrenciYolcu extends Yolcu {
    public OgrenciYolcu(String ad, String soyad) {
        super(ad, soyad, "Öğrenci", 0.5); // Öğrenci için %50 indirim
    }
} 