package model;

import java.util.Objects;
import java.util.regex.Pattern;

public class Kitap {
    private static final Pattern KOD_DESENI = Pattern.compile("^KT-\\d{3}$");
    private static final int MIN_SAYFA = 1;
    private static final int MAX_SAYFA = 3000;

    private final String kitapKodu;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur,
                 int sayfaSayisi, OkumaDurumu durum, int puan) {
        if (kitapKodu == null || !KOD_DESENI.matcher(kitapKodu.trim()).matches()) {
            throw new IllegalArgumentException("kitap kodu 'KT-' ve 3 rakam biçiminde olmalı (ör. KT-007)");
        }
        String temizBaslik = metniDogrula(baslik, "başlık");
        String temizYazar = metniDogrula(yazar, "yazar");
        if (tur == null) {
            throw new IllegalArgumentException("tür boş olamaz");
        }
        if (sayfaSayisi < MIN_SAYFA || sayfaSayisi > MAX_SAYFA) {
            throw new IllegalArgumentException("sayfa sayısı " + MIN_SAYFA + "-" + MAX_SAYFA + " arasında olmalı");
        }
        if (durum == null) {
            throw new IllegalArgumentException("okuma durumu boş olamaz");
        }
        puaniDogrula(puan, durum);

        this.kitapKodu = kitapKodu.trim();
        this.baslik = temizBaslik;
        this.yazar = temizYazar;
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }

    private static String metniDogrula(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz");
        }
        String temiz = deger.trim();
        if (temiz.contains(";")) {
            throw new IllegalArgumentException(alanAdi + " içinde ';' karakteri kullanılamaz");
        }
        return temiz;
    }

    private static void puaniDogrula(int puan, OkumaDurumu durum) {
        if (puan == 0) {
            return;
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("puan 0 veya 1-5 arasında olmalı");
        }
        if (durum != OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("1-5 arası puan yalnızca durumu BITTI olan kitaplara verilebilir");
        }
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public int getPuan() {
        return puan;
    }

    public void setDurum(OkumaDurumu yeniDurum) {
        if (yeniDurum == null) {
            throw new IllegalArgumentException("okuma durumu boş olamaz");
        }
        if (this.durum == OkumaDurumu.BITTI && yeniDurum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("bitmiş kitabın durumu geri alınamaz");
        }
        this.durum = yeniDurum;
    }

    public void setPuan(int yeniPuan) {
        if (this.durum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("yalnızca bitmiş kitaplara puan verilebilir");
        }
        if (yeniPuan < 1 || yeniPuan > 5) {
            throw new IllegalArgumentException("puan 1-5 arasında olmalı");
        }
        this.puan = yeniPuan;
    }

    public String csvSatirinaCevir() {
        return String.join(";",
                kitapKodu,
                baslik,
                yazar,
                tur.name(),
                String.valueOf(sayfaSayisi),
                durum.name(),
                String.valueOf(puan));
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("satır boş");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 7) {
            throw new IllegalArgumentException("eksik veya fazla alan (7 bekleniyor, " + parcalar.length + " bulundu)");
        }

        String kod = parcalar[0].trim();
        String baslik = parcalar[1];
        String yazar = parcalar[2];

        Tur tur;
        try {
            tur = Tur.valueOf(parcalar[3].trim());
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("bilinmeyen tür: " + parcalar[3].trim());
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[4].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("sayfa sayısı sayı değil");
        }

        OkumaDurumu durum;
        try {
            durum = OkumaDurumu.valueOf(parcalar[5].trim());
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("bilinmeyen durum: " + parcalar[5].trim());
        }

        int puan;
        try {
            puan = Integer.parseInt(parcalar[6].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("puan sayı değil");
        }

        return new Kitap(kod, baslik, yazar, tur, sayfa, durum, puan);
    }

    @Override
    public boolean equals(Object nesne) {
        if (this == nesne) {
            return true;
        }
        if (!(nesne instanceof Kitap diger)) {
            return false;
        }
        return kitapKodu.equals(diger.kitapKodu);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kitapKodu);
    }

    @Override
    public String toString() {
        String puanMetni = puan == 0 ? "-" : puan + "/5";
        return String.format("%s | %s — %s | %s | %d sayfa | %s | Puan: %s",
                kitapKodu, baslik, yazar, tur.getGorunenAd(), sayfaSayisi, durum.getGorunenAd(), puanMetni);
    }
}
