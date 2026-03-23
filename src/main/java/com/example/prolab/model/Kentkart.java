package com.example.prolab.model;

public class Kentkart extends Odeme {
    private String kartNo;
    private double bakiye;

    public Kentkart(String kartNo, double bakiye) {
        super("Kentkart");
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
    public boolean odemeYap(double miktar) {
        if (bakiye >= miktar) {
            bakiye -= miktar;
            return true;
        }
        return false;
    }

    @Override
    public double ekUcretUygula(double ucret) {
        return ucret * 0.95; // %5 indirim
    }
} 