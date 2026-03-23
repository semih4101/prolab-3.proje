package com.example.prolab.service;

import com.example.prolab.model.*;
import com.example.prolab.utils.RotaHesaplayici;
import com.example.prolab.utils.JsonVeriYukleyici;
import java.util.*;

public class RotaService {
    private static final double MAX_YURUME_MESAFESI = 3.0; // km cinsinden maksimum yürüme mesafesi
    private List<Hat> hatlar;
    private List<Aktarma> aktarmalar;
    private List<Durak> duraklar;
    private Map<String, Durak> durakMap;
    private StringBuilder rotaDetaylari;
    private double taxiAcilisUcreti;
    private double taxiKmUcreti;
    private Taksi taksi;

    public RotaService() {
        this.hatlar = new ArrayList<>();
        this.aktarmalar = new ArrayList<>();
        this.duraklar = new ArrayList<>();
        this.durakMap = new HashMap<>();
        this.rotaDetaylari = new StringBuilder();
    }

    public void veriYukle(List<Hat> hatlar, List<Aktarma> aktarmalar, List<Durak> duraklar) {
        this.hatlar = hatlar;
        this.aktarmalar = aktarmalar;
        this.duraklar = duraklar;
        this.durakMap.clear();
        for (Durak durak : duraklar) {
            this.durakMap.put(durak.getDurakId(), durak);
        }
    }

    public void setTaksiUcretleri(double acilisUcreti, double kmUcreti) {
        this.taxiAcilisUcreti = acilisUcreti;
        this.taxiKmUcreti = kmUcreti;
    }

    public void setDuraklar(List<Durak> duraklar) {
        this.duraklar = duraklar;
        this.durakMap.clear();
        for (Durak durak : duraklar) {
            this.durakMap.put(durak.getDurakId(), durak);
        }
    }

    public void setHatlar(List<Hat> hatlar) {
        this.hatlar = hatlar;
    }

    public void setAktarmalar(List<Aktarma> aktarmalar) {
        this.aktarmalar = aktarmalar;
    }

    public void setTaksi(Taksi taksi) {
        this.taksi = taksi;
    }

    public Durak enYakinDurakBul(double enlem, double boylam) {
        Durak enYakin = null;
        double enKisaMesafe = Double.MAX_VALUE;

        for (Durak durak : duraklar) {
            double mesafe = durak.mesafeHesapla(enlem, boylam);
            if (mesafe < enKisaMesafe) {
                enKisaMesafe = mesafe;
                enYakin = durak;
            }
        }

        return enYakin;
    }

