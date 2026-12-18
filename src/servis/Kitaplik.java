package servis;

import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Predicate;

public class Kitaplik {
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public Kitaplik(List<Kitap> kitaplar, List<OkumaOturumu> oturumlar) {
        this.kitaplar = new ArrayList<>(kitaplar);
        this.oturumlar = new ArrayList<>(oturumlar);
    }

    public List<Kitap> getKitaplar() {
        return Collections.unmodifiableList(kitaplar);
    }

    public List<OkumaOturumu> getOturumlar() {
        return Collections.unmodifiableList(oturumlar);
    }

    public void kitapEkle(Kitap kitap) {
        if (kitap == null) {
            throw new IllegalArgumentException("eklenecek kitap boş olamaz");
        }
        for (Kitap mevcut : kitaplar) {
            if (mevcut.getKitapKodu().equalsIgnoreCase(kitap.getKitapKodu())) {
                throw new IllegalArgumentException("bu kitap kodu zaten kayıtlı: " + kitap.getKitapKodu());
            }
        }
        kitaplar.add(kitap);
    }

    public Optional<Kitap> kitapBul(String kitapKodu) {
        if (kitapKodu == null || kitapKodu.isBlank()) {
            return Optional.empty();
        }
        String arananKod = kitapKodu.trim();
        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equalsIgnoreCase(arananKod)) {
                return Optional.of(kitap);
            }
        }
        return Optional.empty();
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> kopya = new ArrayList<>(kitaplar);
        kopya.sort(siralama);
        return kopya;
    }

    public int toplamOkunanSayfa(String kitapKodu) {
        int toplam = 0;
        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapKodu().equalsIgnoreCase(kitapKodu)) {
                toplam += oturum.okunanSayfa();
            }
        }
        return toplam;
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu)
                .orElseThrow(() -> new IllegalArgumentException("bu koda sahip kitap bulunamadı: " + kitapKodu));

        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("okunan sayfa sayısı 0'dan büyük olmalı");
        }
        if (kitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("bitmiş bir kitaba yeni okuma oturumu eklenemez: " + kitap.getKitapKodu());
        }

        int mevcutToplam = toplamOkunanSayfa(kitap.getKitapKodu());
        int yeniToplam = mevcutToplam + okunanSayfa;
        if (yeniToplam > kitap.getSayfaSayisi()) {
            int kalan = kitap.getSayfaSayisi() - mevcutToplam;
            throw new IllegalArgumentException("toplam okunan sayfa kitabın sayfa sayısını aşamaz (kalan: " + kalan + ")");
        }

        OkumaOturumu yeniOturum = new OkumaOturumu(kitap.getKitapKodu(), tarih, okunanSayfa);
        oturumlar.add(yeniOturum);

        if (kitap.getDurum() == OkumaDurumu.OKUNACAK) {
            kitap.setDurum(OkumaDurumu.OKUNUYOR);
        }
        if (yeniToplam == kitap.getSayfaSayisi()) {
            kitap.setDurum(OkumaDurumu.BITTI);
        }
    }

    public void kitapSil(String kitapKodu) {
        if (kitapKodu == null || kitapKodu.isBlank()) {
            throw new IllegalArgumentException("kitap kodu boş olamaz");
        }
        String silinecekKod = kitapKodu.trim();
        boolean silindi = kitaplar.removeIf(kitap -> kitap.getKitapKodu().equalsIgnoreCase(silinecekKod));
        if (!silindi) {
            throw new IllegalArgumentException("silinecek kitap bulunamadı: " + silinecekKod);
        }
        oturumlar.removeIf(oturum -> oturum.kitapKodu().equalsIgnoreCase(silinecekKod));
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> sonuc = new EnumMap<>(Tur.class);
        for (OkumaOturumu oturum : oturumlar) {
            kitapBul(oturum.kitapKodu()).ifPresent(kitap ->
                    sonuc.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum)
            );
        }
        return sonuc;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new LinkedHashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            gruplar.computeIfAbsent(oturum.kitapKodu(), kod -> new ArrayList<>()).add(oturum);
        }
        return gruplar;
    }

    public void puanVer(String kitapKodu, int puan) {
        Kitap kitap = kitapBul(kitapKodu)
                .orElseThrow(() -> new IllegalArgumentException("bu koda sahip kitap bulunamadı: " + kitapKodu));

        if (kitap.getDurum() != OkumaDurumu.BITTI) {
            throw new IllegalStateException("yalnızca bitmiş kitaplara puan verilebilir: " + kitap.getKitapKodu());
        }
        kitap.setPuan(puan);
    }

    public Map<OkumaDurumu, Integer> durumaGoreKitapSayilari() {
        Map<OkumaDurumu, Integer> sayilar = new EnumMap<>(OkumaDurumu.class);
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            sayilar.put(durum, 0);
        }
        for (Kitap kitap : kitaplar) {
            sayilar.merge(kitap.getDurum(), 1, Integer::sum);
        }
        return sayilar;
    }

    public Optional<Map.Entry<Kitap, Integer>> enCokSayfaOkunanKitap() {
        Map<String, List<OkumaOturumu>> gruplar = kitapBazindaOturumlar();
        Kitap enCokKitap = null;
        int enCokSayfa = 0;

        for (Map.Entry<String, List<OkumaOturumu>> girdi : gruplar.entrySet()) {
            Optional<Kitap> kitapOpt = kitapBul(girdi.getKey());
            if (kitapOpt.isEmpty()) {
                continue;
            }
            int toplam = 0;
            for (OkumaOturumu oturum : girdi.getValue()) {
                toplam += oturum.okunanSayfa();
            }
            if (toplam > enCokSayfa) {
                enCokSayfa = toplam;
                enCokKitap = kitapOpt.get();
            }
        }

        if (enCokKitap == null) {
            return Optional.empty();
        }
        return Optional.of(Map.entry(enCokKitap, enCokSayfa));
    }

    public OptionalDouble bitmisKitapOrtalamaPuani() {
        int toplamPuan = 0;
        int puanliKitapSayisi = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                toplamPuan += kitap.getPuan();
                puanliKitapSayisi++;
            }
        }
        if (puanliKitapSayisi == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of((double) toplamPuan / puanliKitapSayisi);
    }
}
