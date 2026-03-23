package com.example.prolab.model;

public class Ogrenci extends Yolcu {
    private String ogrenciNo;

    public Ogrenci(String ad, String soyad) {
        super(ad, soyad, "Öğrenci", 0.5); // Öğrenci için %50 indirim
        this.ogrenciNo = "12345"; // Varsayılan öğrenci numarası
    }

    public String getOgrenciNo() {
        return ogrenciNo;
    }

    public void setOgrenciNo(String ogrenciNo) {
        this.ogrenciNo = ogrenciNo;
    }

    @Override
    public double indirimUygula(double ucret) {
        return ucret * 0.5; // %50 indirim
    }
} 