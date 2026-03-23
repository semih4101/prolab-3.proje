package com.example.prolab.utils;

import com.example.prolab.model.*;
import java.util.*;

public class RotaHesaplayici {
    private static final double YURUME_HIZI = 5.0; // km/saat
    private static final double MAX_YURUME_MESAFESI = 3.0; // km
    private List<Hat> hatlar;
    private List<Aktarma> aktarmalar;
    private Map<String, Durak> durakMap;

    public RotaHesaplayici(List<Hat> hatlar, List<Aktarma> aktarmalar, Map<String, Durak> durakMap) {
        this.hatlar = hatlar;
        this.aktarmalar = aktarmalar;
        this.durakMap = durakMap;
    }

    public static class RotaNode implements Comparable<RotaNode> {
        private Durak durak;
        private RotaNode parent;
        private double gCost; // Başlangıçtan bu noktaya maliyet
        private double hCost; // Bu noktadan hedefe tahmini maliyet
        private double fCost; // Toplam maliyet

        public RotaNode(Durak durak, RotaNode parent, double gCost, double hCost) {
            this.durak = durak;
            this.parent = parent;
            this.gCost = gCost;
            this.hCost = hCost;
            this.fCost = gCost + hCost;
        }

        public Durak getDurak() {
            return durak;
        }

        public RotaNode getParent() {
            return parent;
        }

        public void setParent(RotaNode parent) {
            this.parent = parent;
        }

        public double getGCost() {
            return gCost;
        }

        public void setGCost(double gCost) {
            this.gCost = gCost;
            this.fCost = gCost + hCost;
        }

        public double getHCost() {
            return hCost;
        }

        public double getFCost() {
            return fCost;
        }

        public void setFCost(double fCost) {
            this.fCost = fCost;
        }

        @Override
        public int compareTo(RotaNode other) {
            return Double.compare(this.fCost, other.fCost);
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof RotaNode) {
                return this.durak.getDurakId().equals(((RotaNode) obj).durak.getDurakId());
            }
            return false;
        }

