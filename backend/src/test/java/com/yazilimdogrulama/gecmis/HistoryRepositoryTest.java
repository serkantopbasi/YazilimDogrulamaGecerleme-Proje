package com.yazilimdogrulama.gecmis;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** H2 (gömülü, bellek içi) veritabanı üzerinde gerçek JDBC sorgularıyla çalışır. */
class HistoryRepositoryTest {

    private static final String BEN = "11111111-1111-1111-1111-111111111111";
    private static final String BASKASI = "22222222-2222-2222-2222-222222222222";

    private final HistoryRepository repo = HistoryRepository.inMemory();

    @Test
    void yeniVeritabaniBostur() {
        assertTrue(repo.latest(BEN, 50).isEmpty());
    }

    @Test
    @Tag("G-21")
    void kaydedilenAnalizGeriOkunur() {
        repo.save(BEN, "Ödül kazandınız", 30, "ORTA");

        List<HistoryEntry> list = repo.latest(BEN, 50);
        assertEquals(1, list.size());
        assertEquals("Ödül kazandınız", list.get(0).summary());
        assertEquals(30, list.get(0).score());
        assertEquals("ORTA", list.get(0).level());
        assertTrue(list.get(0).createdAt().endsWith("Z"), "zaman damgasi ISO-8601 UTC olmali");
    }

    @Test
    @Tag("G-23")
    void enYeniKayitBastaGelir() {
        repo.save(BEN, "birinci", 0, "DUSUK");
        repo.save(BEN, "ikinci", 15, "DUSUK");

        assertEquals(List.of("ikinci", "birinci"), repo.latest(BEN, 50).stream().map(HistoryEntry::summary).toList());
    }

    @Test
    @Tag("G-23")
    void limitKadarKayitDoner() {
        for (int i = 0; i < 5; i++) repo.save(BEN, "m" + i, 0, "DUSUK");

        assertEquals(3, repo.latest(BEN, 3).size());
    }

    @Test
    @Tag("G-24")
    void temizleTumKayitlariSiler() {
        repo.save(BEN, "a", 0, "DUSUK");
        repo.clear(BEN);

        assertTrue(repo.latest(BEN, 50).isEmpty());
    }

    @Test
    @Tag("G-28")
    void ayniVeritabaniTekrarAcilincaKayitlarKorunur() {
        String url = "jdbc:h2:mem:kalici;DB_CLOSE_DELAY=-1";
        new HistoryRepository(url).save(BEN, "kalici", 10, "DUSUK");

        assertEquals(1, new HistoryRepository(url).latest(BEN, 50).size());
    }

    @ParameterizedTest(name = "[{index}] {0} karakter -> {1} karakter")
    @CsvSource({"10,10", "79,79", "80,80", "81,80", "500,80"})
    @DisplayName("Gizlilik: özet en fazla 80 karakterdir (sınır değerler)")
    @Tag("G-21")
    void ozetEnFazla80Karakter(int uzunluk, int beklenen) {
        assertEquals(beklenen, HistoryRepository.summarize("a".repeat(uzunluk)).length());
    }

    @Test
    @Tag("G-21")
    void ozetteSatirSonlariVeFazlaBosluklarTekBoslugaIner() {
        assertEquals("merhaba dunya", HistoryRepository.summarize("  merhaba\n\n  dunya \n"));
    }

    @Test
    @Tag("G-21")
    void uzunMetinVeritabaninaYalnizcaOzetOlarakYazilir() {
        repo.save(BEN, "x".repeat(300), 0, "DUSUK");

        assertEquals(80, repo.latest(BEN, 1).get(0).summary().length());
    }

    @Test
    @Tag("G-22")
    void herIstemciYalnizcaKendiKaydiniGorur() {
        repo.save(BEN, "benim", 0, "DUSUK");
        repo.save(BASKASI, "onun", 0, "DUSUK");

        assertEquals(List.of("benim"), repo.latest(BEN, 50).stream().map(HistoryEntry::summary).toList());
        assertEquals(List.of("onun"), repo.latest(BASKASI, 50).stream().map(HistoryEntry::summary).toList());
    }

    @Test
    @Tag("G-22")
    void temizlemeBaskasininKaydiniSilmez() {
        repo.save(BEN, "benim", 0, "DUSUK");
        repo.save(BASKASI, "onun", 0, "DUSUK");

        repo.clear(BEN);

        assertTrue(repo.latest(BEN, 50).isEmpty());
        assertEquals(1, repo.latest(BASKASI, 50).size());
    }

    @Test
    @Tag("G-25")
    void tekKayitSilinirDigerleriKalir() {
        repo.save(BEN, "silinecek", 0, "DUSUK");
        repo.save(BEN, "kalacak", 0, "DUSUK");
        long id = repo.latest(BEN, 50).get(1).id();

        assertTrue(repo.delete(BEN, id));

        assertEquals(List.of("kalacak"), repo.latest(BEN, 50).stream().map(HistoryEntry::summary).toList());
    }

    @Test
    @Tag("G-25")
    void baskasininKaydiTekTekDeSilinemez() {
        repo.save(BASKASI, "onun", 0, "DUSUK");
        long id = repo.latest(BASKASI, 1).get(0).id();

        assertFalse(repo.delete(BEN, id));
        assertEquals(1, repo.latest(BASKASI, 50).size());
    }
}
