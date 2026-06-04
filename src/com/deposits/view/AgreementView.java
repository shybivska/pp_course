package com.deposits.view;

import com.deposits.main.MainApp.VkladRow;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class AgreementView extends BaseView {

        private VBox rootContainer;
        private TextField tfPib;
        private TextField tfPhone;
        private TextField tfEmail;
        private CheckBox chkConsent;
        private Button btnGen;
        private Label genStatus;
        private VBox formCard;
        private Button goBtn;

        public AgreementView() {
                rootContainer = new VBox(28);
                rootContainer.setPadding(new Insets(36, 40, 36, 40));
                rootContainer.setStyle("-fx-background-color: " + C_BG + ";");
        }

        @Override
        public javafx.scene.Parent getView() {
                return wrapScroll(rootContainer);
        }

        public void setup(VkladRow selectedRow, double currentSuma) {
                rootContainer.getChildren().clear();

                rootContainer.getChildren().add(pageHeader("📝 Оформлення договору",
                                "Перевірте деталі та підпишіть депозитну угоду"));

                // ── Банер-попередження якщо вклад не обрано ─────────────────────
                if (selectedRow == null) {
                        HBox warn = new HBox(16);
                        warn.setPadding(new Insets(16, 20, 16, 20));
                        warn.setAlignment(Pos.CENTER_LEFT);
                        warn.setStyle(
                                        "-fx-background-color: #FFFBEB;" +
                                                        "-fx-border-color: " + C_GOLD_ACCENT + ";" +
                                                        "-fx-border-width: 0 0 0 4;" +
                                                        "-fx-border-radius: 0 10 10 0;" +
                                                        "-fx-background-radius: 0 10 10 0;");
                        Label warnTxt = new Label(
                                        "⚠️  Вклад не обрано. Перейдіть до «Пошуку», знайдіть бажаний вклад у таблиці та натисніть «Оформити договір».");
                        warnTxt.setStyle("-fx-font-size:13px;-fx-text-fill:#92400E;-fx-font-family:'Segoe UI';");
                        warnTxt.setWrapText(true);
                        goBtn = accentBtn("→ Перейти до Пошуку");
                        HBox.setHgrow(warnTxt, Priority.ALWAYS);
                        warn.getChildren().addAll(warnTxt, goBtn);
                        rootContainer.getChildren().add(warn);
                }

                // Dual Column Layout
                HBox mainRow = new HBox(24);
                mainRow.setAlignment(Pos.TOP_LEFT);

                // ─────── Ліва колонка: підсумок вкладу ──────────────────────────
                VBox depositCard = card();
                depositCard.setSpacing(0);
                depositCard.setPrefWidth(360);

                VBox depositHeader = new VBox(4);
                depositHeader.setPadding(new Insets(0, 0, 16, 0));
                depositHeader.setStyle(
                                "-fx-border-color: transparent transparent " + C_CARD_BORDER + " transparent;" +
                                                "-fx-border-width: 0 0 1 0;");

                Label depositCardTitle = new Label("Обраний вклад");
                depositCardTitle.setStyle(
                                "-fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: " + C_EMERALD + ";" +
                                                "-fx-font-family: 'Segoe UI'; -fx-padding: 0 0 12 0;");

                if (selectedRow != null) {
                        Label bigBank = new Label(selectedRow.getBankName());
                        bigBank.setStyle("-fx-font-size: 22px; -fx-font-weight: 700; -fx-text-fill: " + C_TEXT_OBSIDIAN
                                        + "; -fx-font-family: 'Segoe UI';");

                        Label depositName = new Label(selectedRow.getDepositName());
                        depositName.setStyle("-fx-font-size: 14px; -fx-text-fill: " + C_TEXT_MUTED
                                        + "; -fx-font-family: 'Segoe UI';");
                        depositHeader.getChildren().addAll(depositCardTitle, bigBank, depositName);
                } else {
                        Label na = new Label("—");
                        na.setStyle("-fx-font-size: 20px; -fx-text-fill: " + C_TEXT_LIGHT + ";");
                        depositHeader.getChildren().addAll(depositCardTitle, na);
                }

                VBox detailsGrid = new VBox(0);
                if (selectedRow != null) {
                        detailsGrid.getChildren().addAll(
                                        detailRow("📈 Відсоткова ставка",
                                                        String.format("%.2f%% річних", selectedRow.getRate()), true),
                                        detailRow("💱 Валюта", selectedRow.getCurrency(), false),
                                        detailRow("💰 Сума вкладу", currentSuma > 0
                                                        ? String.format("%,.2f ₴", currentSuma)
                                                        : "—", true),
                                        detailRow("💹 Очікуваний прибуток", selectedRow.getProfit() > 0
                                                        ? String.format("+ %,.2f ₴", selectedRow.getProfit())
                                                        : "—", false));
                }

                depositCard.getChildren().addAll(depositHeader, detailsGrid);

                // ─────── Права колонка: форма клієнта ───────────────────────────
                formCard = card();
                formCard.setSpacing(18);
                HBox.setHgrow(formCard, Priority.ALWAYS);

                Label formTitle = cardTitle("Дані клієнта");

                tfPib = styledField("Прізвище Ім'я По-батькові — повністю");
                tfPib.setMinHeight(48);
                tfPib.setStyle(tfPib.getStyle() + "-fx-font-size: 14px;");
                VBox pibGroup = fieldGroup("👤 ПІБ клієнта *", tfPib);

                tfPhone = styledField("+380 (___) ___-__-__");
                tfEmail = styledField("email@example.com");
                HBox contactsRow = new HBox(16,
                                fieldGroup("📞 Телефон", tfPhone),
                                fieldGroup("✉️  E-mail", tfEmail));
                HBox.setHgrow(contactsRow.getChildren().get(0), Priority.ALWAYS);
                HBox.setHgrow(contactsRow.getChildren().get(1), Priority.ALWAYS);

                chkConsent = toggleBox("Підтверджую правильність даних та погоджуюсь з умовами договору");
                chkConsent.setStyle("-fx-font-size:13px;-fx-text-fill:" + C_TEXT_OBSIDIAN + ";");

                btnGen = new Button("📄  Згенерувати договір (.txt)");
                btnGen.setCursor(Cursor.HAND);
                btnGen.setPrefWidth(380);
                btnGen.setPrefHeight(54);
                btnGen.setStyle(
                                "-fx-background-color: linear-gradient(to right, " + C_EMERALD_DARK + ", " + C_EMERALD
                                                + ");" +
                                                "-fx-background-radius: 12;" +
                                                "-fx-text-fill: white;" +
                                                "-fx-font-size: 16px; -fx-font-weight: 700;" +
                                                "-fx-font-family: 'Segoe UI';" +
                                                "-fx-effect: dropshadow(gaussian, rgba(16,185,129,0.45), 16, 0, 0, 5);");
                btnGen.setOnMouseEntered(e -> btnGen.setStyle(btnGen.getStyle()
                                .replace(C_EMERALD_DARK, "#047857").replace(C_EMERALD, C_EMERALD_DARK)));
                btnGen.setOnMouseExited(e -> btnGen.setStyle(
                                "-fx-background-color: linear-gradient(to right, " + C_EMERALD_DARK + ", " + C_EMERALD
                                                + ");" +
                                                "-fx-background-radius: 12;" +
                                                "-fx-text-fill: white;" +
                                                "-fx-font-size: 16px; -fx-font-weight: 700;" +
                                                "-fx-font-family: 'Segoe UI';" +
                                                "-fx-effect: dropshadow(gaussian, rgba(16,185,129,0.45), 16, 0, 0, 5);"));

                genStatus = new Label();
                genStatus.setWrapText(true);
                genStatus.setVisible(false);

                formCard.getChildren().addAll(formTitle, hdivider(), pibGroup, contactsRow, chkConsent, btnGen,
                                genStatus);

                mainRow.getChildren().addAll(depositCard, formCard);
                rootContainer.getChildren().add(mainRow);
        }

        public void showSuccessCard(String filePath, Runnable onOpenFolder) {
                btnGen.setText("Договір збережено!");
                btnGen.setStyle(
                                "-fx-background-color: " + C_EMERALD_DARK + ";" +
                                                "-fx-background-radius: 12;" +
                                                "-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: 700;" +
                                                "-fx-font-family: 'Segoe UI';" +
                                                "-fx-effect: dropshadow(gaussian, rgba(5,150,105,0.4), 14, 0, 0, 4);");

                genStatus.setVisible(false);

                // Build Premium Success Slide-in Card
                VBox successCard = new VBox(12);
                successCard.setId("successCard");
                successCard.setPadding(new Insets(16));
                successCard.setStyle(
                                "-fx-background-color: #ECFDF5;" +
                                                "-fx-border-color: transparent transparent transparent #10B981;" +
                                                "-fx-border-width: 0 0 0 4;" +
                                                "-fx-background-radius: 8;" +
                                                "-fx-border-radius: 0 8 8 0;" +
                                                "-fx-effect: dropshadow(gaussian, rgba(16,185,129,0.1), 10, 0, 0, 2);");

                HBox header = new HBox(8);
                header.setAlignment(Pos.CENTER_LEFT);
                Label checkmark = new Label("✅");
                checkmark.setStyle("-fx-font-size: 16px;");
                Label successTitle = new Label("Договір успішно збережено!");
                successTitle.setStyle(
                                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #065F46; -fx-font-family: 'Segoe UI';");
                header.getChildren().addAll(checkmark, successTitle);

                Label pathLabel = new Label(filePath);
                pathLabel.setWrapText(true);
                pathLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #047857; -fx-font-family: 'Segoe UI';");

                Button openFolderBtn = new Button("📂  Відкрити папку");
                openFolderBtn.setCursor(Cursor.HAND);
                openFolderBtn.setStyle(
                                "-fx-background-color: #10B981;" +
                                                "-fx-text-fill: white;" +
                                                "-fx-font-size: 12px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-background-radius: 6;" +
                                                "-fx-padding: 6 12 6 12;");
                openFolderBtn.setOnAction(e -> onOpenFolder.run());

                successCard.getChildren().addAll(header, pathLabel, openFolderBtn);

                // Remove previous successCard to prevent duplicates
                formCard.getChildren().removeIf(node -> node instanceof VBox && "successCard".equals(node.getId()));

                // Add to layout and animate
                successCard.setOpacity(0);
                successCard.setTranslateY(20);
                formCard.getChildren().add(successCard);

                FadeTransition ft = new FadeTransition(Duration.millis(350), successCard);
                ft.setFromValue(0);
                ft.setToValue(1);
                TranslateTransition tt = new TranslateTransition(Duration.millis(300), successCard);
                tt.setFromY(20);
                tt.setToY(0);
                new ParallelTransition(ft, tt).play();
        }

        public void showError(String message) {
                genStatus.setText(message);
                genStatus.setStyle("-fx-font-size:13px;-fx-text-fill:#DC2626;-fx-font-weight:700;");
                genStatus.setVisible(true);
        }

        public void showWarning(String message) {
                genStatus.setText(message);
                genStatus.setStyle("-fx-font-size:13px;-fx-text-fill:" + C_GOLD_ACCENT + ";-fx-font-weight:700;");
                genStatus.setVisible(true);
        }

        public void triggerPibError(String message) {
                markError(tfPib, message);
        }

        public void clearPibError() {
                clearError(tfPib);
        }

        public TextField getTfPib() {
                return tfPib;
        }

        public TextField getTfPhone() {
                return tfPhone;
        }

        public TextField getTfEmail() {
                return tfEmail;
        }

        public CheckBox getChkConsent() {
                return chkConsent;
        }

        public Button getBtnGen() {
                return btnGen;
        }

        public Label getGenStatus() {
                return genStatus;
        }

        public Button getGoBtn() {
                return goBtn;
        }
}
