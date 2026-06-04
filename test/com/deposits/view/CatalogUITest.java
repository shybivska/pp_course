package com.deposits.view;

import com.deposits.controller.CatalogController;
import com.deposits.controller.MainController;
import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.*;
import com.deposits.service.DepositService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("UI Тести екрану каталогу вкладів (CatalogView/Controller)")
public class CatalogUITest extends ApplicationTest {

    private DepositService mockService;
    private MainController mockParent;
    private CatalogView view;
    private CatalogController controller;
    private List<Vklad> mockVklady;
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        mockService = mock(DepositService.class);
        mockParent = mock(MainController.class);

        mockVklady = new ArrayList<>();
        
        StrokovyVklad v1 = new StrokovyVklad();
        v1.setNazvaBanku("EmeraldBank");
        v1.setNazvaVkladu("GoldTerm");
        v1.setValyuta(Valyuta.UAH);
        v1.setTerminMisyatsiv(12);
        v1.setYeKapitalizatsiya(true);
        v1.setMozhnaPopovnyuvaty(true);
        v1.setMozhnaZnyatyDostrokovo(false);
        v1.setRivniStavok(Collections.singletonList(new com.deposits.model.RivenStavky(0, 999999, 15.0)));
        mockVklady.add(v1);

        StrokovyVklad v2 = new StrokovyVklad();
        v2.setNazvaBanku("GraphiteBank");
        v2.setNazvaVkladu("EliteSavings");
        v2.setValyuta(Valyuta.USD);
        v2.setTerminMisyatsiv(6);
        v2.setYeKapitalizatsiya(false);
        v2.setMozhnaPopovnyuvaty(false);
        v2.setMozhnaZnyatyDostrokovo(true);
        v2.setRivniStavok(Collections.singletonList(new com.deposits.model.RivenStavky(0, 999999, 4.0)));
        mockVklady.add(v2);

        when(mockService.otrymatyVsi()).thenReturn(mockVklady);
        when(mockParent.isAdmin()).thenReturn(true);
        when(mockParent.getAllDeposits()).thenReturn(FXCollections.observableArrayList());

        view = new CatalogView(true); // isAdmin = true
        controller = new CatalogController(view, mockParent, mockService);

        Scene scene = new Scene(view.getView(), 900, 600);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Перевірка завантаження вкладів у таблицю")
    public void testTableLoadsItems() {
        TableView<VkladRow> table = view.getCatalogTable();
        assertNotNull(table);
        assertEquals(2, table.getItems().size());

        VkladRow first = table.getItems().get(0);
        assertEquals("EmeraldBank", first.getBankName());
        assertEquals("GoldTerm", first.getDepositName());

        VkladRow second = table.getItems().get(1);
        assertEquals("GraphiteBank", second.getBankName());
        assertEquals("EliteSavings", second.getDepositName());
    }

    @Test
    @DisplayName("Вибір рядка розблоковує кнопки Редагувати та Видалити")
    public void testRowSelectionEnablesButtons() {
        assertTrue(view.getBtnEdit().isDisable());
        assertTrue(view.getBtnDelete().isDisable());

        interact(() -> view.getCatalogTable().getSelectionModel().select(0));

        assertFalse(view.getBtnEdit().isDisable());
        assertFalse(view.getBtnDelete().isDisable());
    }

    @Test
    @DisplayName("Видалення вкладу через кнопку")
    public void testDeleteAction() {
        interact(() -> view.getCatalogTable().getSelectionModel().select(0));
        VkladRow selected = view.getCatalogTable().getSelectionModel().getSelectedItem();
        assertNotNull(selected);
        
        interact(() -> view.getBtnDelete().fire());
        
        verify(mockService, times(1)).vydalytyVklad(selected.getOriginal());
        verify(mockService, times(2)).otrymatyVsi();
    }

    @Test
    @DisplayName("Перевірка не-адміністративного режиму (isAdmin = false)")
    public void testNonAdminMode() {
        when(mockParent.isAdmin()).thenReturn(false);
        interact(() -> {
            CatalogView userView = new CatalogView(false);
            new CatalogController(userView, mockParent, mockService);
            stage.getScene().setRoot(userView.getView());

            // Buttons should be completely null in non-admin layout
            assertNull(userView.getBtnAdd());
            assertNull(userView.getBtnEdit());
            assertNull(userView.getBtnDelete());
        });
    }

