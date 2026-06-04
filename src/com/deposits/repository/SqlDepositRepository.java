package com.deposits.repository;

import com.deposits.model.*;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlDepositRepository implements DepositRepository {

    private static final Logger logger = LogManager.getLogger(SqlDepositRepository.class);

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            logger.log(Level.ERROR, "Не знайдено драйвер SQLite!", e);
        }
    }

    private void migrateDatabase(String dbPath) {
        String url = "jdbc:sqlite:" + dbPath;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            try {
                stmt.execute("ALTER TABLE vklad ADD COLUMN mozhnaPopovnyuvaty BOOLEAN DEFAULT 0");
                logger.log(Level.INFO, "Додано колонку 'mozhnaPopovnyuvaty' до таблиці 'vklad'.");
            } catch (SQLException e) {
                // Ignore if column already exists
            }
            try {
                stmt.execute("ALTER TABLE vklad ADD COLUMN mozhnaZnyatyDostrokovo BOOLEAN DEFAULT 0");
                logger.log(Level.INFO, "Додано колонку 'mozhnaZnyatyDostrokovo' до таблиці 'vklad'.");
            } catch (SQLException e) {
                // Ignore if column already exists
            }
        } catch (SQLException e) {
            logger.log(Level.ERROR, "Помилка автоматичної міграції бази даних: " + e.getMessage(), e);
        }
    }

    @Override
    public KatalogVkladiv zavantazhyty(String dbPath) {
        migrateDatabase(dbPath);
        KatalogVkladiv katalog = new KatalogVkladiv();
        String url = "jdbc:sqlite:" + dbPath;
        String sqlVklady = "SELECT * FROM vklad";

        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlVklady)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String typ = rs.getString("typ");
                String bank = rs.getString("nazvaBanku");
                String nazva = rs.getString("nazvaVkladu");
                Valyuta valyuta = Valyuta.valueOf(rs.getString("valyuta"));
                int termin = rs.getInt("terminMisyatsiv");
                boolean yeKapitalizatsiya = rs.getBoolean("yeKapitalizatsiya");
                boolean mozhnaPopovnyuvaty = rs.getBoolean("mozhnaPopovnyuvaty");
                boolean mozhnaZnyatyDostrokovo = rs.getBoolean("mozhnaZnyatyDostrokovo");

                List<RivenStavky> rivni = getRivniStavok(conn, id);

                Vklad vklad = null;
                switch (typ) {
                    case "TERM":
                        vklad = new StrokovyVklad();
                        break;
                    case "FLEXIBLE":
                        vklad = new HnuchkyVklad();
                        double maksSuma = rs.getDouble("maksSuma");
                        ((HnuchkyVklad) vklad).setMaksSuma(maksSuma);
                        break;
                    case "SAVINGS":
                        vklad = new OschadnyVklad();
                        break;
                }

                if (vklad != null) {
                    vklad.setNazvaBanku(bank);
                    vklad.setNazvaVkladu(nazva);
                    vklad.setValyuta(valyuta);
                    vklad.setTerminMisyatsiv(termin);
                    vklad.setYeKapitalizatsiya(yeKapitalizatsiya);
                    vklad.setMozhnaPopovnyuvaty(mozhnaPopovnyuvaty);
                    vklad.setMozhnaZnyatyDostrokovo(mozhnaZnyatyDostrokovo);
                    vklad.setRivniStavok(rivni);
                    katalog.dodatyVklad(vklad);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.ERROR, "Помилка завантаження з БД: " + e.getMessage(), e);
        }

        return katalog;
    }

    private List<RivenStavky> getRivniStavok(Connection conn, int vkladId) throws SQLException {
        List<RivenStavky> rivni = new ArrayList<>();
        String sql = "SELECT * FROM riven_stavky WHERE vklad_id = " + vkladId;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                double vidSumy = rs.getDouble("vidSumy");
                double doSumy = rs.getDouble("doSumy");
                double stavka = rs.getDouble("stavka");
                rivni.add(new RivenStavky(vidSumy, doSumy, stavka));
            }
        }
        return rivni;
    }

    @Override
    public void zberehtyNovyj(Vklad vklad, String dbPath) {
        migrateDatabase(dbPath);
        String url = "jdbc:sqlite:" + dbPath;
        String insertVkladSql = "INSERT INTO vklad (typ, nazvaBanku, nazvaVkladu, valyuta, terminMisyatsiv, yeKapitalizatsiya, mozhnaPopovnyuvaty, mozhnaZnyatyDostrokovo, maksSuma) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(insertVkladSql, Statement.RETURN_GENERATED_KEYS)) {
            
            String typ = "TERM";
            double maksSuma = 0.0;
            if (vklad instanceof HnuchkyVklad) {
                typ = "FLEXIBLE";
                maksSuma = ((HnuchkyVklad) vklad).getMaksSuma();
            } else if (vklad instanceof OschadnyVklad) {
                typ = "SAVINGS";
            }
            
            pstmt.setString(1, typ);
            pstmt.setString(2, vklad.getNazvaBanku());
            pstmt.setString(3, vklad.getNazvaVkladu());
            pstmt.setString(4, vklad.getValyuta().name());
            pstmt.setInt(5, vklad.getTerminMisyatsiv());
            pstmt.setBoolean(6, vklad.isYeKapitalizatsiya());
            pstmt.setBoolean(7, vklad.chyMozhnaPopovnyuvaty());
            pstmt.setBoolean(8, vklad.chyMozhnaZnyatyDostrokovo());
            pstmt.setDouble(9, maksSuma);
            
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long vkladId = generatedKeys.getLong(1);
                    if (vklad.getRivniStavok() != null) {
                        String insertRivenSql = "INSERT INTO riven_stavky (vklad_id, vidSumy, doSumy, stavka) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement pstmtRiven = conn.prepareStatement(insertRivenSql)) {
                            for (RivenStavky r : vklad.getRivniStavok()) {
                                pstmtRiven.setLong(1, vkladId);
                                pstmtRiven.setDouble(2, r.getVidSumy());
                                pstmtRiven.setDouble(3, r.getDoSumy());
                                pstmtRiven.setDouble(4, r.getStavka());
                                pstmtRiven.executeUpdate();
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            logger.log(Level.ERROR, "Помилка збереження в БД: " + e.getMessage(), e);
        }
    }

    @Override
    public void vydalytyZBd(Vklad vklad, String dbPath) {
        String url = "jdbc:sqlite:" + dbPath;
        String deleteRivniSql = "DELETE FROM riven_stavky WHERE vklad_id = (SELECT id FROM vklad WHERE nazvaBanku = ? AND nazvaVkladu = ?)";
        String deleteVkladSql = "DELETE FROM vklad WHERE nazvaBanku = ? AND nazvaVkladu = ?";

        try (Connection conn = DriverManager.getConnection(url)) {
            try (PreparedStatement pstmt = conn.prepareStatement(deleteRivniSql)) {
                pstmt.setString(1, vklad.getNazvaBanku());
                pstmt.setString(2, vklad.getNazvaVkladu());
                pstmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement(deleteVkladSql)) {
                pstmt.setString(1, vklad.getNazvaBanku());
                pstmt.setString(2, vklad.getNazvaVkladu());
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            logger.log(Level.ERROR, "Помилка видалення з БД: " + e.getMessage(), e);
        }
    }

    @Override
    public void onovytyVklad(Vklad staryj, Vklad novyj, String dbPath) {
        migrateDatabase(dbPath);
        String url = "jdbc:sqlite:" + dbPath;
        String updateVkladSql = "UPDATE vklad SET typ = ?, nazvaBanku = ?, nazvaVkladu = ?, valyuta = ?, terminMisyatsiv = ?, yeKapitalizatsiya = ?, mozhnaPopovnyuvaty = ?, mozhnaZnyatyDostrokovo = ?, maksSuma = ? WHERE nazvaBanku = ? AND nazvaVkladu = ?";
        
        try (Connection conn = DriverManager.getConnection(url)) {
            conn.setAutoCommit(false);
            
            try {
                try (PreparedStatement pstmt = conn.prepareStatement(updateVkladSql)) {
                    String typ = "TERM";
                    double maksSuma = 0.0;
                    if (novyj instanceof HnuchkyVklad) {
                        typ = "FLEXIBLE";
                        maksSuma = ((HnuchkyVklad) novyj).getMaksSuma();
                    } else if (novyj instanceof OschadnyVklad) {
                        typ = "SAVINGS";
                    }
                    
                    pstmt.setString(1, typ);
                    pstmt.setString(2, novyj.getNazvaBanku());
                    pstmt.setString(3, novyj.getNazvaVkladu());
                    pstmt.setString(4, novyj.getValyuta().name());
                    pstmt.setInt(5, novyj.getTerminMisyatsiv());
                    pstmt.setBoolean(6, novyj.isYeKapitalizatsiya());
                    pstmt.setBoolean(7, novyj.chyMozhnaPopovnyuvaty());
                    pstmt.setBoolean(8, novyj.chyMozhnaZnyatyDostrokovo());
                    pstmt.setDouble(9, maksSuma);
                    pstmt.setString(10, staryj.getNazvaBanku());
                    pstmt.setString(11, staryj.getNazvaVkladu());
                    
                    pstmt.executeUpdate();
                }
                
                int vkladId = -1;
                String selectIdSql = "SELECT id FROM vklad WHERE nazvaBanku = ? AND nazvaVkladu = ?";
                try (PreparedStatement pstmtSelect = conn.prepareStatement(selectIdSql)) {
                    pstmtSelect.setString(1, novyj.getNazvaBanku());
                    pstmtSelect.setString(2, novyj.getNazvaVkladu());
                    try (ResultSet rs = pstmtSelect.executeQuery()) {
                        if (rs.next()) {
                            vkladId = rs.getInt("id");
                        }
                    }
                }
                
                if (vkladId != -1) {
                    String deleteRatesSql = "DELETE FROM riven_stavky WHERE vklad_id = ?";
                    try (PreparedStatement pstmtDel = conn.prepareStatement(deleteRatesSql)) {
                        pstmtDel.setInt(1, vkladId);
                        pstmtDel.executeUpdate();
                    }
                    
                    if (novyj.getRivniStavok() != null) {
                        String insertRivenSql = "INSERT INTO riven_stavky (vklad_id, vidSumy, doSumy, stavka) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement pstmtRiven = conn.prepareStatement(insertRivenSql)) {
                            for (RivenStavky r : novyj.getRivniStavok()) {
                                pstmtRiven.setInt(1, vkladId);
                                pstmtRiven.setDouble(2, r.getVidSumy());
                                pstmtRiven.setDouble(3, r.getDoSumy());
                                pstmtRiven.setDouble(4, r.getStavka());
                                pstmtRiven.executeUpdate();
                            }
                        }
                    }
                }
                
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            logger.log(Level.ERROR, "Помилка оновлення в БД: " + e.getMessage(), e);
        }
    }
}
