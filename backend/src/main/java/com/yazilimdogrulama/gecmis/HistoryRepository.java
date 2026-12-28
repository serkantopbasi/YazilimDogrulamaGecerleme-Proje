package com.yazilimdogrulama.gecmis;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Analiz geçmişini H2 veritabanında JDBC ile saklar. */
public class HistoryRepository {

    public static final int SUMMARY_LENGTH = 80;

    private final String url;
    /** Bellek içi H2 veritabanı, son bağlantı kapanınca silinmesin diye bir bağlantı açık tutulur. */
    private final Connection keepAlive;

    public HistoryRepository(String url) {
        this.url = url;
        try {
            this.keepAlive = DriverManager.getConnection(url);
            try (Statement st = keepAlive.createStatement()) {
                st.execute("""
                        CREATE TABLE IF NOT EXISTS analyses (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            summary VARCHAR(80) NOT NULL,
                            score INT NOT NULL,
                            level VARCHAR(10) NOT NULL,
                            created_at TIMESTAMP NOT NULL
                        )""");
                // Geçmiş tarayıcıya özeldir. Sütun sonradan eklendiği için eski kalıcı veritabanları da güncellenir;
                // eski (sahipsiz) kayıtlar kimseye gösterilmez.
                st.execute("ALTER TABLE analyses ADD COLUMN IF NOT EXISTS client_id VARCHAR(36)");
                // İstatistik için eşleşen kural kimlikleri, virgülle ayrılmış
                st.execute("ALTER TABLE analyses ADD COLUMN IF NOT EXISTS rules VARCHAR(200)");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Veritabani baslatilamadi: " + e.getMessage(), e);
        }
    }

    /** Her çağrıda ayrı, boş bir bellek içi veritabanı açar (testler ve varsayılan çalışma için). */
    public static HistoryRepository inMemory() {
        return new HistoryRepository("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    }

    /** Metni ilk 80 karaktere kısaltır; satır sonları boşluğa çevrilir. */
    public static String summarize(String text) {
        String flat = text.strip().replaceAll("\\s+", " ");
        return flat.length() <= SUMMARY_LENGTH ? flat : flat.substring(0, SUMMARY_LENGTH);
    }

    public void save(String clientId, String text, int score, String level) {
        save(clientId, text, score, level, List.of());
    }

    public void save(String clientId, String text, int score, String level, List<String> ruleIds) {
        String sql = "INSERT INTO analyses (summary, score, level, created_at, client_id, rules) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DriverManager.getConnection(url); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, summarize(text));
            ps.setInt(2, score);
            ps.setString(3, level);
            ps.setTimestamp(4, Timestamp.from(java.time.Instant.now()));
            ps.setString(5, clientId);
            ps.setString(6, String.join(",", ruleIds));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Kayit eklenemedi: " + e.getMessage(), e);
        }
    }

    /** Verilen istemcinin kayıtları: en yeni başta, en fazla limit tane. */
    public List<HistoryEntry> latest(String clientId, int limit) {
        String sql = "SELECT id, summary, score, level, created_at FROM analyses WHERE client_id = ? ORDER BY id DESC LIMIT ?";
        try (Connection c = DriverManager.getConnection(url); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, clientId);
            ps.setInt(2, limit);
            List<HistoryEntry> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new HistoryEntry(rs.getLong(1), rs.getString(2), rs.getInt(3), rs.getString(4),
                            rs.getTimestamp(5).toInstant().toString()));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Gecmis okunamadi: " + e.getMessage(), e);
        }
    }

    /** İstemcinin tüm kayıtlarından seviye ve kural sayıları. */
    public Stats stats(String clientId) {
        String sql = "SELECT level, rules FROM analyses WHERE client_id = ?";
        try (Connection c = DriverManager.getConnection(url); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, clientId);
            Map<String, Integer> levels = new HashMap<>();
            Map<String, Integer> rules = new HashMap<>();
            int total = 0;
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    total++;
                    levels.merge(rs.getString(1), 1, Integer::sum);
                    String ids = rs.getString(2);
                    if (ids == null || ids.isEmpty()) continue;
                    for (String id : ids.split(",")) rules.merge(id, 1, Integer::sum);
                }
            }
            List<Stats.RuleCount> counts = rules.entrySet().stream()
                    .map(e -> new Stats.RuleCount(e.getKey(), e.getValue()))
                    .sorted(Comparator.comparingInt(Stats.RuleCount::count).reversed()
                            .thenComparingInt(r -> Integer.parseInt(r.id().substring(1))))
                    .toList();
            return new Stats(total, levels, counts);
        } catch (SQLException e) {
            throw new IllegalStateException("Istatistik okunamadi: " + e.getMessage(), e);
        }
    }

    String url() {
        return url;
    }

    /** Yalnızca verilen istemcinin kayıtlarını siler. */
    public void clear(String clientId) {
        try (Connection c = DriverManager.getConnection(url);
                PreparedStatement ps = c.prepareStatement("DELETE FROM analyses WHERE client_id = ?")) {
            ps.setString(1, clientId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gecmis silinemedi: " + e.getMessage(), e);
        }
    }

    /** Tek kaydı siler; yalnızca kayıt bu istemciye aitse. Silindiyse true döner. */
    public boolean delete(String clientId, long id) {
        try (Connection c = DriverManager.getConnection(url);
                PreparedStatement ps = c.prepareStatement("DELETE FROM analyses WHERE id = ? AND client_id = ?")) {
            ps.setLong(1, id);
            ps.setString(2, clientId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Kayit silinemedi: " + e.getMessage(), e);
        }
    }
}
