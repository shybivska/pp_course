package com.deposits.service;

import com.deposits.model.StrokovyVklad;
import com.deposits.model.Valyuta;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тести генератора звітів ReportGenerator")
public class ReportGeneratorTest {

    @Test
    @DisplayName("Генерація договору у файл за вказаним шляхом")
    public void testZberegtyDogovirUFail(@TempDir File tempDir) throws IOException {
        ReportGenerator generator = new ReportGenerator();
        File file = new File(tempDir, "contract.txt");

        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("MegaBank");
        vklad.setNazvaVkladu("GoldDeposit");
        vklad.setValyuta(Valyuta.USD);

        generator.zberegtyDogovirUFail(file, vklad, 5000.0, 5.5, 275.0, "Шибівська Ангеліна");

        assertTrue(file.exists());
        String content = Files.readString(file.toPath());
        assertTrue(content.contains("MegaBank"));
        assertTrue(content.contains("GoldDeposit"));
        assertTrue(content.contains("USD"));
        assertTrue(content.contains("5"));
        assertTrue(content.contains("275"));
        assertTrue(content.contains("Шибівська Ангеліна"));
    }

    @Test
    @DisplayName("Генерація спрощеного договору у поточну папку")
    public void testZberegtyDogovir() throws IOException {
        ReportGenerator generator = new ReportGenerator();
        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("StandardBank");
        vklad.setNazvaVkladu("StandardDeposit");
        vklad.setValyuta(Valyuta.UAH);
        vklad.setTerminMisyatsiv(6);

        String pib = "ТестТестер";
        generator.zberegtyDogovir(vklad, 1000.0, 10.0, 50.0, pib);

        File file = new File("dogovir_ТестТестер.txt");
        assertTrue(file.exists());
        
        try {
            String content = Files.readString(file.toPath());
            assertTrue(content.contains("StandardBank"));
            assertTrue(content.contains("StandardDeposit"));
            assertTrue(content.contains("UAH"));
            assertTrue(content.contains("1000"));
            assertTrue(content.contains("10"));
            assertTrue(content.contains("50"));
            assertTrue(content.contains("ТестТестер"));
        } finally {
            // Cleanup
            Files.deleteIfExists(file.toPath());
        }
    }
}
