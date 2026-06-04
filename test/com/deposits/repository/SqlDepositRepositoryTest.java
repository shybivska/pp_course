package com.deposits.repository;

import com.deposits.model.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тести репозиторію SqlDepositRepository")
public class SqlDepositRepositoryTest {

    private SqlDepositRepository repository;
    private String dbPath;

    @BeforeEach
    public void setUp(@TempDir Path tempDir) throws Exception {
        File dbFile = tempDir.resolve("test_deposits.db").toFile();
        dbPath = dbFile.getAbsolutePath();
        repository = new SqlDepositRepository();
        
        // Initialize tables
        String url = "jdbc:sqlite:" + dbPath;
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS vklad (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "typ TEXT," +
                    "nazvaBanku TEXT," +
                    "nazvaVkladu TEXT," +
                    "valyuta TEXT," +
                    "terminMisyatsiv INTEGER," +
                    "yeKapitalizatsiya BOOLEAN," +
                    "mozhnaPopovnyuvaty BOOLEAN," +
                    "mozhnaZnyatyDostrokovo BOOLEAN," +
                    "maksSuma REAL" +
                    ")");
            stmt.execute("CREATE TABLE IF NOT EXISTS riven_stavky (" +
                    "vklad_id INTEGER," +
                    "vidSumy REAL," +
                    "doSumy REAL," +
                    "stavka REAL" +
                    ")");
        }
    }

    @Test
    @DisplayName("Збереження та завантаження нового вкладу")
    public void testZberehtyTaZavantazhyty() {
        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("TestBank");
        vklad.setNazvaVkladu("UltraDeposit");
        vklad.setValyuta(Valyuta.UAH);
        vklad.setTerminMisyatsiv(12);
        vklad.setYeKapitalizatsiya(true);
        vklad.setMozhnaPopovnyuvaty(true);
        vklad.setMozhnaZnyatyDostrokovo(false);
        vklad.setRivniStavok(Collections.singletonList(new RivenStavky(0, 100000, 12.5)));

        repository.zberehtyNovyj(vklad, dbPath);

        KatalogVkladiv katalog = repository.zavantazhyty(dbPath);
        assertNotNull(katalog);
        List<Vklad> vklady = katalog.otrymatyVsiVklady();
        assertEquals(1, vklady.size());
        
        Vklad retrieved = vklady.get(0);
        assertEquals("TestBank", retrieved.getNazvaBanku());
        assertEquals("UltraDeposit", retrieved.getNazvaVkladu());
        assertEquals(Valyuta.UAH, retrieved.getValyuta());
        assertEquals(12, retrieved.getTerminMisyatsiv());
        assertTrue(retrieved.isYeKapitalizatsiya());
        assertTrue(retrieved.chyMozhnaPopovnyuvaty());
        assertFalse(retrieved.chyMozhnaZnyatyDostrokovo());
        assertEquals(1, retrieved.getRivniStavok().size());
        assertEquals(12.5, retrieved.getRivniStavok().get(0).getStavka());
    }

    @Test
    @DisplayName("Оновлення існуючого вкладу")
    public void testOnovytyVklad() {
        StrokovyVklad staryj = new StrokovyVklad();
        staryj.setNazvaBanku("OldBank");
        staryj.setNazvaVkladu("OldDeposit");
        staryj.setValyuta(Valyuta.USD);
        staryj.setTerminMisyatsiv(6);
        staryj.setYeKapitalizatsiya(false);
        staryj.setMozhnaPopovnyuvaty(false);
        staryj.setMozhnaZnyatyDostrokovo(false);
        staryj.setRivniStavok(Collections.singletonList(new RivenStavky(0, 50000, 2.0)));

        repository.zberehtyNovyj(staryj, dbPath);

        HnuchkyVklad novyj = new HnuchkyVklad();
        novyj.setNazvaBanku("OldBank"); // Keep keys matching to find and update
        novyj.setNazvaVkladu("OldDeposit");
        novyj.setValyuta(Valyuta.EUR);
        novyj.setTerminMisyatsiv(18);
        novyj.setYeKapitalizatsiya(true);
        novyj.setMozhnaPopovnyuvaty(true);
        novyj.setMozhnaZnyatyDostrokovo(true);
        novyj.setMaksSuma(200000.0);
        novyj.setRivniStavok(Collections.singletonList(new RivenStavky(0, 200000, 4.5)));

        repository.onovytyVklad(staryj, novyj, dbPath);

        KatalogVkladiv katalog = repository.zavantazhyty(dbPath);
        List<Vklad> vklady = katalog.otrymatyVsiVklady();
        assertEquals(1, vklady.size());

        Vklad retrieved = vklady.get(0);
        assertTrue(retrieved instanceof HnuchkyVklad);
        assertEquals(Valyuta.EUR, retrieved.getValyuta());
        assertEquals(18, retrieved.getTerminMisyatsiv());
        assertTrue(retrieved.isYeKapitalizatsiya());
        assertTrue(retrieved.chyMozhnaPopovnyuvaty());
        assertTrue(retrieved.chyMozhnaZnyatyDostrokovo());
        assertEquals(200000.0, ((HnuchkyVklad) retrieved).getMaksSuma());
        assertEquals(4.5, retrieved.getRivniStavok().get(0).getStavka());
    }

    @Test
    @DisplayName("Видалення вкладу")
    public void testVydalytyZBd() {
        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("BankToDelete");
        vklad.setNazvaVkladu("TrashDeposit");
        vklad.setValyuta(Valyuta.EUR);
        vklad.setTerminMisyatsiv(3);
        vklad.setYeKapitalizatsiya(false);
        vklad.setMozhnaPopovnyuvaty(false);
        vklad.setMozhnaZnyatyDostrokovo(false);
        vklad.setRivniStavok(Collections.singletonList(new RivenStavky(0, 10000, 1.0)));

        repository.zberehtyNovyj(vklad, dbPath);
        assertEquals(1, repository.zavantazhyty(dbPath).otrymatyVsiVklady().size());

        repository.vydalytyZBd(vklad, dbPath);
        assertEquals(0, repository.zavantazhyty(dbPath).otrymatyVsiVklady().size());
    }
}
