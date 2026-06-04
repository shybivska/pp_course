package com.deposits.controller;

import com.deposits.model.Valyuta;
import com.deposits.model.Vklad;
import com.deposits.service.DepositService;
import com.deposits.view.SearchView;
import com.deposits.main.MainApp.VkladRow;

import java.util.List;

public class SearchController {

    private final SearchView view;
    private final MainController parent;
    private final DepositService service;

    public SearchController(SearchView view, MainController parent, DepositService service) {
        this.view = view;
        this.parent = parent;
        this.service = service;

        initAnalytics();
        initHandlers();
    }

    private void initAnalytics() {
        List<Vklad> all = service.otrymatyVsi();
        int total = all.size();
        double maxRate = all.stream().mapToDouble(Vklad::getMaxStavka).max().orElse(0.0);
        view.setAnalytics(total, maxRate);
    }

    private void initHandlers() {
        view.getSearchTable().getSelectionModel().selectedItemProperty().addListener((obs, ov, nv) -> {
            if (nv != null) {
                parent.setSelectedVkladRow(nv);
                view.getBtnApply().setDisable(false);
                view.getSelHint().setText("✔  " + nv.getBankName() + " — " + nv.getDepositName());
                view.getSelHint().setStyle(
                        "-fx-text-fill: #059669; -fx-font-weight: 600; -fx-font-family: 'Segoe UI'; -fx-font-size: 12px;");
            }
        });

        view.getBtnSearch().setOnAction(e -> {
            String sumaStr = view.getTfSuma().getText().trim().replace(" ", "").replace(",", ".");
            String termStr = view.getTfTerm().getText().trim();

            if (sumaStr.isEmpty()) {
                view.getTfSuma().setStyle("-fx-border-color: #EF4444; -fx-border-width: 2;");
                view.getTfSuma().setPromptText("⚠ Введіть суму");
                return;
            }

            double suma;
            try {
                suma = Double.parseDouble(sumaStr);
                if (suma <= 0)
                    throw new NumberFormatException();
                view.getTfSuma().setStyle(""); // Clear error styling
            } catch (NumberFormatException ex) {
                view.getTfSuma().setStyle("-fx-border-color: #EF4444; -fx-border-width: 2;");
                view.getTfSuma().setPromptText("⚠ Некоректна сума");
                return;
            }

            parent.setCurrentSuma(suma);
            parent.setCurrentTerm(termStr);

            Valyuta val = Valyuta.valueOf(view.getCbCurrency().getValue());
            boolean kap = view.getChkKap().isSelected();
            boolean pov = view.getChkPov().isSelected();
            boolean dost = view.getChkDost().isSelected();

            int termMonths = 0;
            if (!termStr.isEmpty()) {
                try {
                    termMonths = Integer.parseInt(termStr);
                } catch (NumberFormatException ignored) {
                }
            }

            List<Vklad> results = service.pidibraty(null, suma, val, pov, dost, kap, termMonths);

            view.getSearchResults().clear();
            for (Vklad v : results) {
                double rate = v.getStavkaDlyaSumy(suma);
                double profit = service.rozrakhuvatyPrybutok(v, suma);
                view.getSearchResults().add(
                        new VkladRow(v.getNazvaBanku(), v.getNazvaVkladu(), v.getValyuta().name(), rate, profit, v));
            }
        });

        view.getBtnApply().setOnAction(e -> {
            if (parent.getSelectedVkladRow() != null) {
                parent.navigateToAgreement();
            }
        });
    }
}