    public RotaSonuc rotaHesapla(double baslangicEnlem, double baslangicBoylam, 
                                double hedefEnlem, double hedefBoylam,
                                Yolcu yolcu, Odeme odemeYontemi) {
        rotaDetaylari = new StringBuilder(); // Her yeni rota hesaplamasında detayları sıfırla
        
        // En yakın durakları bul
        Durak baslangicDurak = enYakinDurakBul(baslangicEnlem, baslangicBoylam);
        Durak hedefDurak = enYakinDurakBul(hedefEnlem, hedefBoylam);

        if (baslangicDurak == null || hedefDurak == null) {
            return null;
        }

        // Başlangıç ve hedef noktalarına yürüme mesafelerini hesapla
        double baslangicMesafe = baslangicDurak.mesafeHesapla(baslangicEnlem, baslangicBoylam);
        double hedefMesafe = hedefDurak.mesafeHesapla(hedefEnlem, hedefBoylam);

        // Taksi gerekip gerekli olup olmadığını kontrol et
        boolean baslangicTaksiGerekli = baslangicMesafe > MAX_YURUME_MESAFESI;
        boolean hedefTaksiGerekli = hedefMesafe > MAX_YURUME_MESAFESI;

        // Rota hesaplayıcıyı oluştur
        RotaHesaplayici rotaHesaplayici = new RotaHesaplayici(hatlar, aktarmalar, durakMap);

        // En kısa rotayı bul
        List<Durak> rota = rotaHesaplayici.enKisaRotaBul(baslangicDurak, hedefDurak);
        if (rota == null) {
            return null;
        }

        // Rota detaylarını oluştur
        double toplamMesafe = baslangicMesafe + hedefMesafe;
        int toplamSure = 0;
        double toplamUcret = 0;

        // Başlangıç noktasından ilk durağa
        if (baslangicTaksiGerekli) {
            double taksiUcreti = taksi.ucretHesapla(baslangicMesafe);
            // Nakit ödeme için %10 indirim
            if (odemeYontemi.getOdemeTipi().equals("Nakit")) {
                taksiUcreti = taksiUcreti * 0.9; // %10 indirim
            }
            toplamUcret += taksiUcreti;
            int taksiSuresi = taksi.sureHesapla(baslangicMesafe);
            toplamSure += taksiSuresi;
            rotaDetaylari.append(String.format("🚖 Başlangıç → %s (Taksi)\n", baslangicDurak.getDurakAdi()));
            rotaDetaylari.append(String.format("   📏 Mesafe: %.1f km\n", baslangicMesafe));
            rotaDetaylari.append(String.format("   ⏳ Süre: %d dk\n", taksiSuresi));
            rotaDetaylari.append(String.format("   💰 Ücret: %.2f TL", taksiUcreti));
            if (odemeYontemi.getOdemeTipi().equals("Nakit")) {
                rotaDetaylari.append(" (Nakit %10 indirim)");
            }
            rotaDetaylari.append("\n\n");
        } else {
            toplamSure += (int)baslangicMesafe * 2; // Her 1 km için 2 dakika yürüme süresi
            rotaDetaylari.append(String.format("🚶 Başlangıç → %s (Yürüyerek)\n", baslangicDurak.getDurakAdi()));
            rotaDetaylari.append(String.format("   📏 Mesafe: %.1f km\n", baslangicMesafe));
            rotaDetaylari.append(String.format("   ⏳ Süre: %d dk\n\n", toplamSure));
        }

        // Duraklar arası yolculuk
        for (int i = 0; i < rota.size() - 1; i++) {
            Durak currentDurak = rota.get(i);
            Durak nextDurak = rota.get(i + 1);
            
            // Durak tipine göre ücret ve süre hesapla
            String durakTipi = currentDurak.getDurakTipi();
            
            // Durak çifti arasındaki mesafeyi JSON'dan al
            double mesafe = 0;
            if (durakTipi.equals("bus")) {
                Double ucret = JsonVeriYukleyici.getOtobusUcreti(currentDurak.getDurakId(), nextDurak.getDurakId());
                Integer sure = JsonVeriYukleyici.getOtobusSuresi(currentDurak.getDurakId(), nextDurak.getDurakId());
                
                if (ucret == null || sure == null) {
                    // Aktarma kontrolü yap
                    if (currentDurak.getTransferStopId() != null && currentDurak.getTransferStopId().equals(nextDurak.getDurakId())) {
                        ucret = currentDurak.getTransferUcret();
                        sure = currentDurak.getTransferSure();
                        mesafe = currentDurak.mesafeHesapla(nextDurak.getEnlem(), nextDurak.getBoylam());
                        rotaDetaylari.append("🔄 Aktarma yapılacak\n");
                    } else {
                        System.err.println("Otobüs ücreti veya süresi bulunamadı ve aktarma yok: " + currentDurak.getDurakId() + " -> " + nextDurak.getDurakId());
                        continue;
                    }
                } else {
                    mesafe = JsonVeriYukleyici.getOtobusMesafe(currentDurak.getDurakId(), nextDurak.getDurakId());
                }
                
                // Yolcu tipine göre indirim uygula
                if (yolcu instanceof OgrenciYolcu) {
                    ucret = ucret * 0.5; // %50 indirim
                } else if (yolcu instanceof YasliYolcu) {
                    ucret = ucret * 0.7; // %30 indirim
                }
                
                toplamUcret += ucret;
                    toplamSure += sure;
                rotaDetaylari.append(String.format("🚌 %s → %s\n", currentDurak.getDurakAdi(), nextDurak.getDurakAdi()));
                rotaDetaylari.append(String.format("   📏 Mesafe: %.1f km\n", mesafe));
                rotaDetaylari.append(String.format("   ⏳ Süre: %d dk\n", sure));
                rotaDetaylari.append(String.format("   💰 Ücret: %.2f TL\n\n", ucret));
            } else if (durakTipi.equals("tram")) {
                Double ucret = JsonVeriYukleyici.getTramvayUcreti(currentDurak.getDurakId(), nextDurak.getDurakId());
                Integer sure = JsonVeriYukleyici.getTramvaySuresi(currentDurak.getDurakId(), nextDurak.getDurakId());
                
                if (ucret == null || sure == null) {
                    // Aktarma kontrolü yap
                    if (currentDurak.getTransferStopId() != null && currentDurak.getTransferStopId().equals(nextDurak.getDurakId())) {
                        ucret = currentDurak.getTransferUcret();
                        sure = currentDurak.getTransferSure();
                        mesafe = currentDurak.mesafeHesapla(nextDurak.getEnlem(), nextDurak.getBoylam());
                        rotaDetaylari.append("🔄 Aktarma yapılacak\n");
                    } else {
                        System.err.println("Tramvay ücreti veya süresi bulunamadı ve aktarma yok: " + currentDurak.getDurakId() + " -> " + nextDurak.getDurakId());
                        continue;
                    }
                } else {
                    mesafe = JsonVeriYukleyici.getTramvayMesafe(currentDurak.getDurakId(), nextDurak.getDurakId());
                }
                
                // Yolcu tipine göre indirim uygula
                if (yolcu instanceof OgrenciYolcu) {
                    ucret = ucret * 0.5; // %50 indirim
                } else if (yolcu instanceof YasliYolcu) {
                    ucret = ucret * 0.7; // %30 indirim
                }
                
                toplamUcret += ucret;
                toplamSure += sure;
                rotaDetaylari.append(String.format("🚊 %s → %s\n", currentDurak.getDurakAdi(), nextDurak.getDurakAdi()));
                rotaDetaylari.append(String.format("   📏 Mesafe: %.1f km\n", mesafe));
                rotaDetaylari.append(String.format("   ⏳ Süre: %d dk\n", sure));
                rotaDetaylari.append(String.format("   💰 Ücret: %.2f TL\n\n", ucret));
            }
            
            toplamMesafe += mesafe;
        }

        // Son duraktan hedef noktaya
        if (hedefTaksiGerekli) {
            double taksiUcreti = taksi.ucretHesapla(hedefMesafe);
            // Nakit ödeme için %10 indirim
            if (odemeYontemi.getOdemeTipi().equals("Nakit")) {
                taksiUcreti = taksiUcreti * 0.9; // %10 indirim
            }
            toplamUcret += taksiUcreti;
            int taksiSuresi = taksi.sureHesapla(hedefMesafe);
            toplamSure += taksiSuresi;
            rotaDetaylari.append(String.format("🚖 %s → Hedef (Taksi)\n", rota.get(rota.size() - 1).getDurakAdi()));
            rotaDetaylari.append(String.format("   📏 Mesafe: %.1f km\n", hedefMesafe));
            rotaDetaylari.append(String.format("   ⏳ Süre: %d dk\n", taksiSuresi));
            rotaDetaylari.append(String.format("   💰 Ücret: %.2f TL", taksiUcreti));
            if (odemeYontemi.getOdemeTipi().equals("Nakit")) {
                rotaDetaylari.append(" (Nakit %10 indirim)");
            }
            rotaDetaylari.append("\n\n");
        } else {
            toplamSure += (int)hedefMesafe * 2; // Her 1 km için 2 dakika yürüme süresi
            rotaDetaylari.append(String.format("🚶 %s → Hedef (Yürüyerek)\n", rota.get(rota.size() - 1).getDurakAdi()));
            rotaDetaylari.append(String.format("   📏 Mesafe: %.1f km\n", hedefMesafe));
            rotaDetaylari.append(String.format("   ⏳ Süre: %d dk\n\n", toplamSure));
        }

        // Ödeme yöntemine göre ek ücret uygula
        toplamUcret = odemeYontemi.ekUcretUygula(toplamUcret);

        return new RotaSonuc(rotaDetaylari.toString(), toplamUcret, toplamSure, toplamMesafe,
                            baslangicTaksiGerekli, hedefTaksiGerekli);
    }

