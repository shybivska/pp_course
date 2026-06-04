package com.deposits.view;

import com.deposits.main.MainApp.VkladRow;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.util.Duration;

public abstract class BaseView {

    protected static final String C_BG           = "#F8F9FA";   
    protected static final String C_SIDEBAR      = "#1E2022";   
    protected static final String C_SIDEBAR_SECT = "#2C302E";   
    protected static final String C_CARD         = "#FFFFFF";   
    protected static final String C_CARD_BORDER  = "#E5E7EB";   
    protected static final String C_EMERALD      = "#10B981";   
    protected static final String C_EMERALD_DARK = "#059669";   
    protected static final String C_MINT         = "#34D399";   
    protected static final String C_TEXT_OBSIDIAN= "#111827";   
    protected static final String C_TEXT_MUTED   = "#6B7280";   
    protected static final String C_TEXT_LIGHT   = "#9CA3AF";   
    protected static final String C_WHITE        = "#FFFFFF";
    protected static final String C_ROW_ALT      = "#F9FAFB";   
    protected static final String C_ROW_HOVER    = "#ECFDF5";   
    protected static final String C_NAV_ACTIVE   = "#10B981";   
    protected static final String C_NAV_HOVER    = "#2C302E";   
    protected static final String C_TAG_UAH      = "#D1FAE5";   
    protected static final String C_TAG_USD      = "#FEF3C7";   
    protected static final String C_TAG_EUR      = "#DBEAFE";   
    protected static final String C_GOLD_ACCENT  = "#F59E0B";   

    public abstract javafx.scene.Parent getView();

    protected VBox card() {
        VBox c = new VBox();
        c.setPadding(new Insets(24, 28, 24, 28));
        c.setStyle(
                "-fx-background-color: " + C_CARD + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: " + C_CARD_BORDER + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(17,24,39,0.07), 20, 0, 0, 4);"
        );
        return c;
    }

