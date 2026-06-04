package com.deposits.controller;

import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.*;
import com.deposits.main.MainApp.VkladRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;

public class MainController {

    private final Stage stage;
    private final MainLayout layout;
    private final DepositService service;
    private final ReportGenerator generator;
    private final boolean isAdmin;

    // Shared UI States
    private VkladRow selectedVkladRow = null;
    private double currentSuma = 0.0;
    private String currentTerm = "";
    private final ObservableList<VkladRow> allDeposits = FXCollections.observableArrayList();

    public MainController(Stage stage, MainLayout layout, DepositService service, ReportGenerator generator, boolean isAdmin) {
        this.stage = stage;
        this.layout = layout;
        this.service = service;
        this.generator = generator;
        this.isAdmin = isAdmin;

        // Initialize shared list with data
        loadDefaultDeposits();
        
        initHandlers();
        
        // Initial view
        navigateToSearch();
    }

    private void loadDefaultDeposits() {
        allDeposits.clear();
        for (com.deposits.model.Vklad v : service.otrymatyVsi()) {
            double rate = v.getMaxStavka();
            allDeposits.add(new VkladRow(v.getNazvaBanku(), v.getNazvaVkladu(), v.getValyuta().name(), rate, 0.0, v));
        }
    }

    private void initHandlers() {
        layout.getBtnNavSearch().setOnAction(e -> navigateToSearch());
        layout.getBtnNavCatalog().setOnAction(e -> navigateToCatalog());
        layout.getBtnNavAgreement().setOnAction(e -> navigateToAgreement());
        layout.getBtnLogout().setOnAction(e -> handleLogout());
    }

    public void navigateToSearch() {
        SearchView view = new SearchView();
        SearchController controller = new SearchController(view, this, service);
        layout.swapCenterNode(view.getView(), layout.getBtnNavSearch());
    }

    public void navigateToCatalog() {
        CatalogView view = new CatalogView(isAdmin);
        CatalogController controller = new CatalogController(view, this, service);
        layout.swapCenterNode(view.getView(), layout.getBtnNavCatalog());
    }

    public void navigateToAgreement() {
        AgreementView view = new AgreementView();
        AgreementController controller = new AgreementController(stage, view, this, service, generator);
        layout.swapCenterNode(view.getView(), layout.getBtnNavAgreement());
    }

    private void handleLogout() {
        LoginView loginView = new LoginView();
        LoginController loginController = new LoginController(stage, loginView, service, generator);
        
        stage.getScene().setRoot(loginView.getView());
    }

    // Getters and Setters for shared state
    public VkladRow getSelectedVkladRow() { return selectedVkladRow; }
    public void setSelectedVkladRow(VkladRow selectedVkladRow) { this.selectedVkladRow = selectedVkladRow; }

    public double getCurrentSuma() { return currentSuma; }
    public void setCurrentSuma(double currentSuma) { this.currentSuma = currentSuma; }

    public String getCurrentTerm() { return currentTerm; }
    public void setCurrentTerm(String currentTerm) { this.currentTerm = currentTerm; }

    public ObservableList<VkladRow> getAllDeposits() { return allDeposits; }
    public boolean isAdmin() { return isAdmin; }
}
