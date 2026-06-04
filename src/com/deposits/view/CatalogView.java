package com.deposits.view;

import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.Vklad;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Comparator;

public class CatalogView extends BaseView {

    private final boolean isAdmin;
    private TableView<VkladRow> catalogTable;
    private Label countLabel;
    private Button btnAdd;
    private Button btnEdit;
    private Button btnDelete;
    private VBox page;

    private final ObservableList<VkladRow> catalogItems = FXCollections.observableArrayList();
    private final SortedList<VkladRow> sortedCatalogItems = new SortedList<>(catalogItems);

    public CatalogView(boolean isAdmin) {
        this.isAdmin = isAdmin;
        buildUI();
    }

    private void buildUI() {
        page = new VBox(24);
        page.setPadding(new Insets(36, 40, 36, 40));
        page.setStyle("-fx-background-color: " + C_BG + ";");

        page.getChildren().add(pageHeader("📂 Каталог вкладів",
                "Повний список доступних депозитів у базі даних"));

        VBox catalogCard = card();
        catalogCard.setSpacing(16);
        VBox.setVgrow(catalogCard, Priority.ALWAYS);

        HBox resultsHeader = buildSortToolbar("Всі пропозиції", sortedCatalogItems);
        catalogTable = buildTable();
        VBox.setVgrow(catalogTable, Priority.ALWAYS);
        catalogTable.setMinHeight(360);
        catalogTable.setPlaceholder(tablePlaceholder("Немає завантажених вкладів у базі даних"));
        catalogTable.setItems(sortedCatalogItems);

        countLabel = mutedLabel("Показано: 0 вкладів");

        catalogCard.getChildren().addAll(resultsHeader, hdivider());

        if (isAdmin) {
            HBox adminToolbar = new HBox(12);
            adminToolbar.setAlignment(Pos.CENTER_LEFT);
            adminToolbar.setPadding(new Insets(10, 0, 10, 0));

            btnAdd = accentBtn("➕ Додати новий вклад");

            btnEdit = accentBtn("✏️ Редагувати вклад");
            btnEdit.setStyle(
                    "-fx-background-color: #FEF3C7; -fx-text-fill: #D97706; -fx-font-weight: 600; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;");
            btnEdit.setDisable(true);

            btnDelete = accentBtn("🗑 Видалити обраний вклад");
            btnDelete.setStyle(
                    "-fx-background-color: #FEE2E2; -fx-text-fill: #DC2626; -fx-font-weight: 600; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;");
            btnDelete.setDisable(true);

            adminToolbar.getChildren().addAll(btnAdd, btnEdit, btnDelete);
            catalogCard.getChildren().add(adminToolbar);
        }

        catalogCard.getChildren().addAll(catalogTable, countLabel);
        page.getChildren().add(catalogCard);
    }

    @Override
    public javafx.scene.Parent getView() {
        return wrapScroll(page);
    }

