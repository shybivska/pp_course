package com.deposits.controller;

import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.StrokovyVklad;
import com.deposits.model.Valyuta;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.MainLayout;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Вичерпні модульні тести для MainController (100% покриття)")
public class MainControllerTest extends ApplicationTest {

    private Stage stage;

    @Mock private MainLayout mockLayout;
    @Mock private DepositService mockService;
    @Mock private ReportGenerator mockGenerator;

    @Mock private Button mockSearchBtn;
    @Mock private Button mockCatalogBtn;
    @Mock private Button mockAgreementBtn;
    @Mock private Button mockLogoutBtn;
    @Mock private Scene mockScene;

    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> searchBtnCaptor;
    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> catalogBtnCaptor;
    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> agreementBtnCaptor;
    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> logoutBtnCaptor;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
    }

    @BeforeEach
    void setUp() {
        // Stub layout navigation buttons to avoid NullPointerExceptions
        lenient().when(mockLayout.getBtnNavSearch()).thenReturn(mockSearchBtn);
        lenient().when(mockLayout.getBtnNavCatalog()).thenReturn(mockCatalogBtn);
        lenient().when(mockLayout.getBtnNavAgreement()).thenReturn(mockAgreementBtn);
        lenient().when(mockLayout.getBtnLogout()).thenReturn(mockLogoutBtn);
    }

    @Test
    @DisplayName("Конструктор: Завантаження дефолтних вкладів (список не порожній)")
    void testConstructor_LoadDefaultDeposits_NotEmpty() {
        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("MegaBank");
        vklad.setNazvaVkladu("SuperDeposit");
        vklad.setValyuta(Valyuta.USD);
        vklad.setRivniStavok(java.util.Collections.singletonList(new com.deposits.model.RivenStavky(0, 999999999, 10.0)));

        when(mockService.otrymatyVsi()).thenReturn(List.of(vklad));

        // Act
        MainController controller = new MainController(stage, mockLayout, mockService, mockGenerator, true);

        // Assert: default deposits loaded correctly
        ObservableList<VkladRow> list = controller.getAllDeposits();
        assertEquals(1, list.size());
        VkladRow row = list.get(0);
        assertEquals("MegaBank", row.getBankName());
        assertEquals("SuperDeposit", row.getDepositName());
        assertEquals("USD", row.getCurrency());
        assertEquals(10.0, row.getRate());
    }

    @Test
    @DisplayName("Конструктор: Завантаження дефолтних вкладів (порожній список)")
    void testConstructor_LoadDefaultDeposits_Empty() {
        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        // Act
        MainController controller = new MainController(stage, mockLayout, mockService, mockGenerator, false);

        // Assert: default deposits empty
        ObservableList<VkladRow> list = controller.getAllDeposits();
        assertTrue(list.isEmpty());
    }

    @Test
    @DisplayName("Обробники подій: Клік по кнопці пошуку")
    void testHandlers_SearchBtnClicked() {
        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        // Act
        new MainController(stage, mockLayout, mockService, mockGenerator, true);

        // Assert: Verify setOnAction called & capture handler
        verify(mockSearchBtn).setOnAction(searchBtnCaptor.capture());
        EventHandler<ActionEvent> handler = searchBtnCaptor.getValue();
        assertNotNull(handler);

        // Act: Invoke handler
        handler.handle(new ActionEvent());

        // Assert: should navigate to search and swap layout node
        verify(mockLayout, times(2)).swapCenterNode(any(), eq(mockSearchBtn)); // 1 from init, 1 from click
    }

    @Test
    @DisplayName("Обробники подій: Клік по кнопці каталогу")
    void testHandlers_CatalogBtnClicked() {
        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        new MainController(stage, mockLayout, mockService, mockGenerator, true);

        verify(mockCatalogBtn).setOnAction(catalogBtnCaptor.capture());
        EventHandler<ActionEvent> handler = catalogBtnCaptor.getValue();
        assertNotNull(handler);

        // Act
        handler.handle(new ActionEvent());

        // Assert: swap layout node for catalog view
        verify(mockLayout).swapCenterNode(any(), eq(mockCatalogBtn));
    }

    @Test
    @DisplayName("Обробники подій: Клік по кнопці оформлення договору")
    void testHandlers_AgreementBtnClicked() {
        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        new MainController(stage, mockLayout, mockService, mockGenerator, true);

        verify(mockAgreementBtn).setOnAction(agreementBtnCaptor.capture());
        EventHandler<ActionEvent> handler = agreementBtnCaptor.getValue();
        assertNotNull(handler);

        // Act
        handler.handle(new ActionEvent());

        // Assert: swap layout node for agreement view
        verify(mockLayout).swapCenterNode(any(), eq(mockAgreementBtn));
    }

    @Test
    @DisplayName("Обробники подій: Вихід з системи (Logout)")
    void testHandlers_LogoutBtnClicked() {
        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        Stage spyStage = spy(stage);
        doReturn(mockScene).when(spyStage).getScene();

        new MainController(spyStage, mockLayout, mockService, mockGenerator, true);

        verify(mockLogoutBtn).setOnAction(logoutBtnCaptor.capture());
        EventHandler<ActionEvent> handler = logoutBtnCaptor.getValue();
        assertNotNull(handler);

        // Act
        handler.handle(new ActionEvent());

        // Assert: verify stage swaps root to LoginView
        verify(mockScene).setRoot(any());
    }

    @Test
    @DisplayName("Навігація: Перехід до каталогу (звичайний користувач)")
    void testNavigation_ToCatalog_NotAdmin() {
        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        MainController controller = new MainController(stage, mockLayout, mockService, mockGenerator, false);

        // Act
        controller.navigateToCatalog();

        // Assert
        verify(mockLayout).swapCenterNode(any(), eq(mockCatalogBtn));
    }

    @Test
    @DisplayName("Перевірка геттерів / сеттерів та стану")
    void testGettersAndSetters() {
        when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());

        MainController controller = new MainController(stage, mockLayout, mockService, mockGenerator, true);

        // Default states
        assertNull(controller.getSelectedVkladRow());
        assertEquals(0.0, controller.getCurrentSuma());
        assertEquals("", controller.getCurrentTerm());
        assertTrue(controller.isAdmin());

        // Updates
        VkladRow row = mock(VkladRow.class);
        controller.setSelectedVkladRow(row);
        controller.setCurrentSuma(5555.5);
        controller.setCurrentTerm("24");

        // Asserts
        assertEquals(row, controller.getSelectedVkladRow());
        assertEquals(5555.5, controller.getCurrentSuma());
        assertEquals("24", controller.getCurrentTerm());
    }
}
