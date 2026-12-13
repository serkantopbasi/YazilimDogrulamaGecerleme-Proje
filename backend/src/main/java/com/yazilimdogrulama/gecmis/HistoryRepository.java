package com.yazilimdogrulama.gecmis;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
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

    public void save(String text, int score, String level) {
        String sql = "INSERT INTO analyses (summary, score, level, created_at) VALUES (?, ?, ?, ?)";
        try (Connection c = DriverManager.getConnection(url); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, summarize(text));
            ps.setInt(2, score);
            ps.setString(3, level);
            ps.setTimestamp(4, Timestamp.from(java.time.Instant.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Kayit eklenemedi: " + e.getMessage(), e);
        }
    }

    /** En yeni kayıt başta olmak üzere en fazla limit kayıt döner. */
    public List<HistoryEntry> latest(int limit) {
        String sql = "SELECT id, summary, score, level, created_at FROM analyses ORDER BY id DESC LIMIT ?";
        try (Connection c = DriverManager.getConnection(url); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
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

    public void clear() {
        try (Connection c = DriverManager.getConnection(url); Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM analyses");
        } catch (SQLException e) {
            throw new IllegalStateException("Gecmis silinemedi: " + e.getMessage(), e);
        }
    }
}
