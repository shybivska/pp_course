package com.deposits.controller;

import com.deposits.model.Vklad;
import com.deposits.service.DepositService;
import com.deposits.view.CatalogView;
import com.deposits.main.MainApp.VkladRow;

import java.util.List;

public class CatalogController {

    private final CatalogView view;
    private final MainController parent;
    private final DepositService service;

    public CatalogController(CatalogView view, MainController parent, DepositService service) {
        this.view = view;
        this.parent = parent;
        this.service = service;

        loadCatalogData();
        initHandlers();
    }

    private void loadCatalogData() {
        view.getCatalogItems().clear();
        List<Vklad> all = service.otrymatyVsi();
        for (Vklad v : all) {
            double rate = v.getMaxStavka();
            view.getCatalogItems().add(new VkladRow(v.getNazvaBanku(), v.getNazvaVkladu(), v.getValyuta().name(), rate, 0.0, v));
        }
        view.getCountLabel().setText("Показано: " + all.size() + " вкладів");
        
        // Also sync the shared list in parent
        parent.getAllDeposits().clear();
        parent.getAllDeposits().addAll(view.getCatalogItems());
    }

    private void initHandlers() {
        view.getCatalogTable().getSelectionModel().selectedItemProperty().addListener((obs, ov, nv) -> {
            boolean hasSelection = (nv != null);
            if (parent.isAdmin()) {
                view.getBtnEdit().setDisable(!hasSelection);
                view.getBtnDelete().setDisable(!hasSelection);
            }
        });

        if (parent.isAdmin()) {
            view.getBtnAdd().setOnAction(e -> {
                Vklad novyj = view.showAddDialog();
                if (novyj != null) {
                    service.dodatyNovyjVklad(novyj);
                    loadCatalogData();
                }
            });

            view.getBtnEdit().setOnAction(e -> {
                VkladRow selected = view.getCatalogTable().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    Vklad novyj = view.showEditDialog(selected);
                    if (novyj != null) {
                        service.onovytyVklad(selected.getOriginal(), novyj);
                        loadCatalogData();
                    }
                }
            });

            view.getBtnDelete().setOnAction(e -> {
                VkladRow selected = view.getCatalogTable().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    service.vydalytyVklad(selected.getOriginal());
                    loadCatalogData();
                }
            });
        }
    }
}
