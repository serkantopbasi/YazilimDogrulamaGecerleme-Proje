package com.yazilimdogrulama.gecmis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** H2 (gömülü, bellek içi) veritabanı üzerinde gerçek JDBC sorgularıyla çalışır. */
class HistoryRepositoryTest {

    private final HistoryRepository repo = HistoryRepository.inMemory();

    @Test
    void yeniVeritabaniBostur() {
        assertTrue(repo.latest(50).isEmpty());
    }

    @Test
    void kaydedilenAnalizGeriOkunur() {
        repo.save("Ödül kazandınız", 30, "ORTA");

        List<HistoryEntry> list = repo.latest(50);
        assertEquals(1, list.size());
        assertEquals("Ödül kazandınız", list.get(0).summary());
        assertEquals(30, list.get(0).score());
        assertEquals("ORTA", list.get(0).level());
        assertTrue(list.get(0).createdAt().endsWith("Z"), "zaman damgasi ISO-8601 UTC olmali");
    }

    @Test
    void enYeniKayitBastaGelir() {
        repo.save("birinci", 0, "DUSUK");
        repo.save("ikinci", 15, "DUSUK");

        assertEquals(List.of("ikinci", "birinci"), repo.latest(50).stream().map(HistoryEntry::summary).toList());
    }

    @Test
    void limitKadarKayitDoner() {
        for (int i = 0; i < 5; i++) repo.save("m" + i, 0, "DUSUK");

        assertEquals(3, repo.latest(3).size());
    }

    @Test
    void temizleTumKayitlariSiler() {
        repo.save("a", 0, "DUSUK");
        repo.clear();

        assertTrue(repo.latest(50).isEmpty());
    }

    @Test
    void ayniVeritabaniTekrarAcilincaKayitlarKorunur() {
        String url = "jdbc:h2:mem:kalici;DB_CLOSE_DELAY=-1";
        new HistoryRepository(url).save("kalici", 10, "DUSUK");

        assertEquals(1, new HistoryRepository(url).latest(50).size());
    }

    @ParameterizedTest(name = "[{index}] {0} karakter -> {1} karakter")
    @CsvSource({"10,10", "79,79", "80,80", "81,80", "500,80"})
    @DisplayName("Gizlilik: özet en fazla 80 karakterdir (sınır değerler)")
    void ozetEnFazla80Karakter(int uzunluk, int beklenen) {
        assertEquals(beklenen, HistoryRepository.summarize("a".repeat(uzunluk)).length());
    }

    @Test
    void ozetteSatirSonlariVeFazlaBosluklarTekBoslugaIner() {
        assertEquals("merhaba dunya", HistoryRepository.summarize("  merhaba\n\n  dunya \n"));
    }

    @Test
    void uzunMetinVeritabaninaYalnizcaOzetOlarakYazilir() {
        repo.save("x".repeat(300), 0, "DUSUK");

        assertEquals(80, repo.latest(1).get(0).summary().length());
    }
}
