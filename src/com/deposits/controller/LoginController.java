package com.deposits.controller;

import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.LoginView;
import com.deposits.view.MainLayout;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    private final Stage stage;
    private final LoginView view;
    private final DepositService service;
    private final ReportGenerator generator;

    public LoginController(Stage stage, LoginView view, DepositService service, ReportGenerator generator) {
        this.stage = stage;
        this.view = view;
        this.service = service;
        this.generator = generator;
        
        initHandlers();
    }

    private void initHandlers() {
        view.getBtnClient().setOnAction(e -> handleLogin(false));
        view.getBtnAdmin().setOnAction(e -> {
            String password = view.getPfAdmin().getText();
            if ("admin123".equals(password)) {
                view.getLblError().setVisible(false);
                handleLogin(true);
            } else {
                view.getLblError().setVisible(true);
            }
        });
    }

    private void handleLogin(boolean isAdmin) {
        MainLayout mainLayout = new MainLayout(isAdmin);
        MainController mainController = new MainController(stage, mainLayout, service, generator, isAdmin);
        
        Scene scene = stage.getScene();
        if (scene != null) {
            scene.setRoot(mainLayout.getView());
        } else {
            stage.setScene(new Scene(mainLayout.getView(), 1360, 820));
        }
    }
}
