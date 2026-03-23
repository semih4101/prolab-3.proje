package com.example.prolab.model;

import java.util.ArrayList;
import java.util.List;

public class Hat {
    private String hatId;
    private String hatTipi; // "bus" veya "tram"
    private List<Durak> duraklar;
    private List<Double> mesafeler; // Duraklar arası mesafeler (km)
    private List<Integer> sureler; // Duraklar arası süreler (dakika)

    public Hat(String hatId, String hatTipi, List<Durak> duraklar, List<Double> mesafeler, List<Integer> sureler) {
        this.hatId = hatId;
        this.hatTipi = hatTipi;
        this.duraklar = duraklar;
        this.mesafeler = mesafeler;
        this.sureler = sureler;
    }

    public String getHatId() {
        return hatId;
    }

    public void setHatId(String hatId) {
        this.hatId = hatId;
    }

    public String getHatTipi() {
        return hatTipi;
    }

    public void setHatTipi(String hatTipi) {
        this.hatTipi = hatTipi;
    }

    public List<Durak> getDuraklar() {
        return duraklar;
    }

    public void setDuraklar(List<Durak> duraklar) {
        this.duraklar = duraklar;
    }

    public List<Double> getMesafeler() {
        return mesafeler;
    }

    public void setMesafeler(List<Double> mesafeler) {
        this.mesafeler = mesafeler;
    }

    public List<Integer> getSureler() {
        return sureler;
    }

    public void setSureler(List<Integer> sureler) {
        this.sureler = sureler;
    }

    public Durak getDurak(int index) {
        return duraklar.get(index);
    }

    public double getMesafe(int index) {
        if (index < 0 || index >= mesafeler.size()) {
            return 0.0; // Geçersiz indeks için 0 döndür
        }
        return mesafeler.get(index);
    }

    public int getSure(int index) {
        if (index < 0 || index >= sureler.size()) {
            return 0; // Geçersiz indeks için 0 döndür
        }
        return sureler.get(index);
    }

    public int getDurakSayisi() {
        return duraklar.size();
    }

    public void durakEkle(Durak durak) {
        if (!duraklar.isEmpty()) {
            Durak sonDurak = duraklar.get(duraklar.size() - 1);
            Durak.SonrakiDurak sonrakiDurak = sonDurak.getSonrakiDuraklar().stream()
                .filter(d -> d.getDurakId().equals(durak.getDurakId()))
                .findFirst()
                .orElse(null);
            
            if (sonrakiDurak != null) {
                mesafeler.add(sonrakiDurak.getMesafe());
                sureler.add(sonrakiDurak.getSure());
            }
        }
        duraklar.add(durak);
    }

    public double toplamMesafeHesapla() {
        return mesafeler.stream().mapToDouble(Double::doubleValue).sum();
    }

    public int toplamSureHesapla() {
        return sureler.stream().mapToInt(Integer::intValue).sum();
    }
} 