package com.deposits.repository;

import com.deposits.model.KatalogVkladiv;
import com.deposits.model.Vklad;

public interface DepositRepository {
    KatalogVkladiv zavantazhyty(String dbPath);
    void zberehtyNovyj(Vklad vklad, String dbPath);
    void vydalytyZBd(Vklad vklad, String dbPath);
    void onovytyVklad(Vklad staryj, Vklad novyj, String dbPath);
}