    protected Label cardTitle(String text) {
        Label l = new Label(text);
        l.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: 700;" +
                        "-fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';"
        );
        return l;
    }

    protected VBox pageHeader(String title, String subtitle) {
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 26px; -fx-font-weight: 700;" +
                "-fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");
        Label s = new Label(subtitle);
        s.setStyle("-fx-font-size: 14px; -fx-text-fill: " + C_TEXT_MUTED + "; -fx-font-family: 'Segoe UI';");
        return new VBox(6, t, s);
    }

    protected TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(Double.MAX_VALUE);
        final String base =
                "-fx-background-color: " + C_BG + ";" +
                        "-fx-border-color: " + C_CARD_BORDER + ";" +
                        "-fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;" +
                        "-fx-padding: 10 14 10 14; -fx-font-size: 13px; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-prompt-text-fill: " + C_TEXT_LIGHT + ";";
        tf.setStyle(base);
        tf.focusedProperty().addListener((obs, ov, focused) ->
                tf.setStyle(base + (focused
                        ? "-fx-border-color: " + C_EMERALD + "; -fx-border-width: 2;"
                        : ""))
        );
        return tf;
    }

    protected ComboBox<String> styledCombo(String... items) {
        ComboBox<String> cb = new ComboBox<>(FXCollections.observableArrayList(items));
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle(
                "-fx-background-color: " + C_BG + ";" +
                        "-fx-border-color: " + C_CARD_BORDER + ";" +
                        "-fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;" +
                        "-fx-font-size: 13px; -fx-font-family: 'Segoe UI'; -fx-padding: 5 10 5 10; -fx-cursor: hand;"
        );
        return cb;
    }

    protected CheckBox toggleBox(String label) {
        CheckBox cb = new CheckBox(label);
        cb.setStyle("-fx-font-size: 13px; -fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");
        return cb;
    }

    protected VBox fieldGroup(String label, Control field) {
        VBox g = new VBox(6);
        HBox.setHgrow(g, Priority.ALWAYS);
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: 700;" +
                "-fx-text-fill: " + C_TEXT_MUTED + "; -fx-font-family: 'Segoe UI';");
        g.getChildren().addAll(l, field);
        return g;
    }

    protected Button accentBtn(String text) {
        Button b = new Button(text);
        b.setCursor(Cursor.HAND);
        final String base =
                "-fx-background-color: " + C_EMERALD + ";" +
                        "-fx-background-radius: 10; -fx-text-fill: white;" +
                        "-fx-font-size: 14px; -fx-font-weight: 700; -fx-font-family: 'Segoe UI';" +
                        "-fx-padding: 11 24 11 24;" +
                        "-fx-effect: dropshadow(gaussian, rgba(16,185,129,0.4), 12, 0, 0, 4);";
        final String hover =
                "-fx-background-color: " + C_EMERALD_DARK + ";" +
                        "-fx-background-radius: 10; -fx-text-fill: white;" +
                        "-fx-font-size: 14px; -fx-font-weight: 700; -fx-font-family: 'Segoe UI';" +
                        "-fx-padding: 11 24 11 24;" +
                        "-fx-effect: dropshadow(gaussian, rgba(16,185,129,0.6), 18, 0, 0, 7);";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e  -> b.setStyle(base));
        b.setOnMousePressed(e  -> b.setScaleX(0.97));
        b.setOnMouseReleased(e -> b.setScaleX(1.0));
        return b;
    }

    protected Button ghostBtn(String text) {
        Button b = new Button(text);
        b.setCursor(Cursor.HAND);
        final String base =
                "-fx-background-color: transparent;" +
                        "-fx-border-color: " + C_EMERALD + "; -fx-border-width: 1.5; -fx-border-radius: 10;" +
                        "-fx-text-fill: " + C_EMERALD_DARK + ";" +
                        "-fx-font-size: 13px; -fx-font-weight: 700; -fx-font-family: 'Segoe UI';" +
                        "-fx-padding: 9 20 9 20;";
        final String hover =
                "-fx-background-color: " + C_EMERALD + ";" +
                        "-fx-border-color: " + C_EMERALD + "; -fx-border-width: 1.5; -fx-border-radius: 10;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px; -fx-font-weight: 700; -fx-font-family: 'Segoe UI';" +
                        "-fx-padding: 9 20 9 20;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e  -> b.setStyle(base));
        b.setOnMousePressed(e  -> b.setScaleX(0.97));
        b.setOnMouseReleased(e -> b.setScaleX(1.0));
        return b;
    }

    protected ToggleButton filterToggle(String label, ToggleGroup group) {
        ToggleButton tb = new ToggleButton(label);
        tb.setToggleGroup(group);
        tb.setCursor(Cursor.HAND);
        final String inactive =
                "-fx-background-color: " + C_CARD + ";" +
                        "-fx-border-color: " + C_CARD_BORDER + "; -fx-border-width: 1.5; -fx-border-radius: 8;" +
                        "-fx-font-size: 12px; -fx-font-weight: 600; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + C_TEXT_MUTED + "; -fx-padding: 6 18 6 18; -fx-cursor: hand;";
        final String active =
                "-fx-background-color: " + C_EMERALD + ";" +
                        "-fx-border-color: " + C_EMERALD + "; -fx-border-width: 1.5; -fx-border-radius: 8;" +
                        "-fx-font-size: 12px; -fx-font-weight: 700; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: white; -fx-padding: 6 18 6 18; -fx-cursor: hand;";

        tb.setStyle(inactive);
        tb.selectedProperty().addListener((obs, ov, sel) -> tb.setStyle(sel ? active : inactive));
        tb.setOnMouseEntered(e -> { if (!tb.isSelected()) tb.setStyle(inactive + "-fx-background-color: #F0FDF4;"); });
        tb.setOnMouseExited(e  -> { if (!tb.isSelected()) tb.setStyle(inactive); });
        return tb;
    }

    protected Region hairline() {
        Region r = new Region();
        r.setPrefHeight(1);
        r.setStyle("-fx-background-color: #2C302E;");
        return r;
    }

    protected Region hdivider() {
        Region r = new Region();
        r.setPrefHeight(1);
        r.setStyle("-fx-background-color: " + C_CARD_BORDER + ";");
        VBox.setMargin(r, new Insets(2, 0, 4, 0));
        return r;
    }

    protected Label sectionLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: 700; -fx-text-fill: #4B5563;" +
                "-fx-padding: 0 0 6 12; -fx-font-family: 'Segoe UI';");
        return l;
    }

    protected Label mutedLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: " + C_TEXT_MUTED + "; -fx-font-family: 'Segoe UI';");
        return l;
    }

    protected Node tablePlaceholder(String msg) {
        Label l = new Label(msg);
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: " + C_TEXT_LIGHT + "; -fx-font-family: 'Segoe UI';");
        return l;
    }

    protected HBox detailRow(String key, String value, boolean shaded) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(13, 20, 13, 20));
        row.setStyle("-fx-background-color: " + (shaded ? "#F9FAFB" : C_CARD) + ";");

        Label k = new Label(key);
        k.setStyle("-fx-font-size: 13px; -fx-text-fill: " + C_TEXT_MUTED + "; -fx-font-family: 'Segoe UI';");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 14px; -fx-font-weight: 700;" +
                "-fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");
        row.getChildren().addAll(k, sp, v);
        return row;
    }

    protected void markError(TextField tf, String msg) {
        tf.setStyle(tf.getStyle() + "-fx-border-color: #EF4444; -fx-border-width: 2;");
        tf.setPromptText("⚠ " + msg);
        tf.setText("");
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), tf);
        shake.setByX(6); shake.setCycleCount(4); shake.setAutoReverse(true); shake.play();
    }

    protected void clearError(TextField tf) {
        String s = tf.getStyle();
        tf.setStyle(s.replaceAll("-fx-border-color:[^;]+;", "-fx-border-color: " + C_CARD_BORDER + ";")
                .replaceAll("-fx-border-width:[^;]+;", "-fx-border-width: 1.5;"));
    }

    protected void addCardHover(VBox card) {
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(130), card);
            st.setToX(1.015); st.setToY(1.015); st.play();
        });
        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(130), card);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
    }

    protected ScrollPane wrapScroll(Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle(
                "-fx-background-color: " + C_BG + ";" +
                        "-fx-background: " + C_BG + ";" +
                        "-fx-border-color: transparent;" +
                        "-fx-padding: 0;"
        );
        return sp;
    }

    protected void playEntrance(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(450), node);
        ft.setFromValue(0); ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(350), node);
        tt.setFromY(12); tt.setToY(0);
        new ParallelTransition(ft, tt).play();
    }

    protected TableView<VkladRow> buildTable() {
        TableView<VkladRow> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tv.setStyle(
                "-fx-background-color: " + C_CARD + ";" +
                        "-fx-border-color: " + C_CARD_BORDER + ";" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-font-family: 'Segoe UI'; -fx-font-size: 13px;"
        );

        TableColumn<VkladRow, String> colBank = tableCol("🏦  Банк", "bankName", 170);
        TableColumn<VkladRow, String> colName = tableCol("📌  Назва вкладу", "depositName", 210);

        TableColumn<VkladRow, String> colCurr = new TableColumn<>("💱  Валюта");
        colCurr.setCellValueFactory(new PropertyValueFactory<>("currency"));
        colCurr.setPrefWidth(90);
        colCurr.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("");
                    return;
                }
                Label tag = new Label(v);
                String bg = switch (v) {
                    case "USD" -> C_TAG_USD;
                    case "EUR" -> C_TAG_EUR;
                    default    -> C_TAG_UAH;
                };
                String fg = switch (v) {
                    case "USD" -> "#92400E";
                    case "EUR" -> "#1E40AF";
                    default    -> "#065F46";
                };
                tag.setStyle(
                        "-fx-background-color: " + bg + ";" +
                                "-fx-background-radius: 6;" +
                                "-fx-padding: 2 8 2 8;" +
                                "-fx-font-size: 11px; -fx-font-weight: 700;" +
                                "-fx-text-fill: " + fg + ";" +
                                "-fx-font-family: 'Segoe UI';"
                );
                setGraphic(tag);
                setStyle("-fx-alignment: CENTER;");
            }
        });

        TableColumn<VkladRow, Double> colRate = new TableColumn<>("📈  Ставка");
        colRate.setCellValueFactory(new PropertyValueFactory<>("rate"));
        colRate.setPrefWidth(100);
        colRate.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                    return;
                }
                setText(String.format("%.2f%%", v));
                setStyle("-fx-text-fill: " + C_EMERALD_DARK + "; -fx-font-weight: 700;" +
                        "-fx-alignment: CENTER; -fx-font-size: 13px;");
            }
        });

        TableColumn<VkladRow, Double> colProfit = new TableColumn<>("💹  Прогноз прибутку");
        colProfit.setCellValueFactory(new PropertyValueFactory<>("profit"));
        colProfit.setPrefWidth(180);
        colProfit.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                    return;
                }
                if (v == 0) {
                    setText("—");
                    setStyle("-fx-text-fill: " + C_TEXT_LIGHT + "; -fx-alignment: CENTER;");
                    return;
                }
                setText(String.format("+ %,.2f ₴", v));
                setStyle("-fx-text-fill: " + C_EMERALD + "; -fx-font-weight: 700; -fx-alignment: CENTER-LEFT;");
            }
        });

        tv.getColumns().addAll(colBank, colName, colCurr, colRate, colProfit);

        tv.setRowFactory(table -> {
            TableRow<VkladRow> row = new TableRow<>();

            row.styleProperty().bind(
                    Bindings.createStringBinding(() -> {
                                if (row.getItem() == null) return "";
                                if (row.isSelected() || row.isHover()) {
                                    return "-fx-background-color: " + C_ROW_HOVER + ";" +
                                            "-fx-border-color: transparent transparent transparent " + C_EMERALD + ";" +
                                            "-fx-border-width: 0 0 0 3;" +
                                            "-fx-padding: 0;" +
                                            "-fx-cursor: hand;";
                                }
                                boolean even = (row.getIndex() % 2 == 0);
                                return "-fx-background-color: " + (even ? C_CARD : C_ROW_ALT) + ";" +
                                        "-fx-border-color: transparent;" +
                                        "-fx-padding: 0;" +
                                        "-fx-cursor: hand;";
                            },
                            row.indexProperty(),
                            row.itemProperty(),
                            row.selectedProperty(),
                            row.hoverProperty()
                    )
            );

            return row;
        });

        return tv;
    }

    private <T> TableColumn<VkladRow, T> tableCol(String label, String prop, double width) {
        TableColumn<VkladRow, T> col = new TableColumn<>(label);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setPrefWidth(width);
        col.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(T v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(v.toString());
                    setStyle("-fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-alignment: CENTER-LEFT;");
                }
            }
        });
        return col;
    }
}
