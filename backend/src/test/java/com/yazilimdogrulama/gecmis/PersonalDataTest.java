package com.yazilimdogrulama.gecmis;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("G-50")
class PersonalDataTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            ali.veli@ornek.com.tr adresine yaz   | [e-posta] adresine yaz
            IBAN: TR12 0006 4000 0011 2233 4455 66 | IBAN: [iban]
            Kodunuz 482913, kimseye vermeyin     | Kodunuz [sayı], kimseye vermeyin
            Beni 0532 123 45 67 numarasından ara | Beni [sayı] numarasından ara
            TC 12345678901                       | TC [sayı]
            Saat 14:30'da 500 TL                 | Saat 14:30'da 500 TL
            """)
    void kisiselParcalarGizlenir(String girdi, String beklenen) {
        assertEquals(beklenen, PersonalData.mask(girdi));
    }

    @org.junit.jupiter.api.Test
    void uzunRakamDizisiTasmaYapmaz() {
        assertEquals("[sayı] ", PersonalData.mask("1234 ".repeat(1000)));
    }
}