        @Override
        public int hashCode() {
            return durak.getDurakId().hashCode();
        }
    }

    public List<Durak> enKisaRotaBul(Durak baslangic, Durak hedef) {
        PriorityQueue<RotaNode> acikListe = new PriorityQueue<>();
        Set<Durak> kapaliListe = new HashSet<>();
        Map<Durak, RotaNode> dugumler = new HashMap<>();

        RotaNode baslangicNode = new RotaNode(baslangic, null, 0, hesaplaTahminiMaliyet(baslangic, hedef));
        acikListe.add(baslangicNode);
        dugumler.put(baslangic, baslangicNode);

        while (!acikListe.isEmpty()) {
            RotaNode mevcut = acikListe.poll();
            
            if (mevcut.getDurak().equals(hedef)) {
                return rotaOlustur(mevcut);
            }

            kapaliListe.add(mevcut.getDurak());

            // Komşu durakları bul
            List<Durak> komsular = komsuDuraklariBul(mevcut.getDurak());
            
            for (Durak komsu : komsular) {
                if (kapaliListe.contains(komsu)) {
                    continue;
                }

                double yeniGCost = mevcut.getGCost() + hesaplaMaliyet(mevcut.getDurak(), komsu);
                RotaNode komsuNode = dugumler.get(komsu);

                if (komsuNode == null) {
                    komsuNode = new RotaNode(komsu, mevcut, yeniGCost, hesaplaTahminiMaliyet(komsu, hedef));
                    dugumler.put(komsu, komsuNode);
                    acikListe.add(komsuNode);
                } else if (yeniGCost < komsuNode.getGCost()) {
                    komsuNode.setParent(mevcut);
                    komsuNode.setGCost(yeniGCost);
                    komsuNode.setFCost(yeniGCost + komsuNode.getHCost());
                }
            }
        }

        return null;
    }

    private List<Durak> komsuDuraklariBul(Durak durak) {
        List<Durak> komsular = new ArrayList<>();
        
        // Durağın sonraki duraklarını ekle
        for (Durak.SonrakiDurak sonrakiDurak : durak.getSonrakiDuraklar()) {
            Durak komsuDurak = durakMap.get(sonrakiDurak.getDurakId());
            if (komsuDurak != null) {
                komsular.add(komsuDurak);
            }
        }

        // Aktarma noktalarını bul
        for (Aktarma aktarma : aktarmalar) {
            if (aktarma.getKaynakDurak().equals(durak)) {
                komsular.add(aktarma.getHedefDurak());
            } else if (aktarma.getHedefDurak().equals(durak)) {
                komsular.add(aktarma.getKaynakDurak());
            }
        }

        return komsular;
    }

    private double hesaplaMaliyet(Durak durak1, Durak durak2) {
        // Aynı hatta mı kontrol et
        for (Hat hat : hatlar) {
            int index1 = hat.getDuraklar().indexOf(durak1);
            int index2 = hat.getDuraklar().indexOf(durak2);
            
            if (index1 != -1 && index2 != -1) {
                // Aynı hatta, mesafe ve süre bilgisini al
                int minIndex = Math.min(index1, index2);
                int maxIndex = Math.max(index1, index2);
                double mesafe = 0;
                int sure = 0;
                double ucret = 0;
                
                for (int i = minIndex; i < maxIndex; i++) {
                    mesafe += hat.getMesafe(i);
                    sure += hat.getSure(i);
                }
                
                // Durağın sonraki duraklarından ücret bilgisini al
                Durak.SonrakiDurak sonrakiDurakBilgi = durak1.getSonrakiDuraklar().stream()
                    .filter(d -> d.getDurakId().equals(durak2.getDurakId()))
                    .findFirst()
                    .orElse(null);
                
                if (sonrakiDurakBilgi != null) {
                    ucret = sonrakiDurakBilgi.getUcret();
                }
                
                return mesafe + (sure * 0.5) + ucret; // Mesafe + süre + ücret maliyeti
            }
        }

        // Aktarma noktası mı kontrol et
        for (Aktarma aktarma : aktarmalar) {
            if ((aktarma.getKaynakDurak().equals(durak1) && aktarma.getHedefDurak().equals(durak2)) ||
                (aktarma.getHedefDurak().equals(durak1) && aktarma.getKaynakDurak().equals(durak2))) {
                return aktarma.getMesafe() + (aktarma.getSure() * 0.5) + aktarma.getUcret();
            }
        }

        // Direkt mesafe hesapla
        return durak1.mesafeHesapla(durak2.getEnlem(), durak2.getBoylam());
    }

    private double hesaplaTahminiMaliyet(Durak durak, Durak hedef) {
        return durak.mesafeHesapla(hedef.getEnlem(), hedef.getBoylam());
    }

    private List<Durak> rotaOlustur(RotaNode hedefNode) {
        List<Durak> rota = new ArrayList<>();
        RotaNode mevcut = hedefNode;
        
        while (mevcut != null) {
            rota.add(0, mevcut.getDurak());
            mevcut = mevcut.getParent();
        }
        
        return rota;
    }

    public static boolean taksiGerekliMi(double mesafe) {
        return mesafe > MAX_YURUME_MESAFESI;
    }

    public static int yurumeSuresiHesapla(double mesafe) {
        return (int)((mesafe / YURUME_HIZI) * 60); // dakika cinsinden
    }

    public static double mesafeHesapla(double enlem1, double boylam1, double enlem2, double boylam2) {
        // Haversine formülü ile iki nokta arasındaki mesafeyi hesapla
        double R = 6371; // Dünya'nın yarıçapı (km)
        double dLat = Math.toRadians(enlem2 - enlem1);
        double dLon = Math.toRadians(boylam2 - boylam1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                   Math.cos(Math.toRadians(enlem1)) * Math.cos(Math.toRadians(enlem2)) *
                   Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }
} 