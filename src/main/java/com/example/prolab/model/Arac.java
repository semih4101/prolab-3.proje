package com.example.prolab.model;

public abstract class Arac {
    private String aracId;
    private String aracTipi;
    private double temelUcret;
    private double kmBasiUcret;
    private int varsayilanSure;

    public Arac(String aracId, String aracTipi, double temelUcret, double kmBasiUcret, int varsayilanSure) {
        this.aracId = aracId;
        this.aracTipi = aracTipi;
        this.temelUcret = temelUcret;
        this.kmBasiUcret = kmBasiUcret;
        this.varsayilanSure = varsayilanSure;
    }

    public String getAracId() {
        return aracId;
    }

    public void setAracId(String aracId) {
        this.aracId = aracId;
    }

    public String getAracTipi() {
        return aracTipi;
    }

    public void setAracTipi(String aracTipi) {
        this.aracTipi = aracTipi;
    }

    public double getTemelUcret() {
        return temelUcret;
    }

    public void setTemelUcret(double temelUcret) {
        this.temelUcret = temelUcret;
    }

    public double getKmBasiUcret() {
        return kmBasiUcret;
    }

    public void setKmBasiUcret(double kmBasiUcret) {
        this.kmBasiUcret = kmBasiUcret;
    }

    public int getVarsayilanSure() {
        return varsayilanSure;
    }

    public void setVarsayilanSure(int varsayilanSure) {
        this.varsayilanSure = varsayilanSure;
    }

    public abstract double ucretHesapla(double mesafe);
    public abstract int sureHesapla(double mesafe);
} 