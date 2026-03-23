package com.example.prolab.utils;

import com.example.prolab.service.RotaService;
import com.example.prolab.model.*;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class JsonVeriYukleyici {
    private static final String VERI_DOSYASI = "src/main/resources/com/example/prolab/data/izmit.json";
    private static Map<String, Double> otobusUcretleri = new HashMap<>();
    private static Map<String, Integer> otobusSureleri = new HashMap<>();
    private static Map<String, Double> otobusMesafeleri = new HashMap<>();
    private static Map<String, Double> tramvayUcretleri = new HashMap<>();
    private static Map<String, Integer> tramvaySureleri = new HashMap<>();
    private static Map<String, Double> tramvayMesafeleri = new HashMap<>();

    public static void veriYukle(RotaService rotaService) throws IOException {
        // JSON dosyasını oku
        JsonObject root = JsonParser.parseReader(new FileReader(VERI_DOSYASI)).getAsJsonObject();
        
        // Taksi bilgilerini al
        JsonObject taxiObj = root.get("taxi").getAsJsonObject();
        double taxiAcilisUcreti = taxiObj.get("openingFee").getAsDouble();
        double taxiKmUcreti = taxiObj.get("costPerKm").getAsDouble();
        
        // Durakları yükle
        List<Durak> duraklar = new ArrayList<>();
        JsonArray durakArray = root.get("duraklar").getAsJsonArray();
        
        for (int i = 0; i < durakArray.size(); i++) {
            JsonObject durakObj = durakArray.get(i).getAsJsonObject();
            
            // Durak bilgilerini al
            String durakId = durakObj.get("id").getAsString();
            String durakAdi = durakObj.get("name").getAsString();
            String durakTipi = durakObj.get("type").getAsString().toLowerCase();
            double enlem = durakObj.get("lat").getAsDouble();
            double boylam = durakObj.get("lon").getAsDouble();
            boolean sonDurak = durakObj.get("sonDurak").getAsBoolean();
            
            // Durak nesnesini oluştur
            Durak durak = new Durak(durakId, durakAdi, enlem, boylam, durakTipi);
            durak.setSonDurak(sonDurak);
            
            // Sonraki durakları ekle ve ücret/süre bilgilerini kaydet
            JsonArray nextStopsArray = durakObj.get("nextStops").getAsJsonArray();
            for (int j = 0; j < nextStopsArray.size(); j++) {
                JsonObject nextStopObj = nextStopsArray.get(j).getAsJsonObject();
                String nextStopId = nextStopObj.get("stopId").getAsString();
                double mesafe = nextStopObj.get("mesafe").getAsDouble();
                int sure = nextStopObj.get("sure").getAsInt();
                double ucret = nextStopObj.get("ucret").getAsDouble();
                
                // Ücret, süre ve mesafe bilgilerini kaydet
                String rotaKey = durakId + "_" + nextStopId;
                if (durakTipi.equals("bus")) {
                    otobusUcretleri.put(rotaKey, ucret);
                    otobusSureleri.put(rotaKey, sure);
                    otobusMesafeleri.put(rotaKey, mesafe);
                } else if (durakTipi.equals("tram")) {
                    tramvayUcretleri.put(rotaKey, ucret);
                    tramvaySureleri.put(rotaKey, sure);
                    tramvayMesafeleri.put(rotaKey, mesafe);
                }
                
                durak.sonrakiDurakEkle(nextStopId, mesafe, sure, ucret);
            }
            
            // Aktarma bilgilerini ekle
            if (durakObj.has("transfer") && !durakObj.get("transfer").isJsonNull()) {
                JsonObject transferObj = durakObj.get("transfer").getAsJsonObject();
                String transferStopId = transferObj.get("transferStopId").getAsString();
                int transferSure = transferObj.get("transferSure").getAsInt();
                double transferUcret = transferObj.get("transferUcret").getAsDouble();
                
                durak.aktarmaBilgisiEkle(transferStopId, transferSure, transferUcret);
                System.out.println("Aktarma bilgisi eklendi: " + durakId + " -> " + transferStopId);
            }
            
            duraklar.add(durak);
        }
        
        // Hatları oluştur
        List<Hat> hatlar = new ArrayList<>();
        // Otobüs hatları
        Hat otobusHati = new Hat("BUS_HAT", "bus", new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        // Tramvay hatları
        Hat tramvayHati = new Hat("TRAM_HAT", "tram", new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        
        // Durakları hatlara ekle
        for (Durak durak : duraklar) {
            if (durak.getDurakTipi().equals("bus")) {
                otobusHati.durakEkle(durak);
            } else if (durak.getDurakTipi().equals("tram")) {
                tramvayHati.durakEkle(durak);
            }
        }
        
        hatlar.add(otobusHati);
        hatlar.add(tramvayHati);
        
        // Aktarmaları oluştur
        List<Aktarma> aktarmalar = new ArrayList<>();
        for (Durak durak : duraklar) {
            if (durak.getTransferStopId() != null) {
                Durak transferDurak = duraklar.stream()
                    .filter(d -> d.getDurakId().equals(durak.getTransferStopId()))
                    .findFirst()
                    .orElse(null);
                    
                if (transferDurak != null) {
                    Aktarma aktarma = new Aktarma(durak, transferDurak, durak.getTransferSure(), durak.getTransferUcret());
                    aktarmalar.add(aktarma);
                }
            }
        }
        
        // RotaService'e verileri yükle
        rotaService.setDuraklar(duraklar);
        rotaService.setHatlar(hatlar);
        rotaService.setAktarmalar(aktarmalar);
        
        // Taksi bilgilerini ayarla
        Taksi taksi = new Taksi("TAXI");
        taksi.setAcilisUcreti(taxiAcilisUcreti);
        taksi.setKmBasiUcret(taxiKmUcreti);
        rotaService.setTaksi(taksi);
    }

    // Ücret ve süre bilgilerini almak için yardımcı metodlar
    public static Double getOtobusUcreti(String baslangicDurakId, String hedefDurakId) {
        return otobusUcretleri.get(baslangicDurakId + "_" + hedefDurakId);
    }

    public static Integer getOtobusSuresi(String baslangicDurakId, String hedefDurakId) {
        return otobusSureleri.get(baslangicDurakId + "_" + hedefDurakId);
    }

    public static Double getOtobusMesafe(String baslangicDurakId, String hedefDurakId) {
        return otobusMesafeleri.get(baslangicDurakId + "_" + hedefDurakId);
    }

    public static Double getTramvayUcreti(String baslangicDurakId, String hedefDurakId) {
        return tramvayUcretleri.get(baslangicDurakId + "_" + hedefDurakId);
    }

    public static Integer getTramvaySuresi(String baslangicDurakId, String hedefDurakId) {
        return tramvaySureleri.get(baslangicDurakId + "_" + hedefDurakId);
    }

    public static Double getTramvayMesafe(String baslangicDurakId, String hedefDurakId) {
        return tramvayMesafeleri.get(baslangicDurakId + "_" + hedefDurakId);
    }
} 