    @Test
    @DisplayName("Перевірка логіки сортування таблиці (Sort Combobox)")
    public void testSortingComboBox() {
        // Find ComboBox in view
        ComboBox<String> sortCombo = lookup(".combo-box").queryComboBox();
        assertNotNull(sortCombo);

        // Scenario 1: Sort by Bank Name (A->Z)
        interact(() -> sortCombo.setValue("За назвою банку (А→Я)"));
        assertEquals("EmeraldBank", view.getCatalogTable().getItems().get(0).getBankName());

        // Scenario 2: Sort by Profit
        interact(() -> sortCombo.setValue("За мінімальною сумою"));
        assertEquals("EmeraldBank", view.getCatalogTable().getItems().get(0).getBankName());

        // Scenario 3: Sort by Rate (highest first)
        interact(() -> sortCombo.setValue("Спочатку найвища ставка"));
        assertEquals("EmeraldBank", view.getCatalogTable().getItems().get(0).getBankName());

        // Null case fallback checking
        interact(() -> {
            sortCombo.setValue(null);
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Діалог додавання: успішне збереження та обробка NumberFormatException")
    public void testShowAddDialog() {
        try (MockedConstruction<Dialog> mockDialogConstruction = mockConstruction(Dialog.class, (mock, context) -> {
            when(mock.showAndWait()).thenReturn(java.util.Optional.empty());
            DialogPane mockPane = mock(DialogPane.class);
            when(mock.getDialogPane()).thenReturn(mockPane);
            javafx.collections.ObservableList<ButtonType> buttonTypes = javafx.collections.FXCollections.observableArrayList();
            when(mockPane.getButtonTypes()).thenReturn(buttonTypes);

            // Populate GridPane inputs
            doAnswer(invocation -> {
                GridPane grid = invocation.getArgument(0);
                for (javafx.scene.Node node : grid.getChildren()) {
                    if (node instanceof TextField) {
                        TextField tf = (TextField) node;
                        if ("Назва банку".equals(tf.getPromptText())) {
                            tf.setText("AlfaBank");
                        } else if ("Назва вкладу".equals(tf.getPromptText())) {
                            tf.setText("Premium");
                        } else if ("Термін (міс.)".equals(tf.getPromptText())) {
                            tf.setText("24");
                        } else if ("Ставка (%)".equals(tf.getPromptText())) {
                            tf.setText("14.5");
                        }
                    }
                }
                return null;
            }).when(mockPane).setContent(any());
        })) {
            // Call target method
            view.showAddDialog();

            Dialog<Vklad> mockDialog = (Dialog<Vklad>) mockDialogConstruction.constructed().get(0);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(mockDialog).setResultConverter(captor.capture());
            javafx.util.Callback<ButtonType, Vklad> converter = captor.getValue();

            ButtonType btnOk = mockDialog.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);

            // 1. Successful parse
            Vklad successResult = converter.call(btnOk);
            assertNotNull(successResult);
            assertEquals("AlfaBank", successResult.getNazvaBanku());
            assertEquals(24, successResult.getTerminMisyatsiv());
            assertEquals(14.5, successResult.getMaxStavka());

            // 2. Cancellation
            assertNull(converter.call(ButtonType.CANCEL));
        }

        // Test NumberFormatException fallback values
        try (MockedConstruction<Dialog> mockDialogConstruction = mockConstruction(Dialog.class, (mock, context) -> {
            DialogPane mockPane = mock(DialogPane.class);
            when(mock.getDialogPane()).thenReturn(mockPane);
            javafx.collections.ObservableList<ButtonType> buttonTypes = javafx.collections.FXCollections.observableArrayList();
            when(mockPane.getButtonTypes()).thenReturn(buttonTypes);
            doAnswer(invocation -> {
                GridPane grid = invocation.getArgument(0);
                for (javafx.scene.Node node : grid.getChildren()) {
                    if (node instanceof TextField) {
                        TextField tf = (TextField) node;
                        if ("Термін (міс.)".equals(tf.getPromptText())) {
                            tf.setText("invalid_term");
                        }
                    }
                }
                return null;
            }).when(mockPane).setContent(any());
        })) {
            view.showAddDialog();
            Dialog<Vklad> mockDialog = (Dialog<Vklad>) mockDialogConstruction.constructed().get(0);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(mockDialog).setResultConverter(captor.capture());
            javafx.util.Callback<ButtonType, Vklad> converter = captor.getValue();
            ButtonType btnOk = mockDialog.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);

            // Trigger fallback values (term = 12, rate = 10.0)
            Vklad fallbackResult = converter.call(btnOk);
            assertNotNull(fallbackResult);
            assertEquals(12, fallbackResult.getTerminMisyatsiv());
            assertEquals(10.0, fallbackResult.getMaxStavka());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Діалог редагування: обробка типів HnuchkyVklad, OschadnyVklad, StrokovyVklad та помилок парсингу")
    public void testShowEditDialog() {
        // Setup HnuchkyVklad original mock
        HnuchkyVklad originalHnuchky = mock(HnuchkyVklad.class);
        when(originalHnuchky.getNazvaBanku()).thenReturn("Monobank");
        when(originalHnuchky.getNazvaVkladu()).thenReturn("Flexible");
        when(originalHnuchky.getValyuta()).thenReturn(Valyuta.UAH);
        when(originalHnuchky.getTerminMisyatsiv()).thenReturn(12);
        when(originalHnuchky.getMaxStavka()).thenReturn(10.0);
        when(originalHnuchky.getMaksSuma()).thenReturn(500000.0);
        when(originalHnuchky.getOpys()).thenReturn("Classic flexible");

        VkladRow mockRow = mock(VkladRow.class);
        when(mockRow.getOriginal()).thenReturn(originalHnuchky);

        try (MockedConstruction<Dialog> mockDialogConstruction = mockConstruction(Dialog.class, (mock, context) -> {
            when(mock.showAndWait()).thenReturn(java.util.Optional.empty());
            DialogPane mockPane = mock(DialogPane.class);
            when(mock.getDialogPane()).thenReturn(mockPane);
            javafx.collections.ObservableList<ButtonType> buttonTypes = javafx.collections.FXCollections.observableArrayList();
            when(mockPane.getButtonTypes()).thenReturn(buttonTypes);
        })) {
            view.showEditDialog(mockRow);

            Dialog<Vklad> mockDialog = (Dialog<Vklad>) mockDialogConstruction.constructed().get(0);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(mockDialog).setResultConverter(captor.capture());
            javafx.util.Callback<ButtonType, Vklad> converter = captor.getValue();
            // 1. Subclass checks: HnuchkyVklad
            ButtonType btnSave1 = mockDialog.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);
            Vklad resHnuchky = converter.call(btnSave1);
            assertTrue(resHnuchky instanceof HnuchkyVklad);
            assertEquals(500000.0, ((HnuchkyVklad) resHnuchky).getMaksSuma());

            // 2. Subclass checks: OschadnyVklad
            OschadnyVklad oschadny = mock(OschadnyVklad.class);
            when(oschadny.getNazvaBanku()).thenReturn("Oschad");
            when(oschadny.getNazvaVkladu()).thenReturn("Saver");
            when(oschadny.getValyuta()).thenReturn(Valyuta.EUR);
            when(mockRow.getOriginal()).thenReturn(oschadny);
            
            view.showEditDialog(mockRow);
            Dialog<Vklad> dialog2 = (Dialog<Vklad>) mockDialogConstruction.constructed().get(1);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor2 = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(dialog2).setResultConverter(captor2.capture());
            
            ButtonType btnSave2 = dialog2.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);
            Vklad resOschadny = captor2.getValue().call(btnSave2);
            assertTrue(resOschadny instanceof OschadnyVklad);

            // 3. Subclass checks: StrokovyVklad
            StrokovyVklad strokovy = mock(StrokovyVklad.class);
            when(strokovy.getNazvaBanku()).thenReturn("Idea");
            when(strokovy.getNazvaVkladu()).thenReturn("Term");
            when(strokovy.getValyuta()).thenReturn(Valyuta.USD);
            when(mockRow.getOriginal()).thenReturn(strokovy);
            
            view.showEditDialog(mockRow);
            Dialog<Vklad> dialog3 = (Dialog<Vklad>) mockDialogConstruction.constructed().get(2);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor3 = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(dialog3).setResultConverter(captor3.capture());
            
            ButtonType btnSave3 = dialog3.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);
            Vklad resStrokovy = captor3.getValue().call(btnSave3);
            assertTrue(resStrokovy instanceof StrokovyVklad);

            // 4. Cancellation checking
            assertNull(converter.call(ButtonType.CANCEL));
        }

        // Test NumberFormatException fallback values in showEditDialog
        try (MockedConstruction<Dialog> mockDialogConstruction = mockConstruction(Dialog.class, (mock, context) -> {
            DialogPane mockPane = mock(DialogPane.class);
            when(mock.getDialogPane()).thenReturn(mockPane);
            javafx.collections.ObservableList<ButtonType> buttonTypes = javafx.collections.FXCollections.observableArrayList();
            when(mockPane.getButtonTypes()).thenReturn(buttonTypes);
            doAnswer(invocation -> {
                GridPane grid = invocation.getArgument(0);
                for (javafx.scene.Node node : grid.getChildren()) {
                    if (node instanceof TextField) {
                        TextField tf = (TextField) node;
                        // Trigger format exception
                        tf.setText("invalid_number_here");
                    }
                }
                return null;
            }).when(mockPane).setContent(any());
        })) {
            when(mockRow.getOriginal()).thenReturn(originalHnuchky);
            view.showEditDialog(mockRow);
            Dialog<Vklad> mockDialog = (Dialog<Vklad>) mockDialogConstruction.constructed().get(0);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(mockDialog).setResultConverter(captor.capture());
            javafx.util.Callback<ButtonType, Vklad> converter = captor.getValue();
            ButtonType btnSave = mockDialog.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);

            // Runs fallback (should copy original properties)
            Vklad fallbackEdit = converter.call(btnSave);
            assertNotNull(fallbackEdit);
            assertEquals(originalHnuchky.getTerminMisyatsiv(), fallbackEdit.getTerminMisyatsiv());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Перевірка введення та парсингу мінімальної суми в діалогах")
    public void testMinSumFieldInDialogs() {
        // 1. Add Dialog
        try (MockedConstruction<Dialog> mockDialogConstruction = mockConstruction(Dialog.class, (mock, context) -> {
            DialogPane mockPane = mock(DialogPane.class);
            when(mock.getDialogPane()).thenReturn(mockPane);
            javafx.collections.ObservableList<ButtonType> buttonTypes = javafx.collections.FXCollections.observableArrayList();
            when(mockPane.getButtonTypes()).thenReturn(buttonTypes);

            // Populate all inputs including min sum
            doAnswer(invocation -> {
                GridPane grid = invocation.getArgument(0);
                for (javafx.scene.Node node : grid.getChildren()) {
                    if (node instanceof TextField) {
                        TextField tf = (TextField) node;
                        if ("Назва банку".equals(tf.getPromptText())) {
                            tf.setText("TestBank");
                        } else if ("Назва вкладу".equals(tf.getPromptText())) {
                            tf.setText("TestDeposit");
                        } else if ("Термін (міс.)".equals(tf.getPromptText())) {
                            tf.setText("12");
                        } else if ("Ставка (%)".equals(tf.getPromptText())) {
                            tf.setText("12.0");
                        } else if ("Мінімальна сума".equals(tf.getPromptText())) {
                            tf.setText("5000.0");
                        }
                    }
                }
                return null;
            }).when(mockPane).setContent(any());
        })) {
            view.showAddDialog();
            Dialog<Vklad> mockDialog = (Dialog<Vklad>) mockDialogConstruction.constructed().get(0);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(mockDialog).setResultConverter(captor.capture());
            javafx.util.Callback<ButtonType, Vklad> converter = captor.getValue();
            ButtonType btnOk = mockDialog.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);

            Vklad result = converter.call(btnOk);
            assertNotNull(result);
            assertNotNull(result.getRivniStavok());
            assertFalse(result.getRivniStavok().isEmpty());
            assertEquals(5000.0, result.getRivniStavok().get(0).getMinSuma());
        }

        // 2. Edit Dialog
        StrokovyVklad original = new StrokovyVklad();
        original.setNazvaBanku("Bank");
        original.setNazvaVkladu("Dep");
        original.setValyuta(Valyuta.UAH);
        original.setTerminMisyatsiv(6);
        original.setRivniStavok(Collections.singletonList(new com.deposits.model.RivenStavky(1000.0, 999999, 10.0)));

        VkladRow mockRow = mock(VkladRow.class);
        when(mockRow.getOriginal()).thenReturn(original);

        try (MockedConstruction<Dialog> mockDialogConstruction = mockConstruction(Dialog.class, (mock, context) -> {
            DialogPane mockPane = mock(DialogPane.class);
            when(mock.getDialogPane()).thenReturn(mockPane);
            javafx.collections.ObservableList<ButtonType> buttonTypes = javafx.collections.FXCollections.observableArrayList();
            when(mockPane.getButtonTypes()).thenReturn(buttonTypes);

            // Populate all inputs including edited min sum
            doAnswer(invocation -> {
                GridPane grid = invocation.getArgument(0);
                for (javafx.scene.Node node : grid.getChildren()) {
                    if (node instanceof TextField) {
                        TextField tf = (TextField) node;
                        if ("Мінімальна сума".equals(tf.getPromptText())) {
                            tf.setText("15000.0");
                        }
                    }
                }
                return null;
            }).when(mockPane).setContent(any());
        })) {
            view.showEditDialog(mockRow);
            Dialog<Vklad> mockDialog = (Dialog<Vklad>) mockDialogConstruction.constructed().get(0);
            ArgumentCaptor<javafx.util.Callback<ButtonType, Vklad>> captor = ArgumentCaptor.forClass(javafx.util.Callback.class);
            verify(mockDialog).setResultConverter(captor.capture());
            javafx.util.Callback<ButtonType, Vklad> converter = captor.getValue();
            ButtonType btnSave = mockDialog.getDialogPane().getButtonTypes().stream()
                    .filter(b -> b.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);

            Vklad result = converter.call(btnSave);
            assertNotNull(result);
            assertNotNull(result.getRivniStavok());
            assertFalse(result.getRivniStavok().isEmpty());
            assertEquals(15000.0, result.getRivniStavok().get(0).getMinSuma());
        }
    }
}