    // Dialogue builders that display input dialogue and return filled Vklad
    public com.deposits.model.Vklad showAddDialog() {
        Dialog<com.deposits.model.Vklad> dialog = new Dialog<>();
        dialog.setTitle("Додати новий вклад");
        dialog.setHeaderText("Введіть дані для нового вкладу");

        ButtonType btnTypeOk = new ButtonType("Додати", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnTypeOk, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField bankName = new TextField();
        bankName.setPromptText("Назва банку");
        TextField depositName = new TextField();
        depositName.setPromptText("Назва вкладу");
        ComboBox<String> currency = new ComboBox<>(FXCollections.observableArrayList("UAH", "USD", "EUR"));
        currency.setValue("UAH");
        TextField term = new TextField();
        term.setPromptText("Термін (міс.)");
        TextField rate = new TextField();
        rate.setPromptText("Ставка (%)");
        TextField minSum = new TextField();
        minSum.setPromptText("Мінімальна сума");

        CheckBox cbPopovn = toggleBox("Можливість поповнення");
        CheckBox cbZnyattya = toggleBox("Дострокове зняття");
        CheckBox cbKap = toggleBox("Капіталізація відсотків");

        grid.add(new Label("Банк:"), 0, 0);
        grid.add(bankName, 1, 0);
        grid.add(new Label("Назва:"), 0, 1);
        grid.add(depositName, 1, 1);
        grid.add(new Label("Валюта:"), 0, 2);
        grid.add(currency, 1, 2);
        grid.add(new Label("Термін:"), 0, 3);
        grid.add(term, 1, 3);
        grid.add(new Label("Ставка:"), 0, 4);
        grid.add(rate, 1, 4);
        grid.add(new Label("Мін. сума:"), 0, 5);
        grid.add(minSum, 1, 5);
        grid.add(cbPopovn, 1, 6);
        grid.add(cbZnyattya, 1, 7);
        grid.add(cbKap, 1, 8);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnTypeOk) {
                com.deposits.model.StrokovyVklad vklad = new com.deposits.model.StrokovyVklad();
                vklad.setNazvaBanku(bankName.getText());
                vklad.setNazvaVkladu(depositName.getText());
                vklad.setValyuta(com.deposits.model.Valyuta.valueOf(currency.getValue()));
                try {
                    vklad.setTerminMisyatsiv(Integer.parseInt(term.getText()));
                    double r = Double.parseDouble(rate.getText());
                    double minS = minSum.getText().isEmpty() ? 0.0 : Double.parseDouble(minSum.getText());
                    vklad.setRivniStavok(
                            java.util.Collections.singletonList(new com.deposits.model.RivenStavky(minS, 999999999, r)));
                } catch (NumberFormatException ignored) {
                    vklad.setTerminMisyatsiv(12);
                    vklad.setRivniStavok(java.util.Collections
                            .singletonList(new com.deposits.model.RivenStavky(0, 999999999, 10.0)));
                }
                vklad.setYeKapitalizatsiya(cbKap.isSelected());
                vklad.setMozhnaPopovnyuvaty(cbPopovn.isSelected());
                vklad.setMozhnaZnyatyDostrokovo(cbZnyattya.isSelected());
                vklad.setOpys("Створено адміністратором");
                return vklad;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    public com.deposits.model.Vklad showEditDialog(VkladRow selected) {
        Dialog<com.deposits.model.Vklad> dialog = new Dialog<>();
        dialog.setTitle("Редагувати вклад");
        dialog.setHeaderText("Редагування інформації про вклад");

        ButtonType btnTypeSave = new ButtonType("💾 Зберегти зміни", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnTypeSave, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        com.deposits.model.Vklad original = selected.getOriginal();

        TextField bankName = new TextField(original.getNazvaBanku());
        TextField depositName = new TextField(original.getNazvaVkladu());
        ComboBox<String> currency = new ComboBox<>(FXCollections.observableArrayList("UAH", "USD", "EUR"));
        currency.setValue(original.getValyuta().name());
        TextField term = new TextField(String.valueOf(original.getTerminMisyatsiv()));
        TextField rate = new TextField(String.valueOf(original.getMaxStavka()));

        double currentMinSum = 0.0;
        if (original.getRivniStavok() != null && !original.getRivniStavok().isEmpty()) {
            currentMinSum = original.getRivniStavok().get(0).getMinSuma();
        }
        TextField minSum = new TextField(String.valueOf(currentMinSum));
        minSum.setPromptText("Мінімальна сума");

        CheckBox cbPopovn = toggleBox("Можливість поповнення");
        cbPopovn.setSelected(original.chyMozhnaPopovnyuvaty());
        CheckBox cbZnyattya = toggleBox("Дострокове зняття");
        cbZnyattya.setSelected(original.chyMozhnaZnyatyDostrokovo());
        CheckBox cbKap = toggleBox("Капіталізація відсотків");
        cbKap.setSelected(original.isYeKapitalizatsiya());

        grid.add(new Label("Банк:"), 0, 0);
        grid.add(bankName, 1, 0);
        grid.add(new Label("Назва:"), 0, 1);
        grid.add(depositName, 1, 1);
        grid.add(new Label("Валюта:"), 0, 2);
        grid.add(currency, 1, 2);
        grid.add(new Label("Термін:"), 0, 3);
        grid.add(term, 1, 3);
        grid.add(new Label("Ставка:"), 0, 4);
        grid.add(rate, 1, 4);
        grid.add(new Label("Мін. сума:"), 0, 5);
        grid.add(minSum, 1, 5);
        grid.add(cbPopovn, 1, 6);
        grid.add(cbZnyattya, 1, 7);
        grid.add(cbKap, 1, 8);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnTypeSave) {
                com.deposits.model.Vklad novyj = null;
                if (original instanceof com.deposits.model.HnuchkyVklad) {
                    novyj = new com.deposits.model.HnuchkyVklad();
                    ((com.deposits.model.HnuchkyVklad) novyj)
                            .setMaksSuma(((com.deposits.model.HnuchkyVklad) original).getMaksSuma());
                } else if (original instanceof com.deposits.model.OschadnyVklad) {
                    novyj = new com.deposits.model.OschadnyVklad();
                } else {
                    novyj = new com.deposits.model.StrokovyVklad();
                }

                novyj.setNazvaBanku(bankName.getText());
                novyj.setNazvaVkladu(depositName.getText());
                novyj.setValyuta(com.deposits.model.Valyuta.valueOf(currency.getValue()));
                try {
                    novyj.setTerminMisyatsiv(Integer.parseInt(term.getText()));
                    double r = Double.parseDouble(rate.getText());
                    double minS = minSum.getText().isEmpty() ? 0.0 : Double.parseDouble(minSum.getText());
                    novyj.setRivniStavok(
                            java.util.Collections.singletonList(new com.deposits.model.RivenStavky(minS, 999999999, r)));
                } catch (NumberFormatException ignored) {
                    novyj.setTerminMisyatsiv(original.getTerminMisyatsiv());
                    novyj.setRivniStavok(original.getRivniStavok());
                }
                novyj.setYeKapitalizatsiya(cbKap.isSelected());
                novyj.setMozhnaPopovnyuvaty(cbPopovn.isSelected());
                novyj.setMozhnaZnyatyDostrokovo(cbZnyattya.isSelected());
                novyj.setOpys(original.getOpys());
                return novyj;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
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
                "За мінімальною сумою"));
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
                        "-fx-cursor: hand;");

        sortCombo.valueProperty().addListener((obs, ov, nv) -> applySortOrder(sortedList, nv));
        applySortOrder(sortedList, sortCombo.getValue());

        row.getChildren().addAll(title, spacer, sortCombo);
        return row;
    }

    private void applySortOrder(SortedList<VkladRow> list, String order) {
        if (order == null || list == null)
            return;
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

    // Getters and interactive controls
    public Button getBtnAdd() {
        return btnAdd;
    }

    public Button getBtnEdit() {
        return btnEdit;
    }

    public Button getBtnDelete() {
        return btnDelete;
    }

    public TableView<VkladRow> getCatalogTable() {
        return catalogTable;
    }

    public Label getCountLabel() {
        return countLabel;
    }

    public ObservableList<VkladRow> getCatalogItems() {
        return catalogItems;
    }
}
