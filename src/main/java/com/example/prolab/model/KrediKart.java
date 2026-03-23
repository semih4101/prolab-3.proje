package com.example.prolab.model;

public class KrediKart extends Odeme {
    private String kartNo;
    private double bakiye;

    public KrediKart(String kartNo, double bakiye) {
        super("Kredi Kartı");
        this.kartNo = kartNo;
        this.bakiye = bakiye;
    }

    public String getKartNo() {
        return kartNo;
    }

    public void setKartNo(String kartNo) {
        this.kartNo = kartNo;
    }

    public double getBakiye() {
        return bakiye;
    }

    public void setBakiye(double bakiye) {
        this.bakiye = bakiye;
    }

    @Override
    public boolean odemeYap(double tutar) {
        if (bakiye >= tutar) {
            bakiye -= tutar;
            return true;
        }
        return false;
    }

    @Override
    public double ekUcretUygula(double tutar) {
        // Kredi kartı için ek ücret uygulanmaz
        return tutar;
    }
} 