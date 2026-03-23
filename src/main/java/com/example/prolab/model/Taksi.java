package com.example.prolab.model;

public class Taksi extends Arac {
    private static final double TEMEL_UCRET = 10.0;
    private static final double KM_BASI_UCRET = 4.0;
    private static final int VARSAYILAN_SURE = 5; // Dakika cinsinden

    public Taksi(String aracId) {
        super(aracId, "Taksi", TEMEL_UCRET, KM_BASI_UCRET, VARSAYILAN_SURE);
    }

    @Override
    public double ucretHesapla(double mesafe) {
        return getTemelUcret() + (mesafe * getKmBasiUcret());
    }

    @Override
    public int sureHesapla(double mesafe) {
        // Taksi için süre hesaplama (her 5 km için 10 dakika)
        return (int) (mesafe * 2);
    }

    public void setAcilisUcreti(double acilisUcreti) {
        setTemelUcret(acilisUcreti);
    }

    public void setKmBasiUcret(double kmBasiUcret) {
        super.setKmBasiUcret(kmBasiUcret);
    }
} 