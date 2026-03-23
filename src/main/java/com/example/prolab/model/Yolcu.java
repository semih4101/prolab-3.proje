package com.example.prolab.model;

public abstract class Yolcu {
    private String ad;
    private String soyad;
    protected String yolcuTipi;
    protected double indirimOrani;

    public Yolcu(String ad, String soyad, String yolcuTipi, double indirimOrani) {
        this.ad = ad;
        this.soyad = soyad;
        this.yolcuTipi = yolcuTipi;
        this.indirimOrani = indirimOrani;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getYolcuTipi() {
        return yolcuTipi;
    }

    public double getIndirimOrani() {
        return indirimOrani;
    }

    public void setIndirimOrani(double indirimOrani) {
        this.indirimOrani = indirimOrani;
    }

    public double indirimUygula(double ucret) {
        return ucret * (1 - indirimOrani);
    }
} 