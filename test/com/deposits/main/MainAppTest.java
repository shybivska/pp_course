package com.deposits.main;

import com.deposits.model.StrokovyVklad;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тести головного класу та Launcher")
public class MainAppTest extends ApplicationTest {

    private MainApp app;

    @Override
    public void start(Stage stage) throws Exception {
        app = new MainApp();
        // Ignoring app.start(stage) for now to prevent actual DB creation and blocking,
        // but we can test the UI initialization safely since SqlDepositRepository doesn't connect on init immediately
        app.start(stage);
    }

    @Test
    @DisplayName("Перевірка ініціалізації вікна")
    public void testStart() {
        assertNotNull(app);
        // We just ensure it doesn't throw exceptions when starting
    }

    @Test
    @DisplayName("Перевірка VkladRow (Model для таблиці)")
    public void testVkladRow() {
        StrokovyVklad vklad = new StrokovyVklad();
        MainApp.VkladRow row = new MainApp.VkladRow("BankA", "DepA", "UAH", 10.5, 1050.0, vklad);

        assertEquals("BankA", row.getBankName());
        assertEquals("DepA", row.getDepositName());
        assertEquals("UAH", row.getCurrency());
        assertEquals(10.5, row.getRate());
        assertEquals(1050.0, row.getProfit());
        assertEquals(vklad, row.getOriginal());

        assertInstanceOf(SimpleStringProperty.class, row.bankNameProperty());
        assertInstanceOf(SimpleStringProperty.class, row.depositNameProperty());
        assertInstanceOf(SimpleStringProperty.class, row.currencyProperty());
        assertInstanceOf(SimpleDoubleProperty.class, row.rateProperty());
        assertInstanceOf(SimpleDoubleProperty.class, row.profitProperty());
    }

    @Test
    @DisplayName("Перевірка Launcher")
    public void testLauncher() {
        // We can't actually run Launcher.main() because Application.launch() blocks and throws an error if called twice.
        // But we can verify the class exists and can be instantiated.
        Launcher launcher = new Launcher();
        assertNotNull(launcher);
    }
}
