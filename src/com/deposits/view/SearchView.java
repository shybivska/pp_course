package com.deposits.view;

import com.deposits.main.MainApp.VkladRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.Comparator;

public class SearchView extends BaseView {

    private TextField tfSuma;
    private TextField tfTerm;
    private ComboBox<String> cbCurrency;
    private CheckBox chkKap;
    private CheckBox chkPov;
    private CheckBox chkDost;
    private Button btnSearch;
    private Button btnApply;
    private TableView<VkladRow> searchTable;
    private Label selHint;
    private VBox page;
    
    private final ObservableList<VkladRow> searchResults = FXCollections.observableArrayList();
    private final SortedList<VkladRow> sortedSearchResults = new SortedList<>(searchResults);

    public SearchView() {
        buildUI();
    }

    private void buildUI() {
        page = new VBox(24);
        page.setPadding(new Insets(36, 40, 36, 40));
        page.setStyle("-fx-background-color: " + C_BG + ";");

        page.getChildren().add(pageHeader("📊 Пошук вкладів",
                "Оберіть параметри — знайдемо найвигідніші пропозиції"));

        VBox filterCard = card();
        filterCard.setSpacing(20);

        Label filterTitle = cardTitle("Параметри пошуку");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(16);

        tfSuma = styledField("Наприклад: 50 000");
        tfTerm = styledField("Кількість місяців");
        cbCurrency = styledCombo("UAH", "USD", "EUR");
        cbCurrency.setValue("UAH");

        grid.add(fieldGroup("💰 Сума вкладу", tfSuma),     0, 0);
        grid.add(fieldGroup("📅 Термін (міс.)", tfTerm),    1, 0);
        grid.add(fieldGroup("💱 Валюта", cbCurrency),       2, 0);

        ColumnConstraints cc1 = new ColumnConstraints(); cc1.setPercentWidth(38);
        ColumnConstraints cc2 = new ColumnConstraints(); cc2.setPercentWidth(26);
        ColumnConstraints cc3 = new ColumnConstraints(); cc3.setPercentWidth(20);
        grid.getColumnConstraints().addAll(cc1, cc2, cc3);

        chkKap  = toggleBox("💹 Капіталізація відсотків");
        chkPov  = toggleBox("➕ Поповнення рахунку");
        chkDost = toggleBox("📤 Дострокове зняття");

        HBox checks = new HBox(28, chkKap, chkPov, chkDost);
        checks.setAlignment(Pos.CENTER_LEFT);

        btnSearch = accentBtn("🔍  Знайти підходящі вклади");
        btnSearch.setPrefWidth(300);

        HBox searchBtnRow = new HBox(btnSearch);
        searchBtnRow.setAlignment(Pos.CENTER_LEFT);

        filterCard.getChildren().addAll(filterTitle, hdivider(), grid, checks, searchBtnRow);

        VBox resultsCard = card();
        resultsCard.setSpacing(14);
        VBox.setVgrow(resultsCard, Priority.ALWAYS);

        searchTable = buildTable();
        VBox.setVgrow(searchTable, Priority.ALWAYS);
        searchTable.setMinHeight(280);
        searchTable.setPlaceholder(tablePlaceholder("Введіть параметри і натисніть «Знайти» — результати з'являться тут"));

        selHint = mutedLabel("Оберіть рядок, щоб продовжити");
        btnApply = ghostBtn("📝  Оформити договір за обраним вкладом");
        btnApply.setDisable(true);

        HBox applyRow = new HBox(16, btnApply, selHint);
        applyRow.setAlignment(Pos.CENTER_LEFT);

        HBox resultsHeader = buildSortToolbar("Результати пошуку", sortedSearchResults);
        searchTable.setItems(sortedSearchResults);

        resultsCard.getChildren().addAll(resultsHeader, hdivider(), searchTable, applyRow);
        page.getChildren().addAll(filterCard, resultsCard);
    }

    @Override
    public javafx.scene.Parent getView() {
        return wrapScroll(page);
    }

