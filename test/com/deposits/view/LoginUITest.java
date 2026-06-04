package com.deposits.view;

import com.deposits.controller.LoginController;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("UI Тести екрану авторизації (LoginView/Controller)")
public class LoginUITest extends ApplicationTest {

    private DepositService mockService;
    private ReportGenerator mockGenerator;
    private LoginView view;
    private LoginController controller;
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        mockService = mock(DepositService.class);
        mockGenerator = mock(ReportGenerator.class);

        // Stub to prevent NullPointerException in MainController constructor
        when(mockService.otrymatyVsi()).thenReturn(new java.util.ArrayList<>());

        view = new LoginView();
        controller = new LoginController(stage, view, mockService, mockGenerator);

        Scene scene = new Scene(view.getView(), 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Перевірка входу клієнта")
    public void testClientLogin() {
        clickOn(view.getBtnClient());
        // After click, scene root changes
        assertNotEquals(view.getView(), stage.getScene().getRoot());
    }

    @Test
    @DisplayName("Перевірка входу адміністратора: Помилка (невірний пароль)")
    public void testAdminLoginWrongPassword() {
        clickOn(view.getPfAdmin()).write("wrongpass");
        clickOn(view.getBtnAdmin());
        
        assertTrue(view.getLblError().isVisible());
        assertEquals(view.getView(), stage.getScene().getRoot());
    }

    @Test
    @DisplayName("Перевірка входу адміністратора: Успіх")
    public void testAdminLoginSuccess() {
        clickOn(view.getPfAdmin()).write("admin123");
        clickOn(view.getBtnAdmin());
        
        assertFalse(view.getLblError().isVisible());
        assertNotEquals(view.getView(), stage.getScene().getRoot());
    }
}
