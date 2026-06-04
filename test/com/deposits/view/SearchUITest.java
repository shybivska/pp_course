package com.deposits.view;

import com.deposits.controller.MainController;
import com.deposits.controller.SearchController;
import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.StrokovyVklad;
import com.deposits.model.Valyuta;
import com.deposits.model.Vklad;
import com.deposits.service.DepositService;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("UI Тести екрану пошуку (SearchView/Controller)")
public class SearchUITest extends ApplicationTest {

    private DepositService mockService;
    private MainController mockParent;
    private SearchView view;
    private SearchController controller;
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        mockService = mock(DepositService.class);
        mockParent = mock(MainController.class);

        // Setup mock analytics data
        List<Vklad> allVklady = new ArrayList<>();
        StrokovyVklad v1 = new StrokovyVklad();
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
    @DisplayName("Валідація суми: Порожній ввід")
    public void testEmptySumValidation() {
        interact(() -> view.getTfSuma().setText(""));
        clickOn(view.getBtnSearch());

        assertTrue(view.getTfSuma().getPromptText().contains("Введіть суму"));
        assertTrue(view.getTfSuma().getStyle().contains("#EF4444")); // Error border
    }

    @Test
    @DisplayName("Валідація суми: Некоректний формат")
    public void testInvalidSumValidation() {
        interact(() -> view.getTfSuma().setText("abc"));
        clickOn(view.getBtnSearch());

        assertTrue(view.getTfSuma().getPromptText().contains("Некоректна сума"));
    }

    @Test
    @DisplayName("Успішний пошук та відображення результатів")
    public void testSuccessfulSearch() {
        // Setup mock results
        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("TestBank");
        vklad.setNazvaVkladu("TestDeposit");
        vklad.setValyuta(Valyuta.UAH);

        List<Vklad> results = new ArrayList<>();
        results.add(vklad);

        when(mockService.pidibraty(any(), anyDouble(), any(), anyBoolean(), anyBoolean(), anyBoolean(), anyInt()))
                .thenReturn(results);
        when(mockService.rozrakhuvatyPrybutok(any(), anyDouble())).thenReturn(500.0);

        // Action
        clickOn(view.getTfSuma()).write("10000");
        clickOn(view.getTfTerm()).write("12");
        clickOn(view.getBtnSearch());

        // Verification
        assertEquals(1, view.getSearchResults().size());
        VkladRow row = view.getSearchResults().get(0);
        assertEquals("TestBank", row.getBankName());
        assertEquals("TestDeposit", row.getDepositName());
        assertEquals(500.0, row.getProfit());

        // Test Selection and Apply
        interact(() -> view.getSearchTable().getSelectionModel().select(0));
        assertFalse(view.getBtnApply().isDisable());
        
        when(mockParent.getSelectedVkladRow()).thenReturn(row);
        interact(() -> view.getBtnApply().fire());
        verify(mockParent).navigateToAgreement();
    }
}
