package com.deposits.controller;

import com.deposits.main.MainApp.VkladRow;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.AgreementView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class AgreementController {

    private final Stage stage;
    private final AgreementView view;
    private final MainController parent;
    private final DepositService service;
    private final ReportGenerator generator;

    public AgreementController(Stage stage, AgreementView view, MainController parent, DepositService service, ReportGenerator generator) {
        this.stage = stage;
        this.view = view;
        this.parent = parent;
        this.service = service;
        this.generator = generator;

        init();
    }

    private void init() {
        VkladRow selectedRow = parent.getSelectedVkladRow();
        double currentSuma = parent.getCurrentSuma();

        view.setup(selectedRow, currentSuma);

        if (selectedRow == null) {
            if (view.getGoBtn() != null) {
                view.getGoBtn().setOnAction(e -> parent.navigateToSearch());
            }
        } else {
            view.getBtnGen().setOnAction(evt -> {
                String pib = view.getTfPib().getText().trim();
                if (pib.isEmpty() || pib.split("\\s+").length < 2) {
                    view.triggerPibError("Введіть повне ПІБ (мінімум прізвище та ім'я)");
                    return;
                }
                if (!view.getChkConsent().isSelected()) {
                    view.showWarning("⚠  Підтвердіть згоду з умовами договору");
                    return;
                }
                view.clearPibError();

                try {
                    String[] pibParts = pib.split("\\s+");
                    String lastName = pibParts.length > 0 ? pibParts[0] : "Клієнт";
                    String bankName = selectedRow.getBankName().replaceAll("\\s+", "_");
                    String defaultFileName = "Договір_" + lastName + "_" + bankName + ".txt";

                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Зберегти Депозитний Договір");
                    fileChooser.setInitialFileName(defaultFileName);
                    fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
                    fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстові файли (*.txt)", "*.txt"));

                    File file = fileChooser.showSaveDialog(stage);
                    if (file == null) {
                        return; // User cancelled
                    }

                    // Save file via ReportGenerator
                    generator.zberegtyDogovirUFail(file, selectedRow.getOriginal(), currentSuma, selectedRow.getRate(), selectedRow.getProfit(), pib);

                    view.showSuccessCard(file.getAbsolutePath(), () -> {
                        if (java.awt.Desktop.isDesktopSupported()) {
                            try {
                                java.awt.Desktop.getDesktop().open(file.getParentFile());
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        }
                    });

                } catch (Exception ex) {
                    view.showError("❌  Помилка збереження: " + ex.getMessage());
                }
            });
        }
    }
}
