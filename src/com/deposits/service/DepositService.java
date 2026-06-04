package com.deposits.service;

import com.deposits.model.*;
import com.deposits.repository.DepositRepository;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DepositService {
    private static final Logger logger = LogManager.getLogger(DepositService.class);

    private KatalogVkladiv katalog;
    private List<Vklad> ostanniZnaydeni = new ArrayList<>();
    private List<Vklad> pidkhodyashiVklady = new ArrayList<>();
    private double ostanniaSuma = 0;
    
    private final String dbPath;
    private final DepositRepository repository;

    public DepositService(DepositRepository repository, String shlyakh) {
        this.repository = repository;
        this.dbPath = shlyakh;
        try {
            this.katalog = repository.zavantazhyty(shlyakh);
            logger.log(Level.INFO, "Сервіс запущено. Завантажено вкладів: " + katalog.otrymatyVsiVklady().size());
            this.ostanniZnaydeni.addAll(katalog.otrymatyVsiVklady());
            this.pidkhodyashiVklady.addAll(katalog.otrymatyVsiVklady());
        } catch (Exception e) {
            logger.log(Level.FATAL, "Критична помилка! Не вдалося завантажити базу даних із файлу: " + shlyakh, e);
            throw e;
        }
    }

    public List<String> otrymatyUnikalniNazvyBankiv() {
        return katalog.otrymatyVsiVklady().stream()
                .map(Vklad::getNazvaBanku)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Vklad> pidibraty(String obranijBank, double suma, Valyuta val, boolean popovn, boolean znyattya, boolean kap, int termin) {
        logger.log(Level.INFO, String.format("Пошук: Банк='%s', Сума=%.2f, Валюта=%s", obranijBank, suma, val));

        this.ostanniaSuma = suma;
        List<Vklad> rezultat = new ArrayList<>();

        for (Vklad v : katalog.otrymatyVsiVklady()) {
            if (obranijBank != null && !v.getNazvaBanku().equalsIgnoreCase(obranijBank)) continue;
            if (v.getValyuta() != val) continue;
            if (v.getStavkaDlyaSumy(suma) == 0.0) continue;
            if (popovn && !v.chyMozhnaPopovnyuvaty()) continue;
            if (znyattya && !v.chyMozhnaZnyatyDostrokovo()) continue;
            if (kap && !v.isYeKapitalizatsiya()) continue;
            if (termin > 0 && v.getTerminMisyatsiv() != termin) continue;

            rezultat.add(v);
        }

        this.ostanniZnaydeni = rezultat;
        this.pidkhodyashiVklady = rezultat;

        logger.log(Level.INFO, "Знайдено варіантів: " + rezultat.size());
        return rezultat;
    }

    public List<Vklad> otrymatyVsi() {
        this.ostanniZnaydeni = new ArrayList<>(katalog.otrymatyVsiVklady());
        logger.log(Level.INFO, "Користувач запросив повний список вкладів.");
        return this.ostanniZnaydeni;
    }

    public void sortuvatyZaVygodoyu() {
        logger.log(Level.INFO, "Виконується сортування списку підходящих вкладів...");

        if (ostanniaSuma > 0) {
            pidkhodyashiVklady.sort(Comparator.comparingDouble(v -> -v.getStavkaDlyaSumy(ostanniaSuma)));
        } else {
            pidkhodyashiVklady.sort(Comparator.comparingDouble(v -> -v.getMaxStavka()));
        }

        this.ostanniZnaydeni = pidkhodyashiVklady;
    }

    public double rozrakhuvatyPrybutok(Vklad v, double suma) {
        double stavka = v.getStavkaDlyaSumy(suma);
        return (suma * stavka * v.getTerminMisyatsiv()) / (12 * 100);
    }

    public void pokazatyDetali(int nomer) {
        if (ostanniZnaydeni.isEmpty()) {
            System.out.println("Спочатку зробіть пошук (пункт 1) або перегляньте всі (пункт 2)!");
            logger.log(Level.WARN, "Спроба перегляду деталей у порожньому списку.");
            return;
        }

        if (nomer < 1 || nomer > ostanniZnaydeni.size()) {
            System.out.println("Невірний номер.");
            logger.log(Level.ERROR, "Невірний номер вкладу: " + nomer + ". Всього у списку: " + ostanniZnaydeni.size());
            return;
        }

        Vklad v = ostanniZnaydeni.get(nomer - 1);
        logger.log(Level.DEBUG, "Перегляд деталей вкладу: " + v.getNazvaVkladu());

        System.out.println("\n==========================================");
        System.out.println("          ДЕТАЛЬНА КАРТКА ВКЛАДУ");
        System.out.println("==========================================");
        System.out.println("БАНК:       " + v.getNazvaBanku());
        System.out.println("НАЗВА:      " + v.getNazvaVkladu());
        System.out.println("ВАЛЮТА:     " + v.getValyuta());
        System.out.println("ТЕРМІН:     " + v.getTerminMisyatsiv() + " міс.");
        System.out.println("------------------------------------------");
        System.out.println("ОПИС:       " + v.getOpys());
        System.out.println("------------------------------------------");
        System.out.println("УМОВИ ГНУЧКОСТІ:");
        System.out.println(" > Поповнення: " + (v.chyMozhnaPopovnyuvaty() ? "✅ ТАК" : "❌ НІ"));
        System.out.println(" > Зняття:     " + (v.chyMozhnaZnyatyDostrokovo() ? "✅ ТАК" : "❌ НІ"));
        System.out.println(" > Капіталізація: " + (v.isYeKapitalizatsiya() ? "✅ ТАК" : "❌ НІ"));
        System.out.println("------------------------------------------");
        System.out.println("ТАБЛИЦЯ ПРОЦЕНТНИХ СТАВОК:");
        if (v.getRivniStavok() != null) {
            for (RivenStavky r : v.getRivniStavok()) {
                System.out.printf(" > Від %10.2f до %12.2f %s:  %.2f%%\n",
                        r.getVidSumy(), r.getDoSumy(), v.getValyuta(), r.getStavka());
            }
        }
        System.out.println("==========================================\n");
    }

    public List<Vklad> getOstanniZnaydeni() { return ostanniZnaydeni; }
    public List<Vklad> getPidkhodyashiVklady() { return pidkhodyashiVklady; }
    public double getOstanniaSuma() { return ostanniaSuma; }
    
    public void dodatyNovyjVklad(Vklad v) {
        repository.zberehtyNovyj(v, dbPath);
        katalog.dodatyVklad(v);
        logger.log(Level.INFO, "Додано новий вклад: " + v.getNazvaVkladu());
    }

    public void vydalytyVklad(Vklad v) {
        repository.vydalytyZBd(v, dbPath);
        katalog.otrymatyVsiVklady().remove(v);
        logger.log(Level.INFO, "Видалено вклад: " + v.getNazvaVkladu());
    }

    public void onovytyVklad(Vklad staryj, Vklad novyj) {
        repository.onovytyVklad(staryj, novyj, dbPath);
        
        List<Vklad> vklady = katalog.otrymatyVsiVklady();
        int index = vklady.indexOf(staryj);
        if (index != -1) {
            vklady.set(index, novyj);
        } else {
            for (int i = 0; i < vklady.size(); i++) {
                Vklad v = vklady.get(i);
                if (v.getNazvaBanku().equalsIgnoreCase(staryj.getNazvaBanku()) && 
                    v.getNazvaVkladu().equalsIgnoreCase(staryj.getNazvaVkladu())) {
                    vklady.set(i, novyj);
                    break;
                }
            }
        }
        logger.log(Level.INFO, "Оновлено вклад: " + staryj.getNazvaVkladu() + " -> " + novyj.getNazvaVkladu());
    }
}
