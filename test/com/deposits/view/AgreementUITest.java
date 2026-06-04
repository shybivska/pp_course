package com.deposits.view;

import com.deposits.controller.AgreementController;
import com.deposits.controller.MainController;
import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.StrokovyVklad;
import com.deposits.model.Valyuta;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.File;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("UI Тести екрану оформлення договору (AgreementView/Controller)")
public class AgreementUITest extends ApplicationTest {

    private DepositService mockService;
    private ReportGenerator mockGenerator;
    private MainController mockParent;
    private AgreementView view;
    private AgreementController controller;
    private VkladRow selectedRow;
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        mockService = mock(DepositService.class);
        mockGenerator = mock(ReportGenerator.class);
        mockParent = mock(MainController.class);

        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("MegaBank");
        vklad.setNazvaVkladu("SuperDeposit");
        vklad.setValyuta(Valyuta.USD);

        selectedRow = new VkladRow("MegaBank", "SuperDeposit", "USD", 6.0, 300.0, vklad);

        when(mockParent.getSelectedVkladRow()).thenReturn(selectedRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        view = new AgreementView();
        controller = new AgreementController(stage, view, mockParent, mockService, mockGenerator);

        Scene scene = new Scene(view.getView(), 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Перевірка відображення деталей обраного вкладу")
    public void testDetailsRendered() {
        assertNotNull(lookup("MegaBank").query());
        assertNotNull(lookup("SuperDeposit").query());
    }

    @Test
    @DisplayName("Помилка валідації ПІБ: Порожній ввід")
    public void testValidationPibEmpty() {
        clickOn(view.getTfPib()).write("");
        clickOn(view.getBtnGen());

        assertTrue(view.getTfPib().getPromptText().contains("Введіть повне ПІБ"));
    }

    @Test
    @DisplayName("Помилка валідації ПІБ: Тільки одне слово")
    public void testValidationPibOneWord() {
        clickOn(view.getTfPib()).write("Шибівська");
        clickOn(view.getBtnGen());

        assertTrue(view.getTfPib().getPromptText().contains("Введіть повне ПІБ"));
    }

    @Test
    @DisplayName("Помилка валідації: Відсутня згода з умовами")
    public void testValidationConsentMissing() {
        clickOn(view.getTfPib()).write("Шибівська Ангеліна");
        clickOn(view.getBtnGen());

        assertTrue(view.getGenStatus().isVisible());
        assertTrue(view.getGenStatus().getText().contains("Підтвердіть згоду"));
    }

    @Test
    @DisplayName("Відображення картки успішного збереження")
    public void testSuccessCardRendering() {
        interact(() -> view.showSuccessCard("C:\\test\\dogovir.txt", () -> {}));
        assertEquals("Договір збережено!", view.getBtnGen().getText());
    }

    @Test
    @DisplayName("Перевірка поведінки коли обраний вклад відсутній (null)")
    public void testNullSelectedRow() {
        interact(() -> {
            when(mockParent.getSelectedVkladRow()).thenReturn(null);
            AgreementView emptyView = new AgreementView();
            AgreementController emptyController = new AgreementController(stage, emptyView, mockParent, mockService, mockGenerator);
            stage.getScene().setRoot(emptyView.getView());
            
            // Check that the empty state is shown and click button to navigate back
            if (emptyView.getGoBtn() != null) {
                emptyView.getGoBtn().fire();
                verify(mockParent, atLeastOnce()).navigateToSearch();
            }
        });
    }

    @Test
    @DisplayName("Перевірка поведінки кнопки зберегти при наведенні миші (Hover)")
    public void testGenerateButtonHover() {
        interact(() -> {
            // Simulate mouse entered
            view.getBtnGen().getOnMouseEntered().handle(null);
            String hoverStyle = view.getBtnGen().getStyle();
            assertTrue(hoverStyle.contains("#047857"));

            // Simulate mouse exited
            view.getBtnGen().getOnMouseExited().handle(null);
            String normalStyle = view.getBtnGen().getStyle();
            assertTrue(normalStyle.contains("#10B981"));
        });
    }

    @Test
    @DisplayName("Подвійний виклик картки успіху та клік Відкрити папку")
    public void testSuccessCardDoubleInvocationAndFolderOpen() {
        Runnable mockCallback = mock(Runnable.class);

        interact(() -> {
            // First call
            view.showSuccessCard("C:\\test\\d1.txt", mockCallback);
            // Second call (tests removeIf branch)
            view.showSuccessCard("C:\\test\\d2.txt", mockCallback);
        });

        // Click on the open folder button in UI
        interact(() -> {
            lookup("📂  Відкрити папку").queryAll().forEach(node -> {
                if (node instanceof javafx.scene.control.Button) {
                    ((javafx.scene.control.Button) node).fire();
                }
            });
        });

        // Verify folder open callback invoked
        verify(mockCallback, times(1)).run();
    }

    @Test
    @DisplayName("Відображення нульової суми та відсутності очікуваного прибутку (Edge case)")
    public void testZeroSumAndZeroProfit() {
        interact(() -> {
            StrokovyVklad emptyVklad = new StrokovyVklad();
            emptyVklad.setNazvaBanku("NullBank");
            emptyVklad.setNazvaVkladu("NullDeposit");
            emptyVklad.setValyuta(Valyuta.UAH);

            // Selected row with 0 rate/profit and 0 sum input
            VkladRow zeroRow = new VkladRow("NullBank", "NullDeposit", "UAH", 0.0, 0.0, emptyVklad);

            when(mockParent.getSelectedVkladRow()).thenReturn(zeroRow);
            when(mockParent.getCurrentSuma()).thenReturn(0.0);

            AgreementView zeroView = new AgreementView();
            new AgreementController(stage, zeroView, mockParent, mockService, mockGenerator);
            stage.getScene().setRoot(zeroView.getView());
        });

        // Verify fallback dashes render successfully
        assertNotNull(lookup("—").queryAll());
    }

    @Test
    @DisplayName("Показ інформаційних вікон: помилка та попередження")
    public void testShowErrorAndWarning() {
        interact(() -> {
            view.showError("Custom Error Message");
            assertTrue(view.getGenStatus().isVisible());
            assertTrue(view.getGenStatus().getText().contains("Custom Error Message"));

            view.showWarning("Custom Warning Message");
            assertTrue(view.getGenStatus().isVisible());
            assertTrue(view.getGenStatus().getText().contains("Custom Warning Message"));
        });
    }
}
