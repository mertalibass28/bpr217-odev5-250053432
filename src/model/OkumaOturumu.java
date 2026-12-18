package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {
    private static final Pattern KOD_DESENI = Pattern.compile("^KT-\\d{3}$");

    public OkumaOturumu {
        if (kitapKodu == null || !KOD_DESENI.matcher(kitapKodu.trim()).matches()) {
            throw new IllegalArgumentException("kitap kodu 'KT-' ve 3 rakam biçiminde olmalı");
        }
        if (tarih == null) {
            throw new IllegalArgumentException("tarih boş olamaz");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("okunan sayfa sayısı 0'dan büyük olmalı");
        }
        kitapKodu = kitapKodu.trim();
    }

    public String csvSatirinaCevir() {
        return String.join(";", kitapKodu, tarih.toString(), String.valueOf(okunanSayfa));
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("satır boş");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 3) {
            throw new IllegalArgumentException("eksik veya fazla alan (3 bekleniyor, " + parcalar.length + " bulundu)");
        }

        String kod = parcalar[0].trim();

        LocalDate tarih;
        try {
            tarih = LocalDate.parse(parcalar[1].trim());
        } catch (DateTimeParseException hata) {
            throw new IllegalArgumentException("geçersiz tarih (yyyy-aa-gg bekleniyor): " + parcalar[1].trim());
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[2].trim());
        } catch (NumberFormatException hata) {
            throw new IllegalArgumentException("okunan sayfa sayı değil");
        }

        return new OkumaOturumu(kod, tarih, sayfa);
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %d sayfa", kitapKodu, tarih, okunanSayfa);
    }
}
