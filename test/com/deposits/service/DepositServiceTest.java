package com.deposits.service;

import com.deposits.model.*;
import com.deposits.repository.DepositRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Тести сервісу DepositService")
class DepositServiceTest {

    private DepositService service;
    private DepositRepository mockRepository;
    private KatalogVkladiv realKatalog;
    private Vklad v1;
    private Vklad v2;
    private Vklad v3;

    @BeforeEach
    void setUp() {
        realKatalog = new KatalogVkladiv();

        v1 = mock(Vklad.class);
        when(v1.getNazvaBanku()).thenReturn("PrivatBank");
        when(v1.getValyuta()).thenReturn(Valyuta.UAH);
        when(v1.chyMozhnaPopovnyuvaty()).thenReturn(true);
        when(v1.chyMozhnaZnyatyDostrokovo()).thenReturn(true);
        when(v1.isYeKapitalizatsiya()).thenReturn(true);
        when(v1.getTerminMisyatsiv()).thenReturn(12);
        when(v1.getStavkaDlyaSumy(1000.0)).thenReturn(10.0);
        when(v1.getStavkaDlyaSumy(500.0)).thenReturn(0.0); // 0 rate for low sum
        when(v1.getMaxStavka()).thenReturn(10.0);
        when(v1.getNazvaVkladu()).thenReturn("Super");
        when(v1.getOpys()).thenReturn("Опис вкладу Super");

        v2 = mock(Vklad.class);
        when(v2.getNazvaBanku()).thenReturn("Monobank");
        when(v2.getValyuta()).thenReturn(Valyuta.UAH);
        when(v2.chyMozhnaPopovnyuvaty()).thenReturn(false);
        when(v2.chyMozhnaZnyatyDostrokovo()).thenReturn(false);
        when(v2.isYeKapitalizatsiya()).thenReturn(false);
        when(v2.getTerminMisyatsiv()).thenReturn(6);
        when(v2.getStavkaDlyaSumy(1000.0)).thenReturn(15.0);
        when(v2.getStavkaDlyaSumy(500.0)).thenReturn(15.0);
        when(v2.getMaxStavka()).thenReturn(15.0);
        when(v2.getNazvaVkladu()).thenReturn("Iron");
        when(v2.getOpys()).thenReturn("Опис вкладу Iron");

        v3 = mock(Vklad.class);
        when(v3.getNazvaBanku()).thenReturn("PrivatBank");
        when(v3.getValyuta()).thenReturn(Valyuta.USD);
        when(v3.getTerminMisyatsiv()).thenReturn(12);
        when(v3.getStavkaDlyaSumy(anyDouble())).thenReturn(2.0);
        when(v3.getNazvaVkladu()).thenReturn("GlobalUSD");

        realKatalog.dodatyVklad(v1);
        realKatalog.dodatyVklad(v2);
        realKatalog.dodatyVklad(v3);

        mockRepository = mock(DepositRepository.class);
        when(mockRepository.zavantazhyty(anyString())).thenReturn(realKatalog);

        service = new DepositService(mockRepository, "fake_path.db");
    }

    @Test
    @DisplayName("Конструктор завантажує вклади з репозиторію")
    void testConstructor() {
        verify(mockRepository).zavantazhyty("fake_path.db");
        assertEquals(3, service.getOstanniZnaydeni().size());
    }

    @Test
    @DisplayName("Конструктор прокидає винятки при помилці")
    void testConstructorException() {
        DepositRepository badRepo = mock(DepositRepository.class);
        when(badRepo.zavantazhyty(anyString())).thenThrow(new RuntimeException("DB Connection Failed"));
        assertThrows(RuntimeException.class, () -> new DepositService(badRepo, "bad.db"));
    }

    @Test
    @DisplayName("Отримання унікальних назв банків")
    void testOtrymatyUnikalniNazvyBankiv() {
        List<String> banks = service.otrymatyUnikalniNazvyBankiv();
        assertEquals(2, banks.size());
        assertEquals("Monobank", banks.get(0));
        assertEquals("PrivatBank", banks.get(1));
    }

    @Test
    @DisplayName("Підбір за банком та критеріями")
    void testPidibraty_Filters() {
        // Filter returning 1 item
        List<Vklad> res = service.pidibraty("PrivatBank", 1000, Valyuta.UAH, false, false, false, 0);
        assertEquals(1, res.size());
        assertEquals("PrivatBank", res.get(0).getNazvaBanku());

        // Filter returning 0 items (no match)
        List<Vklad> emptyRes = service.pidibraty("NonExistentBank", 1000, Valyuta.UAH, false, false, false, 0);
        assertEquals(0, emptyRes.size());

        // Filter with rate = 0 (e.g. sum is too low)
        List<Vklad> lowSumRes = service.pidibraty("PrivatBank", 500, Valyuta.UAH, false, false, false, 0);
        assertEquals(0, lowSumRes.size());
        
        // Filter by flex flags
        List<Vklad> flexRes = service.pidibraty(null, 1000, Valyuta.UAH, true, true, true, 12);
        assertEquals(1, flexRes.size());
        assertEquals("Super", flexRes.get(0).getNazvaVkladu());
    }

    @Test
    @DisplayName("Сортування за вигодою")
    void testSortuvatyZaVygodoyu() {
        // Without active sum (sorting by max rate)
        service.otrymatyVsi();
        service.sortuvatyZaVygodoyu();
        List<Vklad> sorted = service.getOstanniZnaydeni();
        assertEquals("Monobank", sorted.get(0).getNazvaBanku()); // 15%
        assertEquals("PrivatBank", sorted.get(1).getNazvaBanku()); // 10%

        // With active sum (sorting by interest rate for specific sum)
        service.pidibraty(null, 1000, Valyuta.UAH, false, false, false, 0);
        service.sortuvatyZaVygodoyu();
        List<Vklad> sortedSum = service.getOstanniZnaydeni();
        assertEquals("Monobank", sortedSum.get(0).getNazvaBanku());
        assertEquals("PrivatBank", sortedSum.get(1).getNazvaBanku());
    }

