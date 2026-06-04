package com.deposits.controller;

import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.StrokovyVklad;
import com.deposits.model.Valyuta;
import com.deposits.model.Vklad;
import com.deposits.service.DepositService;
import com.deposits.view.SearchView;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(ApplicationExtension.class)
@DisplayName("TestFX Тести для SearchController")
public class SearchControllerTest {

    private DepositService mockService;
    private MainController mockParent;
    private SearchView view;
    private SearchController controller;

    @Start
    public void start(Stage stage) {
        mockService = mock(DepositService.class);
        mockParent = mock(MainController.class);

        // Налаштування дефолтних аналітичних даних для SearchView
        List<Vklad> allVklady = new ArrayList<>();
        StrokovyVklad v1 = new StrokovyVklad();
        v1.setNazvaBanku("TestBank");
        v1.setNazvaVkladu("TestDeposit");
        v1.setValyuta(Valyuta.UAH);
        v1.setRivniStavok(java.util.Collections.singletonList(new com.deposits.model.RivenStavky(0, 999999999, 12.5)));
        allVklady.add(v1);
        
        when(mockService.otrymatyVsi()).thenReturn(allVklady);

        view = new SearchView();
        controller = new SearchController(view, mockParent, mockService);

        Scene scene = new Scene(view.getView(), 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Помилка валідації: Порожнє текстове поле суми")
    public void testSearchWithEmptySum(FxRobot robot) {
        // Очищаємо поле перед вводом
        robot.clickOn(view.getTfSuma()).eraseText(10);
        robot.clickOn(view.getBtnSearch());

        assertTrue(view.getTfSuma().getPromptText().contains("Введіть суму"));
        assertTrue(view.getTfSuma().getStyle().contains("#EF4444")); // Червона рамка помилки
    }

    @Test
    @DisplayName("Помилка валідації: Некоректний формат суми")
    public void testSearchWithInvalidSum(FxRobot robot) {
        robot.clickOn(view.getTfSuma()).eraseText(10).write("abc");
        robot.clickOn(view.getBtnSearch());

        assertTrue(view.getTfSuma().getPromptText().contains("Некоректна сума"));
    }

    @Test
    @DisplayName("Успішний пошук та вибір депозиту для договору")
    public void testSuccessfulSearchAndApply(FxRobot robot) {
        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("SuperBank");
        vklad.setNazvaVkladu("SuperVklad");
        vklad.setValyuta(Valyuta.UAH);
        vklad.setRivniStavok(java.util.Collections.singletonList(new com.deposits.model.RivenStavky(0, 999999999, 10.0)));

        List<Vklad> results = new ArrayList<>();
        results.add(vklad);

        when(mockService.pidibraty(any(), anyDouble(), any(), anyBoolean(), anyBoolean(), anyBoolean(), anyInt()))
                .thenReturn(results);
        when(mockService.rozrakhuvatyPrybutok(any(), anyDouble())).thenReturn(500.0);

        // Вводимо коректні дані для пошуку
        robot.clickOn(view.getTfSuma()).eraseText(10).write("10000");
        robot.clickOn(view.getTfTerm()).eraseText(10).write("12");
        robot.clickOn(view.getBtnSearch());

        // Перевіряємо результати у таблиці
        assertEquals(1, view.getSearchResults().size());
        VkladRow row = view.getSearchResults().get(0);
        assertEquals("SuperBank", row.getBankName());
        assertEquals("SuperVklad", row.getDepositName());
        assertEquals(500.0, row.getProfit());

        // Вибираємо знайдений рядок у таблиці в JavaFX потоці
        robot.interact(() -> {
            view.getSearchTable().getSelectionModel().select(0);
        });

        // Перевіряємо, що кнопка Застосувати активована
        assertFalse(view.getBtnApply().isDisable());
        verify(mockParent).setSelectedVkladRow(any());

        // Застосовуємо вибраний депозит
        when(mockParent.getSelectedVkladRow()).thenReturn(row);
        robot.interact(() -> view.getBtnApply().fire());
        verify(mockParent).navigateToAgreement();
    }
}
