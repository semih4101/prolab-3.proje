package com.example.prolab.model;

public class Otobus extends Arac {
    private static final double TEMEL_UCRET = 3.0;
    private static final double KM_BASI_UCRET = 0.0;
    private static final int VARSAYILAN_SURE = 10; // Dakika cinsinden

    public Otobus(String aracId) {
        super(aracId, "Otobüs", TEMEL_UCRET, KM_BASI_UCRET, VARSAYILAN_SURE);
    }

    @Override
    public double ucretHesapla(double mesafe) {
        // JSON'dan gelen ücreti kullan
        return getTemelUcret();
    }

    @Override
    public int sureHesapla(double mesafe) {
        // JSON'dan gelen süreyi kullan
        return getVarsayilanSure();
    }
} 