    @Test
    @DisplayName("Розрахунок прогнозованого прибутку")
    void testRozrakhuvatyPrybutok() {
        Vklad v = mock(Vklad.class);
        when(v.getStavkaDlyaSumy(10000)).thenReturn(12.0);
        when(v.getTerminMisyatsiv()).thenReturn(12);

        double income = service.rozrakhuvatyPrybutok(v, 10000);
        assertEquals(1200.0, income, 0.01);
    }

    @Test
    @DisplayName("Показ детальної картки вкладу")
    void testPokazatyDetali() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // Case 1: Empty list
            service.getOstanniZnaydeni().clear();
            service.pokazatyDetali(1);
            assertTrue(outContent.toString().contains("Спочатку зробіть пошук"));

            // Case 2: Invalid number
            outContent.reset();
            service.otrymatyVsi();
            service.pokazatyDetali(0);
            assertTrue(outContent.toString().contains("Невірний номер"));

            outContent.reset();
            service.pokazatyDetali(99);
            assertTrue(outContent.toString().contains("Невірний номер"));

            // Case 3: Valid display
            outContent.reset();
            service.pokazatyDetali(1);
            assertTrue(outContent.toString().contains("ДЕТАЛЬНА КАРТКА ВКЛАДУ"));
            assertTrue(outContent.toString().contains("PrivatBank"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Операції додавання, видалення та оновлення")
    void testCrudOperations() {
        Vklad novyj = mock(Vklad.class);
        when(novyj.getNazvaBanku()).thenReturn("NewBank");
        when(novyj.getNazvaVkladu()).thenReturn("NewDeposit");

        // Add
        service.dodatyNovyjVklad(novyj);
        verify(mockRepository).zberehtyNovyj(novyj, "fake_path.db");
        assertTrue(service.otrymatyVsi().contains(novyj));

        // Delete
        service.vydalytyVklad(novyj);
        verify(mockRepository).vydalytyZBd(novyj, "fake_path.db");
        assertFalse(service.otrymatyVsi().contains(novyj));

        // Update
        Vklad update = mock(Vklad.class);
        when(update.getNazvaBanku()).thenReturn("NewBank");
        when(update.getNazvaVkladu()).thenReturn("UpdatedDeposit");
        service.onovytyVklad(v1, update);
        verify(mockRepository).onovytyVklad(v1, update, "fake_path.db");
    }

    @Test
    @DisplayName("Перевірка допоміжних геттерів та початкових станів")
    void testGettersAndInitialStates() {
        assertEquals(3, service.getPidkhodyashiVklady().size());
        assertEquals(0.0, service.getOstanniaSuma());
    }

    @Test
    @DisplayName("Оновлення вкладу: не знайдено за посиланням, але знайдено за назвою")
    void testOnovytyVklad_NotFoundByIdentityButFoundByName() {
        Vklad staryjDifferentInstance = mock(Vklad.class);
        when(staryjDifferentInstance.getNazvaBanku()).thenReturn("Monobank");
        when(staryjDifferentInstance.getNazvaVkladu()).thenReturn("Iron");

        Vklad update = mock(Vklad.class);
        when(update.getNazvaBanku()).thenReturn("Monobank");
        when(update.getNazvaVkladu()).thenReturn("IronUpdated");

        // Act
        service.onovytyVklad(staryjDifferentInstance, update);

        // Assert: v2 should be replaced by update
        List<Vklad> vklady = realKatalog.otrymatyVsiVklady();
        assertTrue(vklady.contains(update));
        assertFalse(vklady.contains(v2));
    }

    @Test
    @DisplayName("Оновлення вкладу: не знайдено ні за посиланням, ні за назвою")
    void testOnovytyVklad_NotFoundAtAll() {
        Vklad staryjNonExistent = mock(Vklad.class);
        when(staryjNonExistent.getNazvaBanku()).thenReturn("NonExistentBank");
        when(staryjNonExistent.getNazvaVkladu()).thenReturn("NonExistentDeposit");

        Vklad update = mock(Vklad.class);
        when(update.getNazvaBanku()).thenReturn("NewBank");
        when(update.getNazvaVkladu()).thenReturn("NewDeposit");

        // Act
        service.onovytyVklad(staryjNonExistent, update);

        // Assert: no replacement should occur
        List<Vklad> vklady = realKatalog.otrymatyVsiVklady();
        assertFalse(vklady.contains(update));
        assertTrue(vklady.contains(v1));
        assertTrue(vklady.contains(v2));
    }

    @Test
    @DisplayName("Показ детальної картки вкладу з рівнями ставок")
    void testPokazatyDetali_WithLevels() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            RivenStavky r = mock(RivenStavky.class);
            when(r.getVidSumy()).thenReturn(100.0);
            when(r.getDoSumy()).thenReturn(5000.0);
            when(r.getStavka()).thenReturn(10.5);

            when(v1.getRivniStavok()).thenReturn(List.of(r));

            service.otrymatyVsi();
            // Act
            service.pokazatyDetali(1);

            // Assert
            assertTrue(outContent.toString().contains("ТАБЛИЦЯ ПРОЦЕНТНИХ СТАВОК"));
            assertTrue(outContent.toString().replace(",", ".").contains("10.5"));
        } finally {
            System.setOut(originalOut);
        }
    }
}
