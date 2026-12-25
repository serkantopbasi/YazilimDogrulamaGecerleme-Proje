package com.yazilimdogrulama.izleme;

import org.junit.jupiter.api.Tag;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.yazilimdogrulama.izleme.UrlGuard.UnsafeUrlException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** SSRF koruması: iç ağa giden adresler reddedilir. DNS yerine sahte çözümleyici kullanılır. */
@Tag("G-34")
class UrlGuardTest {

    /** Her alan adını verilen IP'ye çözer (DNS'e çıkmaz). */
    private static UrlGuard guardResolvingTo(String ip) {
        return UrlGuard.strict(host -> new InetAddress[] {InetAddress.getByName(ip)});
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "127.0.0.1", "10.0.0.5", "172.16.0.1", "192.168.1.1", "169.254.169.254", // yerel, özel, bulut metadata
            "100.64.0.1", "0.0.0.0", "198.18.0.1", "240.0.0.1", "224.0.0.1",
            "::1", "fc00::1", "fe80::1", "192.0.0.1", "198.19.255.255", "0.1.2.3", "fd12::1"})
    void icAgaCozulenAdresReddedilir(String ip) {
        assertThrows(UnsafeUrlException.class, () -> guardResolvingTo(ip).check("https://ornek.com/x"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"8.8.8.8", "93.184.216.34", "100.63.255.255", "172.32.0.1", "2606:4700:4700::1111",
            "192.0.1.1", "198.20.0.1", "198.17.255.255", "192.1.0.1", "100.128.0.1"})
    void genelAdresKabulEdilir(String ip) throws Exception {
        assertEquals("https://ornek.com/x", guardResolvingTo(ip).check("https://ornek.com/x").toString());
    }

    @Test
    void bircokAdresindenBiriIcAgaAitseReddedilir() {
        UrlGuard guard = UrlGuard.strict(h -> new InetAddress[] {
                InetAddress.getByName("8.8.8.8"), InetAddress.getByName("10.0.0.1")});
        assertThrows(UnsafeUrlException.class, () -> guard.check("https://ornek.com"));
    }

    @Test
    @Tag("G-30")
    void semasizAdresHttpsOlarakTamamlanir() throws Exception {
        assertEquals("https", guardResolvingTo("8.8.8.8").check("bit.ly/abc123").getScheme());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ftp://ornek.com/x", "file:///etc/passwd", "javascript:alert(1)", "gopher://ornek.com"})
    void httpDisiSemaReddedilir(String url) {
        assertThrows(UnsafeUrlException.class, () -> guardResolvingTo("8.8.8.8").check(url));
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://ornek.com:22/", "http://ornek.com:8080/", "https://ornek.com:6379"})
    void izinVerilmeyenPortReddedilir(String url) {
        assertThrows(UnsafeUrlException.class, () -> guardResolvingTo("8.8.8.8").check(url));
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://ornek.com:80/", "https://ornek.com:443/", "https://ornek.com/"})
    void izinVerilenPortKabulEdilir(String url) throws Exception {
        assertEquals(url, guardResolvingTo("8.8.8.8").check(url).toString());
    }

    @Test
    void kullaniciBilgisiIcerenAdresReddedilir() {
        assertThrows(UnsafeUrlException.class,
                () -> guardResolvingTo("8.8.8.8").check("https://paypal.com@kotu-site.xyz/giris"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void bosGirdiReddedilir(String url) {
        assertThrows(UnsafeUrlException.class, () -> guardResolvingTo("8.8.8.8").check(url));
    }

    @Test
    void nullGirdiReddedilir() {
        assertThrows(UnsafeUrlException.class, () -> guardResolvingTo("8.8.8.8").check((String) null));
    }

    @Test
    void asiriUzunAdresReddedilir() {
        String uzun = "https://ornek.com/" + "a".repeat(2100);
        assertThrows(UnsafeUrlException.class, () -> guardResolvingTo("8.8.8.8").check(uzun));
    }

    @Test
    void boslukluAdresReddedilir() {
        assertThrows(UnsafeUrlException.class, () -> guardResolvingTo("8.8.8.8").check("bit.ly/abc bir sey"));
    }

    @Test
    void cozulemeyenAlanAdiReddedilir() {
        UrlGuard guard = UrlGuard.strict(h -> {
            throw new UnknownHostException(h);
        });
        UnsafeUrlException e = assertThrows(UnsafeUrlException.class, () -> guard.check("https://yok-boyle-site.com"));
        assertTrue(e.getMessage().contains("yok-boyle-site.com"));
    }

    @Test
    void ondalikIpYazimiLoopbackOlarakYakalanir() {
        // "2130706433" = 127.0.0.1; gerçek çözümleyici de aynı sonucu verir
        assertThrows(UnsafeUrlException.class, () -> UrlGuard.strict().check("http://2130706433/"));
    }

    @Test
    void localhostGercekCozumleyiciyleReddedilir() {
        assertThrows(UnsafeUrlException.class, () -> UrlGuard.strict().check("http://localhost/admin"));
    }
}
