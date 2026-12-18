import depo.CsvKitapDeposu;
import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;
import servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Scanner;

public class Main {
    private static final String BASLIK_SATIRI = "BPR217 Ödev 5 | Mert Alibaş | 250053432";
    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    private final Scanner tarayici;
    private final KitapDeposu depo;
    private final Kitaplik kitaplik;

    public Main(Scanner tarayici, KitapDeposu depo, Kitaplik kitaplik) {
        this.tarayici = tarayici;
        this.depo = depo;
        this.kitaplik = kitaplik;
    }

    public static void main(String[] args) {
        System.out.println(BASLIK_SATIRI);
        System.out.println("=========================================");

        Scanner tarayici = new Scanner(System.in);
        KitapDeposu depo = new CsvKitapDeposu();

        List<Kitap> baslangicKitaplari = List.of();
        List<OkumaOturumu> baslangicOturumlari = List.of();
        try {
            baslangicKitaplari = depo.kitaplariYukle();
            baslangicOturumlari = depo.oturumlariYukle();
        } catch (IOException hata) {
            System.out.println("Hata: Veri dosyaları okunamadı: " + hata.getMessage());
        }

        Kitaplik kitaplik = new Kitaplik(baslangicKitaplari, baslangicOturumlari);
        Main uygulama = new Main(tarayici, depo, kitaplik);
        uygulama.calistir();
    }

    private void calistir() {
        boolean devam = true;
        while (devam) {
            menuYazdir();
            String secim = satirOku("Seçiminiz: ");
            switch (secim) {
                case "1" -> kitapEkleMenusu();
                case "2" -> kitaplariListeleMenusu();
                case "3" -> kitaplariFiltreleMenusu();
                case "4" -> oturumEkleMenusu();
                case "5" -> puanVerMenusu();
                case "6" -> istatistikleriYazdir();
                case "7" -> kitapSilMenusu();
                case "8" -> verileriKaydet();
                case "0" -> {
                    verileriKaydet();
                    System.out.println("Programdan çıkılıyor. İyi günler!");
                    devam = false;
                }
                default -> System.out.println("Geçersiz seçim. Lütfen 0 ile 8 arasında bir değer girin.");
            }
        }
    }