    public void setAnalytics(int totalDeposits, double maxStavka) {
        // Inserts analytics bar as second element in page
        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER_LEFT);

        VBox c1 = analyticsCard(C_EMERALD, String.format("%.1f%% річних", maxStavka), "Найвища ставка", "Максимальна серед поточних пропозицій");
        HBox.setHgrow(c1, Priority.ALWAYS);

        VBox c2 = analyticsCard(C_GOLD_ACCENT, String.valueOf(totalDeposits), "Вкладів у базі", "Актуальні банківські продукти");
        HBox.setHgrow(c2, Priority.ALWAYS);

        VBox c3 = analyticsCard("#6366F1", "UAH", "Популярна валюта", "Найбільш затребувана серед клієнтів");
        HBox.setHgrow(c3, Priority.ALWAYS);

        bar.getChildren().addAll(c1, c2, c3);
        
        // Remove old if exists
        if (page.getChildren().size() > 2 && page.getChildren().get(1) instanceof HBox) {
            page.getChildren().remove(1);
        }
        page.getChildren().add(1, bar);
    }

    private VBox analyticsCard(String accentColor, String value, String title, String subtitle) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setStyle(
                "-fx-background-color: " + C_CARD + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: " + C_CARD_BORDER + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 16, 0, 0, 4);"
        );

        Rectangle bar = new Rectangle(48, 4);
        bar.setArcWidth(4); bar.setArcHeight(4);
        bar.setFill(Color.web(accentColor));

        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: 700; -fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");

        Label subLbl = new Label(subtitle);
        subLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + C_TEXT_LIGHT + "; -fx-font-family: 'Segoe UI';");
        subLbl.setWrapText(true);

        card.getChildren().addAll(bar, valLbl, titleLbl, subLbl);
        addCardHover(card);
        return card;
    }

    private HBox buildSortToolbar(String titleText, SortedList<VkladRow> sortedList) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);

        Label title = cardTitle(titleText);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ComboBox<String> sortCombo = new ComboBox<>(FXCollections.observableArrayList(
                "Спочатку найвища ставка",
                "За назвою банку (А→Я)",
                "За мінімальною сумою"
        ));
        sortCombo.setValue("Спочатку найвища ставка");
        sortCombo.setStyle(
                "-fx-background-color: " + C_CARD + ";" +
                        "-fx-border-color: " + C_CARD_BORDER + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-pref-width: 260px;" +
                        "-fx-cursor: hand;"
        );

        sortCombo.valueProperty().addListener((obs, ov, nv) -> applySortOrder(sortedList, nv));
        applySortOrder(sortedList, sortCombo.getValue());

        row.getChildren().addAll(title, spacer, sortCombo);
        return row;
    }

    private void applySortOrder(SortedList<VkladRow> list, String order) {
        if (order == null || list == null) return;
        switch (order) {
            case "Спочатку найвища ставка" ->
                    list.setComparator(Comparator.comparingDouble(VkladRow::getRate).reversed());
            case "За назвою банку (А→Я)" ->
                    list.setComparator(Comparator.comparing(VkladRow::getBankName,
                            java.text.Collator.getInstance(new java.util.Locale("uk"))));
            case "За мінімальною сумою" ->
                    list.setComparator(Comparator.comparingDouble(VkladRow::getProfit));
            default -> list.setComparator(null);
        }
    }

    // Interactive node getters
    public TextField getTfSuma() { return tfSuma; }
    public TextField getTfTerm() { return tfTerm; }
    public ComboBox<String> getCbCurrency() { return cbCurrency; }
    public CheckBox getChkKap() { return chkKap; }
    public CheckBox getChkPov() { return chkPov; }
    public CheckBox getChkDost() { return chkDost; }
    public Button getBtnSearch() { return btnSearch; }
    public Button getBtnApply() { return btnApply; }
    public TableView<VkladRow> getSearchTable() { return searchTable; }
    public Label getSelHint() { return selHint; }
    public ObservableList<VkladRow> getSearchResults() { return searchResults; }
}
