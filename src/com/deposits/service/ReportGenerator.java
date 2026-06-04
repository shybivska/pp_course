package com.deposits.service;

import com.deposits.model.Vklad;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class ReportGenerator {
    private static final Logger logger = LogManager.getLogger(ReportGenerator.class);

    public void zberegtyDogovir(Vklad vklad, double suma, double stavka, double prybutok, String pib) {
        logger.log(Level.INFO, "Спроба генерації договору для клієнта: " + pib);

        String nazvaFailu = "dogovir_" + pib.replaceAll(" ", "_") + ".txt";

        String tekst = "=== ПОПЕРЕДНІЙ ДОГОВІР ===\n" +
                "Дата: " + LocalDate.now() + "\n" +
                "Клієнт: " + pib + "\n" +
                "--------------------------\n" +
                "Банк: " + vklad.getNazvaBanku() + "\n" +
                "Вклад: " + vklad.getNazvaVkladu() + "\n" +
                "Сума вкладу: " + suma + " " + vklad.getValyuta() + "\n" +
                "Термін: " + vklad.getTerminMisyatsiv() + " міс.\n" +
                "Персональна ставка: " + stavka + "%\n" +
                "Очікуваний прибуток: " + String.format("%.2f", prybutok) + " " + vklad.getValyuta() + "\n" +
                "--------------------------\n" +
                "Дякуємо, що обрали наш сервіс!";

        try (FileWriter writer = new FileWriter(nazvaFailu)) {
            writer.write(tekst);
            System.out.println("Договір успішно збережено у файл: " + nazvaFailu);
            logger.log(Level.INFO, "Файл успішно створено: " + nazvaFailu);
        } catch (IOException e) {
            System.out.println("Помилка запису: " + e.getMessage());
            logger.log(Level.ERROR, "Помилка I/O при збереженні договору у файл: " + nazvaFailu, e);
        }
    }

    public void zberegtyDogovirUFail(java.io.File file, Vklad vklad, double suma, double stavka, double prybutok, String pib) throws IOException {
        logger.log(Level.INFO, "Спроба збереження договору у файл: " + file.getAbsolutePath());
        
        java.util.Random rand = new java.util.Random();
        int randomNum = rand.nextInt(900000) + 100000;
        java.util.Locale localeUk = new java.util.Locale("uk");
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy р.", localeUk);
        String formattedDate = java.time.LocalDate.now().format(dtf);

        int boxWidth = 70;
        String topBorder    = "╔" + "═".repeat(boxWidth - 2) + "╗";
        String bottomBorder = "╚" + "═".repeat(boxWidth - 2) + "╝";

        String titleText = "ДЕПОЗИТНИЙ ДОГОВІР №" + randomNum;
        String dateText = "від " + formattedDate;

        String centeredTitle = centerString(titleText, boxWidth - 2);
        String centeredDate  = centerString(dateText, boxWidth - 2);

        String centeredTitleLine = "║" + centeredTitle + "║";
        String centeredDateLine  = "║" + centeredDate + "║";

        String docText = 
            topBorder + "\n" +
            centeredTitleLine + "\n" +
            centeredDateLine + "\n" +
            bottomBorder + "\n\n" +
            "─".repeat(boxWidth) + "\n" +
            " СТОРОНИ ДОГОВОРУ\n" +
            "─".repeat(boxWidth) + "\n" +
            String.format("  Банк:           %s\n", vklad.getNazvaBanku()) +
            String.format("  Клієнт (ПІБ):   %s\n\n", pib) +
            "─".repeat(boxWidth) + "\n" +
            " УМОВИ ВКЛАДУ\n" +
            "─".repeat(boxWidth) + "\n" +
            String.format("  Назва вкладу:        %s\n", vklad.getNazvaVkladu()) +
            String.format("  Валюта:              %s\n", vklad.getValyuta().name()) +
            String.format("  Сума вкладу:         %,.2f %s\n", suma, vklad.getValyuta().name()) +
            String.format("  Відсоткова ставка:   %,.2f%% річних\n", stavka) +
            String.format("  Прогноз прибутку:    %,.2f %s\n\n", prybutok, vklad.getValyuta().name()) +
            "─".repeat(boxWidth) + "\n" +
            " ПІДПИСИ СТОРІН\n" +
            "─".repeat(boxWidth) + "\n" +
            "  Від імені Банку:                       Клієнт:\n\n" +
            "  _______________________                 _______________________\n\n" +
            "─".repeat(boxWidth) + "\n" +
            " Документ згенеровано автоматично сервісом SmartDeposit v2.0.\n";

        java.nio.file.Files.writeString(file.toPath(), docText);
        logger.log(Level.INFO, "Договір успішно збережено у файл: " + file.getAbsolutePath());
    }

    private String centerString(String s, int width) {
        if (s.length() >= width) return s;
        int padLeft = (width - s.length()) / 2;
        int padRight = width - s.length() - padLeft;
        return " ".repeat(padLeft) + s + " ".repeat(padRight);
    }
}
