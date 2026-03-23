package com.example.prolab.model;

import java.util.ArrayList;
import java.util.List;

public class Durak {
    private String durakId;
    private String durakAdi;
    private double enlem;
    private double boylam;
    private String durakTipi; // "bus" veya "tram"
    private boolean sonDurak;
    private List<SonrakiDurak> sonrakiDuraklar;
    private String transferStopId;
    private int transferSure;
    private double transferUcret;

    public Durak(String durakId, String durakAdi, double enlem, double boylam, String durakTipi) {
        this.durakId = durakId;
        this.durakAdi = durakAdi;
        this.enlem = enlem;
        this.boylam = boylam;
        this.durakTipi = durakTipi;
        this.sonrakiDuraklar = new ArrayList<>();
    }

    public String getDurakId() {
        return durakId;
    }

    public void setDurakId(String durakId) {
        this.durakId = durakId;
    }

    public String getDurakAdi() {
        return durakAdi;
    }

    public void setDurakAdi(String durakAdi) {
        this.durakAdi = durakAdi;
    }

    public double getEnlem() {
        return enlem;
    }

    public void setEnlem(double enlem) {
        this.enlem = enlem;
    }

    public double getBoylam() {
        return boylam;
    }

    public void setBoylam(double boylam) {
        this.boylam = boylam;
    }

    public String getDurakTipi() {
        return durakTipi;
    }

    public void setDurakTipi(String durakTipi) {
        this.durakTipi = durakTipi;
    }

    public boolean isSonDurak() {
        return sonDurak;
    }

    public void setSonDurak(boolean sonDurak) {
        this.sonDurak = sonDurak;
    }

    public List<SonrakiDurak> getSonrakiDuraklar() {
        return sonrakiDuraklar;
    }

    public void sonrakiDurakEkle(String sonrakiDurakId, double mesafe, int sure, double ucret) {
        sonrakiDuraklar.add(new SonrakiDurak(sonrakiDurakId, mesafe, sure, ucret));
    }

    public String getTransferStopId() {
        return transferStopId;
    }

    public void setTransferStopId(String transferStopId) {
        this.transferStopId = transferStopId;
    }

    public int getTransferSure() {
        return transferSure;
    }

    public void setTransferSure(int transferSure) {
        this.transferSure = transferSure;
    }

    public double getTransferUcret() {
        return transferUcret;
    }

    public void setTransferUcret(double transferUcret) {
        this.transferUcret = transferUcret;
    }

    public void aktarmaBilgisiEkle(String transferStopId, int transferSure, double transferUcret) {
        this.transferStopId = transferStopId;
        this.transferSure = transferSure;
        this.transferUcret = transferUcret;
        System.out.println("Durak " + durakId + " için aktarma bilgisi eklendi: " + transferStopId);
    }

    public double mesafeHesapla(double hedefEnlem, double hedefBoylam) {
        // Haversine formülü ile iki nokta arası mesafe hesaplama
        double R = 6371; // Dünya'nın yarıçapı (km)
        double dLat = Math.toRadians(hedefEnlem - this.enlem);
        double dLon = Math.toRadians(hedefBoylam - this.boylam);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(this.enlem)) * Math.cos(Math.toRadians(hedefEnlem)) *
                Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }

    public static class SonrakiDurak {
        private String durakId;
        private double mesafe;
        private int sure;
        private double ucret;

        public SonrakiDurak(String durakId, double mesafe, int sure, double ucret) {
            this.durakId = durakId;
            this.mesafe = mesafe;
            this.sure = sure;
            this.ucret = ucret;
        }

        public String getDurakId() {
            return durakId;
        }

        public double getMesafe() {
            return mesafe;
        }

        public int getSure() {
            return sure;
        }

        public double getUcret() {
            return ucret;
        }
    }
} 