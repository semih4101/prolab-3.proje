package com.example.prolab;

import com.example.prolab.model.*;
import com.example.prolab.service.RotaService;
import com.example.prolab.utils.JsonVeriYukleyici;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.image.Image;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;
import java.util.Arrays;

public class HelloController {
    @FXML
    private TextField baslangicEnlem;
    @FXML
    private TextField baslangicBoylam;
    @FXML
    private TextField hedefEnlem;
    @FXML
    private TextField hedefBoylam;
    @FXML
    private ComboBox<String> yolcuTipi;
    @FXML
    private ComboBox<String> odemeYontemi;
    @FXML
    private ComboBox<String> rotaSecenek;
    @FXML
    private VBox sonucPanel;
    @FXML
    private TextArea rotaDetay;
    @FXML
    private VBox rootPane;

    private RotaService rotaService;

    @FXML
    public void initialize() {
        // Arka plan resmini ayarla
        try {
            System.out.println("Arka plan resmi yükleniyor...");
            String imagePath = "/com/example/prolab/images/arkaplan.png";
            System.out.println("Resim yolu: " + imagePath);
            
            var resource = getClass().getResource(imagePath);
            if (resource == null) {
                System.err.println("Resim dosyası bulunamadı: " + imagePath);
            } else {
                System.out.println("Resim dosyası bulundu: " + resource.getPath());
                Image image = new Image(resource.toExternalForm());
                
                // Resim yüklenene kadar bekle
                if (image.isError()) {
                    System.err.println("Resim yüklenirken hata oluştu!");
                } else {
                    System.out.println("Resim yüklendi. Boyut: " + image.getWidth() + "x" + image.getHeight());
                    
                    if (image.getWidth() == 0 || image.getHeight() == 0) {
                        System.err.println("Resim boyutu geçersiz!");
                    } else {
                        BackgroundImage backgroundImage = new BackgroundImage(
                            image,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundRepeat.NO_REPEAT,
                            BackgroundPosition.CENTER,
                            new BackgroundSize(100, 100, true, true, true, true)
                        );
                        Background background = new Background(backgroundImage);
                        rootPane.setBackground(background);
                        System.out.println("Arka plan ayarlandı.");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Arka plan resmi yüklenirken hata oluştu: " + e.getMessage());
            e.printStackTrace();
        }

        // ComboBox'ları doldur
        yolcuTipi.getItems().addAll("Genel", "Öğrenci", "Yaşlı");
        odemeYontemi.getItems().addAll("Nakit", "Kredi Kartı", "Kentkart");
        rotaSecenek.getItems().addAll("Normal", "Ucuz", "Pahalı");
        
        // Varsayılan değerleri seç
        yolcuTipi.setValue("Genel");
        odemeYontemi.setValue("Nakit");
        rotaSecenek.setValue("Normal");

        // RotaService'i başlat
        rotaService = new RotaService();
        try {
            JsonVeriYukleyici.veriYukle(rotaService);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Hata");
            alert.setHeaderText("Veri Yükleme Hatası");
            alert.setContentText("Toplu taşıma verileri yüklenirken bir hata oluştu: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    protected void rotaHesapla() {
        try {
            // Kullanıcı girişlerini al
            double baslangicEnlemDeger = Double.parseDouble(baslangicEnlem.getText());
            double baslangicBoylamDeger = Double.parseDouble(baslangicBoylam.getText());
            double hedefEnlemDeger = Double.parseDouble(hedefEnlem.getText());
            double hedefBoylamDeger = Double.parseDouble(hedefBoylam.getText());

            // Yolcu tipini belirle
            Yolcu yolcu;
            switch (yolcuTipi.getValue()) {
                case "Öğrenci":
                    yolcu = new OgrenciYolcu("", "");
                    break;
                case "Yaşlı":
                    yolcu = new YasliYolcu("", "");
                    break;
                default:
                    yolcu = new GenelYolcu("", "");
            }

            // Ödeme yöntemini belirle
            Odeme odeme;
            switch (odemeYontemi.getValue()) {
                case "Kredi Kartı":
                    odeme = new KrediKarti("", 0);
                    break;
                case "Kentkart":
                    odeme = new Kentkart("", 0);
                    break;
                default:
                    odeme = new Nakit(0);
            }

            // Rota seçeneğine göre hesaplama yap
            RotaService.RotaSonuc sonuc = null;
            switch (rotaSecenek.getValue()) {
                case "Ucuz":
                    // Sadece yürüyerek giden rota
                    sonuc = rotaService.yuruyerekRotaHesapla(
                        baslangicEnlemDeger, baslangicBoylamDeger,
                        hedefEnlemDeger, hedefBoylamDeger,
                        yolcu, odeme
                    );
                    break;
                case "Pahalı":
                    // Sadece taksi ile giden rota
                    sonuc = rotaService.taksiRotaHesapla(
                        baslangicEnlemDeger, baslangicBoylamDeger,
                        hedefEnlemDeger, hedefBoylamDeger,
                        yolcu, odeme
                    );
                    break;
                default:
                    // Normal rota hesaplama
                    sonuc = rotaService.rotaHesapla(
                        baslangicEnlemDeger, baslangicBoylamDeger,
                        hedefEnlemDeger, hedefBoylamDeger,
                        yolcu, odeme
                    );
            }

            if (sonuc != null) {
                // Sonuçları göster
                sonucPanel.setVisible(true);
                rotaDetay.setText(sonuc.getRota());
                
                // Taksi bilgilerini ekle
                if (sonuc.isBaslangicTaksiGerekli()) {
                    rotaDetay.appendText("🚖 Başlangıç noktasına taksi ile ulaşmanız gerekmektedir.\n");
                }
                if (sonuc.isHedefTaksiGerekli()) {
                    rotaDetay.appendText("🚖 Hedef noktaya taksi ile ulaşmanız gerekmektedir.\n");
                }
                
                // Toplam bilgileri ekle
                rotaDetay.appendText("\n📊 Toplam Bilgiler:\n");
                rotaDetay.appendText(String.format("💰 Toplam Ücret: %.2f TL\n", sonuc.getToplamUcret()));
                rotaDetay.appendText(String.format("⏳ Toplam Süre: %d dk\n", sonuc.getToplamSure()));
                rotaDetay.appendText(String.format("📏 Toplam Mesafe: %.1f km\n", sonuc.getToplamMesafe()));
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Uyarı");
                alert.setHeaderText("Rota Bulunamadı");
                alert.setContentText("Belirtilen noktalar arasında uygun bir rota bulunamadı.");
                alert.showAndWait();
            }
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Hata");
            alert.setHeaderText("Geçersiz Giriş");
            alert.setContentText("Lütfen geçerli sayısal değerler giriniz.");
            alert.showAndWait();
        }
    }
}