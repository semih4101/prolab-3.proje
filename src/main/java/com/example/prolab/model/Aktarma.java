package com.example.prolab.model;

public class Aktarma {
    private String aktarmaId;
    private Durak kaynakDurak;
    private Durak hedefDurak;
    private double mesafe;
    private int sure; // Aktarma süresi (dakika cinsinden)
    private double ucret;

    public Aktarma(String aktarmaId, Durak kaynakDurak, Durak hedefDurak, double mesafe, int sure, double ucret) {
        this.aktarmaId = aktarmaId;
        this.kaynakDurak = kaynakDurak;
        this.hedefDurak = hedefDurak;
        this.mesafe = mesafe;
        this.sure = sure;
        this.ucret = ucret;
    }

    public Aktarma(Durak kaynakDurak, Durak hedefDurak, int sure, double ucret) {
        this.aktarmaId = kaynakDurak.getDurakId() + "_" + hedefDurak.getDurakId();
        this.kaynakDurak = kaynakDurak;
        this.hedefDurak = hedefDurak;
        this.mesafe = kaynakDurak.mesafeHesapla(hedefDurak.getEnlem(), hedefDurak.getBoylam());
        this.sure = sure;
        this.ucret = ucret;
    }

    public String getAktarmaId() {
        return aktarmaId;
    }

    public void setAktarmaId(String aktarmaId) {
        this.aktarmaId = aktarmaId;
    }

    public Durak getKaynakDurak() {
        return kaynakDurak;
    }

    public void setKaynakDurak(Durak kaynakDurak) {
        this.kaynakDurak = kaynakDurak;
    }

    public Durak getHedefDurak() {
        return hedefDurak;
    }

    public void setHedefDurak(Durak hedefDurak) {
        this.hedefDurak = hedefDurak;
    }

    public double getMesafe() {
        return mesafe;
    }

    public void setMesafe(double mesafe) {
        this.mesafe = mesafe;
    }

    public int getSure() {
        return sure;
    }

    public void setSure(int sure) {
        this.sure = sure;
    }

    public double getUcret() {
        return ucret;
    }

    public void setUcret(double ucret) {
        this.ucret = ucret;
    }

    public double aktarmaMesafesiHesapla() {
        return kaynakDurak.mesafeHesapla(hedefDurak.getEnlem(), hedefDurak.getBoylam());
    }
} 