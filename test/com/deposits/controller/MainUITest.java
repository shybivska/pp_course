package com.deposits.controller;

import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.StrokovyVklad;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.MainLayout;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("UI Тести головного контролера (MainController/MainLayout)")
public class MainUITest extends ApplicationTest {

    private DepositService mockService;
    private ReportGenerator mockGenerator;
    private MainLayout layout;
    private MainController controller;
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        mockService = mock(DepositService.class);
        mockGenerator = mock(ReportGenerator.class);

        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        layout = new MainLayout(true);
        controller = new MainController(stage, layout, mockService, mockGenerator, true);

        Scene scene = new Scene(layout.getView(), 1000, 700);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Перевірка переходів по боковому меню")
    public void testNavigationButtons() {
        // Test initial state
        assertTrue(controller.isAdmin());
        assertEquals(0, controller.getAllDeposits().size());

        // Test navigation
        clickOn(layout.getBtnNavCatalog());
        sleep(350);

        clickOn(layout.getBtnNavAgreement());
        sleep(350);
        // Wait for slide transitions to complete, then check if layout center has updated
        assertTrue(lookup(n -> n instanceof javafx.scene.control.Label && ((javafx.scene.control.Label)n).getText().contains("Оформлення договору")).queryAll().size() > 0);

        clickOn(layout.getBtnNavSearch());
        sleep(350);
        assertTrue(lookup(n -> n instanceof javafx.scene.control.Label && ((javafx.scene.control.Label)n).getText().contains("Пошук вкладів")).queryAll().size() > 0);
        
        clickOn(layout.getBtnLogout());
        // Since logout changes the scene root to LoginView, we can check if it changed
        assertNotEquals(layout.getView(), stage.getScene().getRoot());
    }

    @Test
    @DisplayName("Перевірка Getters / Setters")
    public void testGettersAndSetters() {
        StrokovyVklad vklad = new StrokovyVklad();
        VkladRow row = new VkladRow("Bank", "Dep", "USD", 5.0, 100.0, vklad);
        
        controller.setSelectedVkladRow(row);
        assertEquals(row, controller.getSelectedVkladRow());

        controller.setCurrentSuma(1234.5);
        assertEquals(1234.5, controller.getCurrentSuma());

        controller.setCurrentTerm("12");
        assertEquals("12", controller.getCurrentTerm());
    }
}
