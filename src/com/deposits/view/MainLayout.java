package com.deposits.view;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class MainLayout extends BaseView {

    private final boolean isAdmin;
    private BorderPane rootPane;
    private Button btnNavSearch;
    private Button btnNavCatalog;
    private Button btnNavAgreement;
    private Button btnLogout;
    private Button activeNavBtn;

    public MainLayout(boolean isAdmin) {
        this.isAdmin = isAdmin;
        buildUI();
    }

    private void buildUI() {
        rootPane = new BorderPane();
        rootPane.setLeft(buildSidebar());
        rootPane.setStyle("-fx-background-color: " + C_BG + ";");
    }

    @Override
    public javafx.scene.Parent getView() {
        return rootPane;
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(268);
        sidebar.setStyle(
                "-fx-background-color: " + C_SIDEBAR + ";" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 24, 0.2, 4, 0);");

        VBox brand = new VBox(6);
        brand.setPadding(new Insets(32, 24, 28, 24));

        StackPane monogram = new StackPane();
        Rectangle monoBg = new Rectangle(42, 42);
        monoBg.setArcWidth(10);
        monoBg.setArcHeight(10);
        monoBg.setFill(Color.web(C_EMERALD));
        Label monoText = new Label("SD");
        monoText.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: white; -fx-font-family: 'Segoe UI';");
        monogram.getChildren().addAll(monoBg, monoText);
        monogram.setMaxWidth(42);

        Label brandName = new Label("SmartDeposit");
        brandName.setStyle("-fx-font-size: 20px; -fx-font-weight: 700; -fx-text-fill: " + C_WHITE
                + "; -fx-font-family: 'Segoe UI';");
        Label brandVersion = new Label("v2.0  ·  Фінансова платформа");
        brandVersion.setStyle("-fx-font-size: 11px; -fx-text-fill: " + C_TEXT_LIGHT + "; -fx-font-family: 'Segoe UI';");

        brand.getChildren().addAll(monogram, brandName, brandVersion);
        Region brandDiv = hairline();

        VBox nav = new VBox(4);
        nav.setPadding(new Insets(20, 12, 12, 12));

        Label navLabel = sectionLabel("НАВІГАЦІЯ");

        btnNavSearch = navButton("📊", "Пошук вкладів", "Фільтрувати та аналізувати");
        btnNavCatalog = navButton("📂", "Каталог вкладів", "Усі доступні депозити");
        btnNavAgreement = navButton("📝", "Оформити договір", "Підписати депозитну угоду");

        nav.getChildren().addAll(navLabel, btnNavSearch, btnNavCatalog, btnNavAgreement);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        btnLogout = new Button("🚪 Вийти");
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setCursor(Cursor.HAND);
        btnLogout.setStyle(
                "-fx-background-color: transparent; " +
                        "-fx-text-fill: #9CA3AF; " +
                        "-fx-font-size: 13px; " +
                        "-fx-font-weight: 600; " +
                        "-fx-padding: 10 16; " +
                        "-fx-background-radius: 8;");
        btnLogout.setOnMouseEntered(ev -> btnLogout.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.1); " +
                        "-fx-text-fill: #EF4444; " +
                        "-fx-font-size: 13px; " +
                        "-fx-font-weight: 600; " +
                        "-fx-padding: 10 16; " +
                        "-fx-background-radius: 8;"));
        btnLogout.setOnMouseExited(ev -> btnLogout.setStyle(
                "-fx-background-color: transparent; " +
                        "-fx-text-fill: #9CA3AF; " +
                        "-fx-font-size: 13px; " +
                        "-fx-font-weight: 600; " +
                        "-fx-padding: 10 16; " +
                        "-fx-background-radius: 8;"));
        VBox.setMargin(btnLogout, new Insets(0, 12, 8, 12));

        VBox statusBox = new VBox(6);
        statusBox.setPadding(new Insets(16, 16, 24, 16));
        statusBox.setStyle(
                "-fx-border-color: " + C_SIDEBAR_SECT + " transparent transparent transparent;" +
                        "-fx-border-width: 1 0 0 0;");

        HBox statusRow = new HBox(8);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        Circle dot = new Circle(5, Color.web(C_EMERALD));
        dot.setEffect(new Glow(0.6));
        Label statusText = new Label("Система активна");
        statusText.setStyle("-fx-font-size: 11px; -fx-text-fill: " + C_TEXT_LIGHT + ";-fx-font-family:'Segoe UI';");
        statusRow.getChildren().addAll(dot, statusText);

        Label dbLabel = new Label("База даних: SQLite / JDBC");
        dbLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #4B5563; -fx-font-family: 'Segoe UI';");

        statusBox.getChildren().addAll(statusRow, dbLabel);
        sidebar.getChildren().addAll(brand, brandDiv, nav, spacer, btnLogout, statusBox);

        return sidebar;
    }

    private Button navButton(String icon, String title, String sub) {
        HBox inner = new HBox(14);
        inner.setAlignment(Pos.CENTER_LEFT);
        inner.setPadding(new Insets(12, 16, 12, 14));

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 18px;");

        VBox texts = new VBox(2);
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #D1D5DB; -fx-font-family: 'Segoe UI';");
        Label s = new Label(sub);
        s.setStyle("-fx-font-size: 10px; -fx-text-fill: #6B7280; -fx-font-family: 'Segoe UI';");
        texts.getChildren().addAll(t, s);

        inner.getChildren().addAll(iconLbl, texts);

        Button btn = new Button();
        btn.setGraphic(inner);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setCursor(Cursor.HAND);
        btn.setStyle(navBtnStyle(false, false));

        btn.setOnMouseEntered(e -> {
            if (btn != activeNavBtn)
                btn.setStyle(navBtnStyle(true, false));
        });
        btn.setOnMouseExited(e -> {
            if (btn != activeNavBtn)
                btn.setStyle(navBtnStyle(false, false));
        });
        return btn;
    }

    private String navBtnStyle(boolean hover, boolean active) {
        String bg = active ? C_EMERALD : (hover ? C_NAV_HOVER : "transparent");
        return "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: transparent;" +
                "-fx-padding: 0;";
    }

    public void swapCenterNode(Node view, Button btn) {
        if (activeNavBtn != null)
            activeNavBtn.setStyle(navBtnStyle(false, false));
        activeNavBtn = btn;
        if (btn != null)
            btn.setStyle(navBtnStyle(false, true));

        Node old = rootPane.getCenter();
        if (old != null) {
            FadeTransition fo = new FadeTransition(Duration.millis(110), old);
            fo.setFromValue(1);
            fo.setToValue(0);
            fo.setOnFinished(e -> doSwapCenter(view));
            fo.play();
        } else {
            doSwapCenter(view);
        }
    }

    private void doSwapCenter(Node view) {
        rootPane.setCenter(view);
        FadeTransition fi = new FadeTransition(Duration.millis(200), view);
        fi.setFromValue(0);
        fi.setToValue(1);
        TranslateTransition ti = new TranslateTransition(Duration.millis(200), view);
        ti.setFromY(8);
        ti.setToY(0);
        new ParallelTransition(fi, ti).play();
    }

    public BorderPane getRootPane() {
        return rootPane;
    }

    public Button getBtnNavSearch() {
        return btnNavSearch;
    }

    public Button getBtnNavCatalog() {
        return btnNavCatalog;
    }

    public Button getBtnNavAgreement() {
        return btnNavAgreement;
    }

    public Button getBtnLogout() {
        return btnLogout;
    }

    public boolean isAdmin() {
        return isAdmin;
    }
}