    public RotaSonuc yuruyerekRotaHesapla(double baslangicEnlem, double baslangicBoylam, 
                                         double hedefEnlem, double hedefBoylam,
                                         Yolcu yolcu, Odeme odemeYontemi) {
        rotaDetaylari = new StringBuilder();
        
        // Toplam mesafeyi hesapla
        double toplamMesafe = RotaHesaplayici.mesafeHesapla(baslangicEnlem, baslangicBoylam, hedefEnlem, hedefBoylam);
        
        // Yürüme süresini hesapla (her km için 15 dakika)
        int toplamSure = RotaHesaplayici.yurumeSuresiHesapla(toplamMesafe);
        
        // Yürüme ücreti yok, sadece yolcu tipine göre indirim uygulanmaz
        
        // Rota detaylarını oluştur
        rotaDetaylari.append("🚶 Yürüyerek Gideceğiniz Rota:\n\n");
        rotaDetaylari.append(String.format("Başlangıç → Hedef (Yürüme)\n"));
        rotaDetaylari.append(String.format("📏 Toplam Mesafe: %.1f km\n", toplamMesafe));
        rotaDetaylari.append(String.format("⏳ Toplam Süre: %d dk\n", toplamSure));
        rotaDetaylari.append("💰 Ücret: 0 TL (Yürüme ücretsizdir)\n");
        
        return new RotaSonuc(rotaDetaylari.toString(), 0, toplamSure, toplamMesafe, false, false);
    }

