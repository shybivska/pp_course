package com.deposits.main;

import com.deposits.model.Vklad;
import com.deposits.repository.DepositRepository;
import com.deposits.repository.SqlDepositRepository;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.LoginView;
import com.deposits.controller.LoginController;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private final DepositRepository repository = new SqlDepositRepository();
    private final DepositService service = new DepositService(repository, "deposits.db");
    private final ReportGenerator generator = new ReportGenerator();

    @Override
    public void start(Stage stage) {
        stage.setTitle("SmartDeposit v2.0 — Сервіс підбору вкладів");
        stage.setMinWidth(1160);
        stage.setMinHeight(720);

        LoginView loginView = new LoginView();
        LoginController loginController = new LoginController(stage, loginView, service, generator);

        Scene scene = new Scene(loginView.getView(), 1360, 820);
        stage.setScene(scene);
        stage.show();
    }

    public static class VkladRow {
        private final SimpleStringProperty bankName    = new SimpleStringProperty();
        private final SimpleStringProperty depositName = new SimpleStringProperty();
        private final SimpleStringProperty currency    = new SimpleStringProperty();
        private final SimpleDoubleProperty rate        = new SimpleDoubleProperty();
        private final SimpleDoubleProperty profit      = new SimpleDoubleProperty();
        private Vklad original;

        public VkladRow(String bank, String name, String curr,
                        double rate, double profit, Vklad original) {
            this.bankName.set(bank);
            this.depositName.set(name);
            this.currency.set(curr);
            this.rate.set(rate);
            this.profit.set(profit);
            this.original = original;
        }

        public String getBankName()    { return bankName.get(); }
        public String getDepositName() { return depositName.get(); }
        public String getCurrency()    { return currency.get(); }
        public double getRate()        { return rate.get(); }
        public double getProfit()      { return profit.get(); }
        public Vklad getOriginal()    { return original; }

        public SimpleStringProperty bankNameProperty()    { return bankName; }
        public SimpleStringProperty depositNameProperty() { return depositName; }
        public SimpleStringProperty currencyProperty()    { return currency; }
        public SimpleDoubleProperty rateProperty()        { return rate; }
        public SimpleDoubleProperty profitProperty()      { return profit; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
