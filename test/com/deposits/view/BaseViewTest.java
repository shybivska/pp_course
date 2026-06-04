package com.deposits.view;

import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.StrokovyVklad;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Вичерпні модульні тести для BaseView (100% покриття)")
public class BaseViewTest extends ApplicationTest {

    private static class BaseViewImpl extends BaseView {
        private final VBox root = new VBox();
        @Override
        public javafx.scene.Parent getView() {
            return root;
        }
    }

    private BaseViewImpl baseView;
    private TableView<VkladRow> tableView;
    private VkladRow v1;
    private VkladRow v2;
    private VkladRow v3;

    @Override
    public void start(Stage stage) throws Exception {
        baseView = new BaseViewImpl();
        tableView = baseView.buildTable();

        StrokovyVklad original = new StrokovyVklad();
        v1 = new VkladRow("BankA", "DepA", "USD", 12.5, 500.0, original);
        v2 = new VkladRow("BankB", "DepB", "EUR", 10.0, 0.0, original);
        v3 = new VkladRow("BankC", "DepC", "UAH", 8.0, 100.0, original);

        tableView.getItems().addAll(v1, v2, v3);

        Scene scene = new Scene(tableView, 800, 600);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    @DisplayName("Базові компоненти: Картки, заголовки, поля вводу, чекбокси")
    void testBasicUIHelpers() {
        VBox card = baseView.card();
        assertNotNull(card);
        assertTrue(card.getStyle().contains("-fx-background-color"));

        Label title = baseView.cardTitle("Тест");
        assertEquals("Тест", title.getText());
        assertTrue(title.getStyle().contains("-fx-font-size"));

        VBox header = baseView.pageHeader("Головна", "Підзаголовок");
        assertEquals(2, header.getChildren().size());
        assertEquals("Головна", ((Label) header.getChildren().get(0)).getText());
        assertEquals("Підзаголовок", ((Label) header.getChildren().get(1)).getText());

        TextField tf = baseView.styledField("Введіть дані");
        assertEquals("Введіть дані", tf.getPromptText());

        ComboBox<String> cb = baseView.styledCombo("UAH", "USD");
        assertEquals(2, cb.getItems().size());

        CheckBox checkbox = baseView.toggleBox("Погоджуюсь");
        assertEquals("Погоджуюсь", checkbox.getText());

        VBox group = baseView.fieldGroup("Назва поля", tf);
        assertEquals(2, group.getChildren().size());
        assertEquals("Назва поля", ((Label) group.getChildren().get(0)).getText());
        assertEquals(tf, group.getChildren().get(1));
    }

    @Test
    @DisplayName("Кнопки: Акцентні та прозорі кнопоки з ховерами")
    void testButtonHelpers() {
        Button accBtn = baseView.accentBtn("Зберегти");
        assertEquals("Зберегти", accBtn.getText());

        interact(() -> {
            accBtn.getOnMouseEntered().handle(null);
            accBtn.getOnMouseExited().handle(null);
            accBtn.getOnMousePressed().handle(null);
            accBtn.getOnMouseReleased().handle(null);
        });

        Button ghBtn = baseView.ghostBtn("Назад");
        assertEquals("Назад", ghBtn.getText());

        interact(() -> {
            ghBtn.getOnMouseEntered().handle(null);
            ghBtn.getOnMouseExited().handle(null);
            ghBtn.getOnMousePressed().handle(null);
            ghBtn.getOnMouseReleased().handle(null);
        });
    }

    @Test
    @DisplayName("Перемикач: Фільтр-кнопка (Toggle) зі зміною виділення")
    void testFilterToggle() {
        ToggleGroup group = new ToggleGroup();
        ToggleButton tb = baseView.filterToggle("Термін", group);
        assertEquals("Термін", tb.getText());

        interact(() -> {
            tb.getOnMouseEntered().handle(null);
            tb.getOnMouseExited().handle(null);

            tb.setSelected(true);
            assertTrue(tb.isSelected());

            tb.setSelected(false);
            assertFalse(tb.isSelected());
        });
    }

    @Test
    @DisplayName("Розділювачі, мітки та заповнювачі таблиць")
    void testDividersAndLabels() {
        assertNotNull(baseView.hairline());
        assertNotNull(baseView.hdivider());

        Label sect = baseView.sectionLabel("Секція");
        assertEquals("Секція", sect.getText());

        Label muted = baseView.mutedLabel("Неактивний");
        assertEquals("Неактивний", muted.getText());

        Node placeholder = baseView.tablePlaceholder("Немає даних");
        assertEquals("Немає даних", ((Label) placeholder).getText());
    }

    @Test
    @DisplayName("Детальні рядки та маркування помилок")
    void testDetailRowsAndErrors() {
        HBox rowShaded = baseView.detailRow("Ключ", "Значення", true);
        assertEquals(3, rowShaded.getChildren().size());
        assertEquals("Ключ", ((Label) rowShaded.getChildren().get(0)).getText());
        assertEquals("Значення", ((Label) rowShaded.getChildren().get(2)).getText());

        HBox rowNormal = baseView.detailRow("К", "З", false);
        assertNotNull(rowNormal);

        TextField tf = new TextField();
        interact(() -> {
            baseView.markError(tf, "Невірний ввід");
            baseView.clearError(tf);
        });
    }

    @Test
    @DisplayName("Анімації входу та скроли")
    void testAnimationsAndScrolls() {
        VBox card = new VBox();
        ScrollPane sp = baseView.wrapScroll(card);
        assertEquals(card, sp.getContent());

        interact(() -> {
            baseView.addCardHover(card);
            card.getOnMouseEntered().handle(null);
            card.getOnMouseExited().handle(null);
            
            baseView.playEntrance(card);
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("Таблиця: Генерація та повне тестування Cell/Row Factories")
    void testTableFactoryAndCells() throws Exception {
        assertNotNull(tableView);
        assertEquals(5, tableView.getColumns().size());

        // 1. Тестуємо Cell Factory для Валюти (USD, EUR, UAH)
        TableColumn<VkladRow, String> colCurr = (TableColumn<VkladRow, String>) tableView.getColumns().get(2);
        TableCell<VkladRow, String> cellCurr = (TableCell<VkladRow, String>) colCurr.getCellFactory().call(colCurr);
        Method updateItemCurr = cellCurr.getClass().getDeclaredMethod("updateItem", Object.class, boolean.class);
        updateItemCurr.setAccessible(true);

        interact(() -> {
            try {
                // Null / Empty
                updateItemCurr.invoke(cellCurr, null, true);
                assertNull(cellCurr.getGraphic());

                // USD
                updateItemCurr.invoke(cellCurr, "USD", false);
                assertNotNull(cellCurr.getGraphic());
                assertEquals("USD", ((Label) cellCurr.getGraphic()).getText());

                // EUR
                updateItemCurr.invoke(cellCurr, "EUR", false);
                assertEquals("EUR", ((Label) cellCurr.getGraphic()).getText());

                // UAH (Default)
                updateItemCurr.invoke(cellCurr, "UAH", false);
                assertEquals("UAH", ((Label) cellCurr.getGraphic()).getText());
            } catch (Exception e) {
                fail(e);
            }
        });

        // 2. Тестуємо Cell Factory для Ставки
        TableColumn<VkladRow, Double> colRate = (TableColumn<VkladRow, Double>) tableView.getColumns().get(3);
        TableCell<VkladRow, Double> cellRate = (TableCell<VkladRow, Double>) colRate.getCellFactory().call(colRate);
        Method updateItemRate = cellRate.getClass().getDeclaredMethod("updateItem", Object.class, boolean.class);
        updateItemRate.setAccessible(true);

        interact(() -> {
            try {
                updateItemRate.invoke(cellRate, null, true);
                assertNull(cellRate.getText());

                updateItemRate.invoke(cellRate, 12.5, false);
                assertEquals("12,50%", cellRate.getText().replace(".", ","));
            } catch (Exception e) {
                fail(e);
            }
        });

        // 3. Тестуємо Cell Factory для Прогнозу Прибутку (0.0 vs Positive)
        TableColumn<VkladRow, Double> colProfit = (TableColumn<VkladRow, Double>) tableView.getColumns().get(4);
        TableCell<VkladRow, Double> cellProfit = (TableCell<VkladRow, Double>) colProfit.getCellFactory().call(colProfit);
        Method updateItemProfit = cellProfit.getClass().getDeclaredMethod("updateItem", Object.class, boolean.class);
        updateItemProfit.setAccessible(true);

        interact(() -> {
            try {
                updateItemProfit.invoke(cellProfit, null, true);
                assertNull(cellProfit.getText());

                // 0.0 profit
                updateItemProfit.invoke(cellProfit, 0.0, false);
                assertEquals("—", cellProfit.getText());

                // Positive profit
                updateItemProfit.invoke(cellProfit, 500.5, false);
                assertTrue(cellProfit.getText().contains("500,50") || cellProfit.getText().contains("500.50"));
            } catch (Exception e) {
                fail(e);
            }
        });

        // 4. Тестуємо TableCol (Default columns like Bank & Name)
        TableColumn<VkladRow, Object> colBank = (TableColumn<VkladRow, Object>) tableView.getColumns().get(0);
        TableCell<VkladRow, Object> cellBank = (TableCell<VkladRow, Object>) colBank.getCellFactory().call(colBank);
        Method updateItemBank = cellBank.getClass().getDeclaredMethod("updateItem", Object.class, boolean.class);
        updateItemBank.setAccessible(true);

        interact(() -> {
            try {
                updateItemBank.invoke(cellBank, null, true);
                assertNull(cellBank.getText());

                updateItemBank.invoke(cellBank, "MegaBank", false);
                assertEquals("MegaBank", cellBank.getText());
            } catch (Exception e) {
                fail(e);
            }
        });

        // 5. Тестуємо Row Factory та стилі рядків (even, odd, hover, selected) за допомогою реальної сцени та Robot
        TableRow<VkladRow> row0 = lookup(".table-row-cell").nth(0).queryAs(TableRow.class);
        TableRow<VkladRow> row1 = lookup(".table-row-cell").nth(1).queryAs(TableRow.class);

        assertNotNull(row0);
        assertNotNull(row1);

        // Перевіряємо початкові стилі парних/непарних рядків
        assertTrue(row0.styleProperty().get().contains("#FFFFFF") || row0.getStyle().contains("#FFFFFF"));
        assertTrue(row1.styleProperty().get().contains("#F9FAFB") || row1.getStyle().contains("#F9FAFB"));

        // Рухаємо мишку на перший рядок (row0) для активації ховера
        moveTo(row0);
        
        // Має застосуватись колір ховера (#ECFDF5) та зелена плашка зліва (#10B981)
        assertTrue(row0.styleProperty().get().contains("#ECFDF5"));
        assertTrue(row0.styleProperty().get().contains("#10B981"));

        // Рухаємо мишку на другий рядок (row1)
        moveTo(row1);
        
        // Перший рядок повертається в початковий стан (#FFFFFF)
        assertTrue(row0.styleProperty().get().contains("#FFFFFF"));
        // Другий рядок отримує колір ховера (#ECFDF5) та плашку зліва (#10B981)
        assertTrue(row1.styleProperty().get().contains("#ECFDF5"));
        assertTrue(row1.styleProperty().get().contains("#10B981"));
        
        // Також перевіримо поведінку при виділенні (selected)
        interact(() -> {
            tableView.getSelectionModel().select(0);
        });
        // Перший рядок виділений, тому навіть без наведення мишки (мишка на row1)
        // він має залишатися у виділеному стилі (#ECFDF5 та зелена плашка зліва #10B981)
        assertTrue(row0.styleProperty().get().contains("#ECFDF5"));
        assertTrue(row0.styleProperty().get().contains("#10B981"));
        
        // Також перевіримо RowFactory коли елемент null (через рефлексію або виклик rowFactory)
        TableRow<VkladRow> rowNull = (TableRow<VkladRow>) tableView.getRowFactory().call(tableView);
        assertNotNull(rowNull);
        interact(() -> {
            rowNull.setItem(null);
        });
        assertEquals("", rowNull.styleProperty().get());
    }
}
