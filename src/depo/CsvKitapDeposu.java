package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {
    private static final String KITAP_BASLIK = "kitapKodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUM_BASLIK = "kitapKodu;tarih;okunanSayfa";

    private final Path kitaplarYolu = Path.of("veri", "kitaplar.csv");
    private final Path oturumlarYolu = Path.of("veri", "oturumlar.csv");

    private void klasoruOlustur(Path dosyaYolu) throws IOException {
        Path ustKlasor = dosyaYolu.getParent();
        if (ustKlasor != null && Files.notExists(ustKlasor)) {
            Files.createDirectories(ustKlasor);
        }
    }

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        klasoruOlustur(kitaplarYolu);
        try (BufferedWriter yazici = Files.newBufferedWriter(kitaplarYolu, StandardCharsets.UTF_8)) {
            yazici.write(KITAP_BASLIK);
            yazici.newLine();
            for (Kitap kitap : kitaplar) {
                yazici.write(kitap.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        if (Files.notExists(kitaplarYolu)) {
            return kitaplar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        try (BufferedReader okuyucu = Files.newBufferedReader(kitaplarYolu, StandardCharsets.UTF_8)) {
            String satir = okuyucu.readLine(); // Başlık satırı (1. satır)
            int satirNo = 1;
            if (satir == null) {
                return kitaplar;
            }
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    kitaplar.add(Kitap.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException hata) {
                    atlanan++;
                    System.out.println("Uyarı: " + kitaplarYolu.getFileName() + " "
                            + satirNo + ". satır atlandı: " + hata.getMessage());
                }
            }
        }
        System.out.println(kitaplarYolu.getFileName() + " yüklendi: "
                + yuklenen + " kayıt yüklendi, " + atlanan + " kayıt atlandı.");
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        klasoruOlustur(oturumlarYolu);
        try (BufferedWriter yazici = Files.newBufferedWriter(oturumlarYolu, StandardCharsets.UTF_8)) {
            yazici.write(OTURUM_BASLIK);
            yazici.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                yazici.write(oturum.csvSatirinaCevir());
                yazici.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (Files.notExists(oturumlarYolu)) {
            return oturumlar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        try (BufferedReader okuyucu = Files.newBufferedReader(oturumlarYolu, StandardCharsets.UTF_8)) {
            String satir = okuyucu.readLine(); // Başlık satırı (1. satır)
            int satirNo = 1;
            if (satir == null) {
                return oturumlar;
            }
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    oturumlar.add(OkumaOturumu.csvSatirindanOlustur(satir));
                    yuklenen++;
                } catch (IllegalArgumentException hata) {
                    atlanan++;
                    System.out.println("Uyarı: " + oturumlarYolu.getFileName() + " "
                            + satirNo + ". satır atlandı: " + hata.getMessage());
                }
            }
        }
        System.out.println(oturumlarYolu.getFileName() + " yüklendi: "
                + yuklenen + " kayıt yüklendi, " + atlanan + " kayıt atlandı.");
        return oturumlar;
    }
}