    public RotaSonuc taksiRotaHesapla(double baslangicEnlem, double baslangicBoylam, 
                                     double hedefEnlem, double hedefBoylam,
                                     Yolcu yolcu, Odeme odemeYontemi) {
        rotaDetaylari = new StringBuilder();
        
        // Toplam mesafeyi hesapla
        double toplamMesafe = RotaHesaplayici.mesafeHesapla(baslangicEnlem, baslangicBoylam, hedefEnlem, hedefBoylam);
        
        // Taksi süresini hesapla
        int toplamSure = taksi.sureHesapla(toplamMesafe);
        
        // Taksi ücretini hesapla
        double toplamUcret = taksi.ucretHesapla(toplamMesafe);
        
        // Nakit ödeme için %10 indirim
        if (odemeYontemi.getOdemeTipi().equals("Nakit")) {
            toplamUcret = toplamUcret * 0.9;
        }
        
        // Rota detaylarını oluştur
        rotaDetaylari.append("🚖 Taksi ile Gideceğiniz Rota:\n\n");
        rotaDetaylari.append(String.format("Başlangıç → Hedef (Taksi)\n"));
        rotaDetaylari.append(String.format("📏 Toplam Mesafe: %.1f km\n", toplamMesafe));
        rotaDetaylari.append(String.format("⏳ Toplam Süre: %d dk\n", toplamSure));
        rotaDetaylari.append(String.format("💰 Ücret: %.2f TL", toplamUcret));
        if (odemeYontemi.getOdemeTipi().equals("Nakit")) {
            rotaDetaylari.append(" (Nakit %10 indirim)");
        }
        rotaDetaylari.append("\n");
        
        return new RotaSonuc(rotaDetaylari.toString(), toplamUcret, toplamSure, toplamMesafe, true, true);
    }

    public static class RotaSonuc {
        private String rota;
        private double toplamUcret;
        private int toplamSure;
        private double toplamMesafe;
        private boolean baslangicTaksiGerekli;
        private boolean hedefTaksiGerekli;

        public RotaSonuc(String rota, double toplamUcret, int toplamSure,
                         double toplamMesafe, boolean baslangicTaksiGerekli,
                         boolean hedefTaksiGerekli) {
            this.rota = rota;
            this.toplamUcret = toplamUcret;
            this.toplamSure = toplamSure;
            this.toplamMesafe = toplamMesafe;
            this.baslangicTaksiGerekli = baslangicTaksiGerekli;
            this.hedefTaksiGerekli = hedefTaksiGerekli;
        }

        public String getRota() {
            return rota;
        }

        public double getToplamUcret() {
            return toplamUcret;
        }

        public int getToplamSure() {
            return toplamSure;
        }

        public double getToplamMesafe() {
            return toplamMesafe;
        }

        public boolean isBaslangicTaksiGerekli() {
            return baslangicTaksiGerekli;
        }

        public boolean isHedefTaksiGerekli() {
            return hedefTaksiGerekli;
        }
    }
} 