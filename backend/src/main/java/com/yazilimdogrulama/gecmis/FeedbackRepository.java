package com.yazilimdogrulama.gecmis;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** "Bu sonuç yanlış" bildirimleri: veri kümesine aday mesajlar. Geçmişle aynı veritabanını kullanır. */
public final class FeedbackRepository {

    /** En fazla bu kadar bildirim tutulur; fazlasında en eskiler silinir. */
    public static final int MAX_ROWS = 1000;

    private final String url;
    private final int maxRows;

    public FeedbackRepository(HistoryRepository history) {
        this(history, MAX_ROWS);
    }

    FeedbackRepository(HistoryRepository history, int maxRows) {
        this.url = history.url();
        this.maxRows = maxRows;
        try (Connection c = DriverManager.getConnection(url); Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS feedback (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        text VARCHAR(5000) NOT NULL,
                        scam BOOLEAN NOT NULL,
                        score INT NOT NULL
                    )""");
        } catch (SQLException e) {
            throw new IllegalStateException("Veritabani baslatilamadi: " + e.getMessage(), e);
        }
    }

    public record Feedback(String text, boolean scam, int score) {}

    /** Metin kişisel verileri gizlenerek ve tek satıra indirilerek saklanır. */
    public synchronized void save(String text, boolean scam, int score) {
        String flat = PersonalData.mask(text).strip().replaceAll("\\s+", " ");
        try (Connection c = DriverManager.getConnection(url);
                PreparedStatement insert = c.prepareStatement("INSERT INTO feedback (text, scam, score) VALUES (?, ?, ?)");
                PreparedStatement trim = c.prepareStatement(
                        "DELETE FROM feedback WHERE id NOT IN (SELECT id FROM feedback ORDER BY id DESC LIMIT ?)")) {
            // Gizleme metni uzatabilir ("1234" -> "[sayı]")
            insert.setString(1, flat.length() <= 5000 ? flat : flat.substring(0, 5000));
            insert.setBoolean(2, scam);
            insert.setInt(3, score);
            insert.executeUpdate();
            trim.setInt(1, maxRows);
            trim.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Bildirim kaydedilemedi: " + e.getMessage(), e);
        }
    }

    /** Eskiden yeniye tüm bildirimler. */
    public List<Feedback> all() {
        try (Connection c = DriverManager.getConnection(url);
                PreparedStatement ps = c.prepareStatement("SELECT text, scam, score FROM feedback ORDER BY id");
                ResultSet rs = ps.executeQuery()) {
            List<Feedback> list = new ArrayList<>();
            while (rs.next()) list.add(new Feedback(rs.getString(1), rs.getBoolean(2), rs.getInt(3)));
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Bildirimler okunamadi: " + e.getMessage(), e);
        }
    }
}
