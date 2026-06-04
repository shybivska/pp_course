package com.deposits.view;

import com.deposits.controller.LoginController;
import com.deposits.controller.MainController;
import com.deposits.main.MainApp;
import com.deposits.model.Valyuta;
import com.deposits.model.Vklad;
import com.deposits.model.StrokovyVklad;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.api.FxAssert;
import org.testfx.matcher.control.LabeledMatchers;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MainViewTest extends ApplicationTest {

    private DepositService mockService;
    private ReportGenerator mockGenerator;
    private LoginView loginView;
    private LoginController loginController;

    @Override
    public void start(Stage stage) throws Exception {
        mockService = mock(DepositService.class);
        mockGenerator = mock(ReportGenerator.class);

        // Mock default behavior
        List<Vklad> vklady = new ArrayList<>();
        StrokovyVklad v1 = new StrokovyVklad();
        v1.setNazvaBanku("EmeraldBank");
        v1.setNazvaVkladu("Gold deposit");
        v1.setValyuta(Valyuta.UAH);
        v1.setTerminMisyatsiv(12);
        v1.setYeKapitalizatsiya(true);
        vklady.add(v1);

        when(mockService.otrymatyVsi()).thenReturn(vklady);
        when(mockService.otrymatyUnikalniNazvyBankiv()).thenReturn(List.of("EmeraldBank"));

        stage.setTitle("SmartDeposit Test Suite");
        loginView = new LoginView();
        loginController = new LoginController(stage, loginView, mockService, mockGenerator);

        Scene scene = new Scene(loginView.getView(), 1200, 750);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Стартовий екран: Перевірка наявності заголовків та кнопок")
    public void testLoginViewElements() {
        assertNotNull(lookup("Увійти як Клієнт").queryButton());
        assertNotNull(lookup("Увійти як Адміністратор").queryButton());
    }

    @Test
    @DisplayName("Вхід Клієнта: Клік на кнопку має перевести у головний інтерфейс")
    public void testClientLoginFlow() {
        Button btnClient = lookup("Увійти як Клієнт").queryButton();
        clickOn(btnClient);
        
        // Перехід має бути успішним
        assertNotNull(lookup("Пошук вкладів").query());
    }

    @Test
    @DisplayName("Вхід Адміністратора: Невірний пароль")
    public void testAdminLoginFailure() {
        PasswordField pf = lookup(".password-field").query();
        clickOn(pf).write("wrong_pass");
        
        Button btnAdmin = lookup("Увійти як Адміністратор").queryButton();
        clickOn(btnAdmin);
        
        Label lblError = lookup("Невірний пароль!").query();
        assertTrue(lblError.isVisible());
    }

    @Test
    @DisplayName("Вхід Адміністратора: Успішний вхід")
    public void testAdminLoginSuccess() {
        PasswordField pf = lookup(".password-field").query();
        clickOn(pf).write("admin123");
        
        Button btnAdmin = lookup("Увійти як Адміністратор").queryButton();
        clickOn(btnAdmin);
        
        // Перевіримо наявність кнопки каталогу
        assertNotNull(lookup("Каталог вкладів").query());
    }
}
