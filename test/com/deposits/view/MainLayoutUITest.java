package com.deposits.view;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UI Тести головного контейнера (MainLayout)")
public class MainLayoutUITest extends ApplicationTest {

    private MainLayout layoutAdmin;
    private MainLayout layoutUser;
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        layoutAdmin = new MainLayout(true);
        layoutUser = new MainLayout(false);

        Scene scene = new Scene(layoutAdmin.getView(), 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Перевірка ініціалізації та геттерів")
    public void testInitialization() {
        assertTrue(layoutAdmin.isAdmin());
        assertFalse(layoutUser.isAdmin());

        assertNotNull(layoutAdmin.getRootPane());
        assertNotNull(layoutAdmin.getBtnNavSearch());
        assertNotNull(layoutAdmin.getBtnNavCatalog());
        assertNotNull(layoutAdmin.getBtnNavAgreement());
        assertNotNull(layoutAdmin.getBtnLogout());

        assertEquals(layoutAdmin.getRootPane(), layoutAdmin.getView());
    }

    @Test
    @DisplayName("Перевірка інтерактивних стилів кнопки виходу (btnLogout)")
    public void testLogoutHoverStyles() {
        Button btnLogout = layoutAdmin.getBtnLogout();

        // 1. Mouse Entered
        interact(() -> {
            btnLogout.getOnMouseEntered().handle(null);
        });
        String enteredStyle = btnLogout.getStyle();
        assertTrue(enteredStyle.contains("rgba(239, 68, 68, 0.1)"));
        assertTrue(enteredStyle.contains("#EF4444"));

        // 2. Mouse Exited
        interact(() -> {
            btnLogout.getOnMouseExited().handle(null);
        });
        String exitedStyle = btnLogout.getStyle();
        assertTrue(exitedStyle.contains("transparent"));
        assertTrue(exitedStyle.contains("#9CA3AF"));
    }

    @Test
    @DisplayName("Перевірка інтерактивних стилів навігаційних кнопок (hover/active)")
    public void testNavButtonHoverStyles() {
        Button btnSearch = layoutAdmin.getBtnNavSearch();

        // Initially, the button is not active. Hover style should apply.
        // 1. Mouse Entered on Inactive Button
        interact(() -> {
            btnSearch.getOnMouseEntered().handle(null);
        });
        String hoverStyle = btnSearch.getStyle();
        assertTrue(hoverStyle.contains("#2C302E"));

        // 2. Mouse Exited on Inactive Button
        interact(() -> {
            btnSearch.getOnMouseExited().handle(null);
        });
        String normalStyle = btnSearch.getStyle();
        assertTrue(normalStyle.contains("transparent"));

        // Now, make it active
        interact(() -> {
            layoutAdmin.swapCenterNode(new Pane(), btnSearch);
        });

        // 3. Mouse Entered on Active Button (should not change active style)
        String activeStyle = btnSearch.getStyle();
        assertTrue(activeStyle.contains("#10B981"));

        interact(() -> {
            btnSearch.getOnMouseEntered().handle(null);
        });
        assertEquals(activeStyle, btnSearch.getStyle());

        // 4. Mouse Exited on Active Button (should not change active style)
        interact(() -> {
            btnSearch.getOnMouseExited().handle(null);
        });
        assertEquals(activeStyle, btnSearch.getStyle());
    }

    @Test
    @DisplayName("Перевірка зміни центральної панелі (swapCenterNode)")
    public void testSwapCenterNode() {
        BorderPane rootPane = layoutAdmin.getRootPane();
        assertNull(rootPane.getCenter());

        Pane view1 = new Pane();
        Button btnSearch = layoutAdmin.getBtnNavSearch();

        // 1. First Swap: Old Center is null
        interact(() -> {
            layoutAdmin.swapCenterNode(view1, btnSearch);
        });
        assertEquals(view1, rootPane.getCenter());
        assertTrue(btnSearch.getStyle().contains("#10B981"));

        // 2. Second Swap: Old Center is not null
        Pane view2 = new Pane();
        Button btnCatalog = layoutAdmin.getBtnNavCatalog();
        interact(() -> {
            layoutAdmin.swapCenterNode(view2, btnCatalog);
        });

        sleep(350);
        assertEquals(view2, rootPane.getCenter());

        assertTrue(btnSearch.getStyle().contains("transparent"));
        assertTrue(btnCatalog.getStyle().contains("#10B981"));

        // 3. Third Swap: Passing null button parameter
        Pane view3 = new Pane();
        interact(() -> {
            layoutAdmin.swapCenterNode(view3, null);
        });
        sleep(350);
        assertEquals(view3, rootPane.getCenter());
        assertTrue(btnCatalog.getStyle().contains("transparent"));
    }
}