    private void menuYazdir() {
        System.out.println();
        System.out.println("--- Kişisel Kitaplık Menüsü ---");
        System.out.println("1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
    }

    private void kitapEkleMenusu() {
        System.out.println();
        System.out.println("--- Yeni Kitap Ekle ---");
        try {
            String kod = satirOku("Kitap kodu (ör. KT-007): ").toUpperCase(Locale.ROOT);
            String baslik = satirOku("Başlık: ");
            String yazar = satirOku("Yazar: ");
            Tur tur = turSec();
            if (tur == null) {
                return;
            }
            int sayfa = tamSayiOku("Sayfa sayısı (1-3000): ");
            Kitap yeniKitap = new Kitap(kod, baslik, yazar, tur, sayfa);
            kitaplik.kitapEkle(yeniKitap);
            System.out.println("Kitap eklendi: " + yeniKitap);
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private void kitaplariListeleMenusu() {
        System.out.println();
        System.out.println("--- Kitapları Listele ---");
        System.out.println("1) Başlığa göre (A-Z)");
        System.out.println("2) Türe göre, ardından başlığa göre");
        System.out.println("3) Sayfa sayısına göre (büyükten küçüğe)");
        String secim = satirOku("Sıralama seçiminiz: ");

        List<Kitap> sirali;
        switch (secim) {
            case "1" -> sirali = kitaplik.sirala(
                    Comparator.comparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER));
            case "2" -> sirali = kitaplik.sirala(
                    Comparator.comparing(Kitap::getTur)
                            .thenComparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER));
            case "3" -> sirali = kitaplik.sirala(
                    Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
            default -> {
                System.out.println("Geçersiz sıralama seçimi.");
                return;
            }
        }
        kitapListesiYazdir(sirali);
    }

    private void kitaplariFiltreleMenusu() {
        System.out.println();
        System.out.println("--- Kitapları Filtrele ---");
        System.out.println("1) Bitenler");
        System.out.println("2) 300 sayfadan uzun olanlar");
        System.out.println("3) Belirli bir türdekiler");
        System.out.println("4) Yazarına göre ara");
        String secim = satirOku("Filtre seçiminiz: ");

        List<Kitap> sonuc;
        switch (secim) {
            case "1" -> sonuc = kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
            case "2" -> sonuc = kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
            case "3" -> {
                Tur secilenTur = turSec();
                if (secilenTur == null) {
                    return;
                }
                sonuc = kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
            }
            case "4" -> {
                String aranan = satirOku("Aranacak yazar adı (veya parçası): ");
                if (aranan.isBlank()) {
                    System.out.println("Hata: Arama metni boş olamaz.");
                    return;
                }
                String kucukAranan = aranan.toLowerCase(TR_LOCALE);
                sonuc = kitaplik.filtrele(kitap ->
                        kitap.getYazar().toLowerCase(TR_LOCALE).contains(kucukAranan));
            }
            default -> {
                System.out.println("Geçersiz filtre seçimi.");
                return;
            }
        }
        kitapListesiYazdir(sonuc);
    }

    private void oturumEkleMenusu() {
        System.out.println();
        System.out.println("--- Okuma Oturumu Ekle ---");
        try {
            String kod = satirOku("Kitap kodu (ör. KT-002): ").toUpperCase(Locale.ROOT);
            String tarihMetni = satirOku("Tarih (yyyy-aa-gg, boş bırakılırsa bugün): ");
            LocalDate tarih;
            if (tarihMetni.isBlank()) {
                tarih = LocalDate.now();
            } else {
                try {
                    tarih = LocalDate.parse(tarihMetni);
                } catch (DateTimeParseException hata) {
                    System.out.println("Hata: Geçersiz tarih biçimi. Örnek: 2026-12-18");
                    return;
                }
            }
            int okunanSayfa = tamSayiOku("Okunan sayfa sayısı: ");
            kitaplik.oturumEkle(kod, tarih, okunanSayfa);
            System.out.println("Okuma oturumu eklendi.");
            kitaplik.kitapBul(kod).ifPresent(kitap -> {
                int toplam = kitaplik.toplamOkunanSayfa(kitap.getKitapKodu());
                System.out.println("Güncel durum: " + kitap.getDurum().getGorunenAd()
                        + " (" + toplam + "/" + kitap.getSayfaSayisi() + " sayfa)");
            });
        } catch (IllegalArgumentException | IllegalStateException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private void puanVerMenusu() {
        System.out.println();
        System.out.println("--- Kitaba Puan Ver ---");
        try {
            String kod = satirOku("Kitap kodu: ").toUpperCase(Locale.ROOT);
            int puan = tamSayiOku("Puan (1-5): ");
            kitaplik.puanVer(kod, puan);
            System.out.println("Puan kaydedildi: " + kod + " -> " + puan + "/5");
        } catch (IllegalArgumentException | IllegalStateException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private void istatistikleriYazdir() {
        System.out.println();
        System.out.println("--- Kitaplık İstatistikleri ---");
        System.out.println("Toplam kitap sayısı: " + kitaplik.getKitaplar().size());

        System.out.println("Duruma göre kitap sayıları:");
        Map<OkumaDurumu, Integer> durumSayilari = kitaplik.durumaGoreKitapSayilari();
        durumSayilari.forEach((durum, sayi) ->
                System.out.println("  - " + durum.getGorunenAd() + ": " + sayi));

        System.out.println("Türe göre okunan sayfa sayıları:");
        Map<Tur, Integer> turSayfalari = kitaplik.turBazindaOkunanSayfa();
        if (turSayfalari.isEmpty()) {
            System.out.println("  Henüz kayıtlı okuma oturumu yok.");
        } else {
            turSayfalari.forEach((tur, sayfa) ->
                    System.out.println("  - " + tur.getGorunenAd() + ": " + sayfa + " sayfa"));
        }

        Optional<Map.Entry<Kitap, Integer>> enCok = kitaplik.enCokSayfaOkunanKitap();
        if (enCok.isPresent()) {
            Map.Entry<Kitap, Integer> kayit = enCok.get();
            System.out.println("Oturumlarda en çok sayfa okunan kitap: "
                    + kayit.getKey().getBaslik() + " (" + kayit.getValue() + " sayfa)");
        } else {
            System.out.println("Oturumlarda en çok sayfa okunan kitap: Henüz okuma oturumu yok.");
        }

        OptionalDouble ortalama = kitaplik.bitmisKitapOrtalamaPuani();
        if (ortalama.isPresent()) {
            System.out.printf(TR_LOCALE, "Bitmiş kitapların ortalama puanı: %.2f / 5%n", ortalama.getAsDouble());
        } else {
            System.out.println("Bitmiş kitapların ortalama puanı: Henüz puanlanmış bitmiş kitap yok.");
        }
    }

    private void kitapSilMenusu() {
        System.out.println();
        System.out.println("--- Kitap Sil ---");
        String kod = satirOku("Silinecek kitap kodu: ").toUpperCase(Locale.ROOT);
        try {
            kitaplik.kitapSil(kod);
            System.out.println("Kitap ve ilişkili okuma oturumları silindi: " + kod);
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
        }
    }

    private void verileriKaydet() {
        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());
            System.out.println("Veriler kaydedildi: veri/kitaplar.csv ve veri/oturumlar.csv");
        } catch (IOException hata) {
            System.out.println("Hata: Dosyalar kaydedilemedi: " + hata.getMessage());
        }
    }

    private void kitapListesiYazdir(List<Kitap> kitaplar) {
        if (kitaplar.isEmpty()) {
            System.out.println("Gösterilecek kitap bulunamadı.");
            return;
        }
        System.out.println("Toplam " + kitaplar.size() + " kayıt:");
        kitaplar.forEach(kitap -> System.out.println("  " + kitap));
    }

    private Tur turSec() {
        Tur[] turler = Tur.values();
        System.out.println("Türler:");
        for (int i = 0; i < turler.length; i++) {
            System.out.println("  " + (i + 1) + ") " + turler[i].getGorunenAd());
        }
        try {
            int secim = tamSayiOku("Tür numarası: ");
            if (secim < 1 || secim > turler.length) {
                System.out.println("Hata: Tür numarası 1 ile " + turler.length + " arasında olmalı.");
                return null;
            }
            return turler[secim - 1];
        } catch (IllegalArgumentException hata) {
            System.out.println("Hata: " + hata.getMessage());
            return null;
        }
    }

    private String satirOku(String mesaj) {
        System.out.print(mesaj);
        return tarayici.nextLine().trim();
    }

    private int tamSayiOku(String mesaj) {
        String metin = satirOku(mesaj);
        try {
            return Integer.parseInt(metin);
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("lütfen geçerli bir tam sayı girin: " + metin);
        }
    }
}
