package com.deposits.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class LoginView extends BaseView {

    private Button btnClient;
    private Button btnAdmin;
    private PasswordField pfAdmin;
    private Label lblError;
    private BorderPane root;

    public LoginView() {
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + C_BG + ";");

        VBox centerBox = new VBox(32);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setMaxWidth(480);
        centerBox.setMaxHeight(500);
        
        VBox brandBox = new VBox(12);
        brandBox.setAlignment(Pos.CENTER);
        
        StackPane monogram = new StackPane();
        Rectangle monoBg = new Rectangle(64, 64);
        monoBg.setArcWidth(16);
        monoBg.setArcHeight(16);
        monoBg.setFill(Color.web(C_EMERALD));
        Label monoText = new Label("SD");
        monoText.setStyle("-fx-font-size: 24px; -fx-font-weight: 700; -fx-text-fill: white; -fx-font-family: 'Segoe UI';");
        monogram.getChildren().addAll(monoBg, monoText);
        
        Label brandName = new Label("SmartDeposit v2.0");
        brandName.setStyle("-fx-font-size: 28px; -fx-font-weight: 700; -fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");
        Label brandDesc = new Label("Система управління банківськими вкладами");
        brandDesc.setStyle("-fx-font-size: 14px; -fx-text-fill: " + C_TEXT_MUTED + "; -fx-font-family: 'Segoe UI';");
        
        brandBox.getChildren().addAll(monogram, brandName, brandDesc);

        VBox loginCard = card();
        loginCard.setPadding(new Insets(40));
        loginCard.setSpacing(24);
        loginCard.setAlignment(Pos.CENTER);

        Label lblClient = new Label("Вхід для клієнтів");
        lblClient.setStyle("-fx-font-size: 16px; -fx-font-weight: 600; -fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");
        
        btnClient = accentBtn("Увійти як Клієнт");
        btnClient.setMaxWidth(Double.MAX_VALUE);

        Region divider = hairline();
        divider.setPadding(new Insets(10, 0, 10, 0));

        Label lblAdmin = new Label("Вхід для адміністраторів");
        lblAdmin.setStyle("-fx-font-size: 16px; -fx-font-weight: 600; -fx-text-fill: " + C_TEXT_OBSIDIAN + "; -fx-font-family: 'Segoe UI';");

        pfAdmin = new PasswordField();
        pfAdmin.setPromptText("Пароль адміністратора...");
        pfAdmin.setStyle("-fx-background-color: #F9FAFB; -fx-border-color: #D1D5DB; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10; -fx-font-size: 14px; -fx-font-family: 'Segoe UI';");
        
        lblError = new Label("Невірний пароль!");
        lblError.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        lblError.setVisible(false);

        btnAdmin = accentBtn("Увійти як Адміністратор");
        btnAdmin.setMaxWidth(Double.MAX_VALUE);
        btnAdmin.setStyle("-fx-background-color: " + C_SIDEBAR + "; -fx-text-fill: white; -fx-font-weight: 600; -fx-padding: 10 20; -fx-background-radius: 6; -fx-cursor: hand;");

        VBox adminBox = new VBox(12, lblAdmin, pfAdmin, lblError, btnAdmin);
        adminBox.setAlignment(Pos.CENTER_LEFT);

        VBox clientBox = new VBox(12, lblClient, btnClient);
        clientBox.setAlignment(Pos.CENTER_LEFT);

        loginCard.getChildren().addAll(clientBox, divider, adminBox);
        centerBox.getChildren().addAll(brandBox, loginCard);
        
        root.setCenter(centerBox);
    }

    @Override
    public Parent getView() {
        return root;
    }

    public Button getBtnClient() { return btnClient; }
    public Button getBtnAdmin() { return btnAdmin; }
    public PasswordField getPfAdmin() { return pfAdmin; }
    public Label getLblError() { return lblError; }
}
