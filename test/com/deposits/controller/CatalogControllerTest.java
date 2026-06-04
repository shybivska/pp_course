package com.deposits.controller;

import com.deposits.model.Vklad;
import com.deposits.service.DepositService;
import com.deposits.view.CatalogView;
import com.deposits.main.MainApp.VkladRow;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableView.TableViewSelectionModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogControllerTest {

    @Mock
    private CatalogView view;
    @Mock
    private MainController parent;
    @Mock
    private DepositService service;

    // JavaFX Mocks
    @Mock
    private Label countLabel;
    @Mock
    private TableView<VkladRow> catalogTable;
    @Mock
    private TableViewSelectionModel<VkladRow> selectionModel;
    @Mock
    private ReadOnlyObjectProperty<VkladRow> selectedItemProperty;
    @Mock
    private Button btnAdd;
    @Mock
    private Button btnEdit;
    @Mock
    private Button btnDelete;

    // Дані
    private ObservableList<VkladRow> catalogItems;
    private ObservableList<VkladRow> parentAllDeposits;
    private Vklad realVklad;
    @Mock
    private VkladRow mockVkladRow;

    // Перехоплювачі подій (Captors) для тестування лямбда-виразів
    @Captor
    private ArgumentCaptor<ChangeListener<VkladRow>> selectionListenerCaptor;
    @Captor
    private ArgumentCaptor<EventHandler<ActionEvent>> actionEventCaptor;

    @BeforeEach
    void setUp() {
        catalogItems = FXCollections.observableArrayList();
        parentAllDeposits = FXCollections.observableArrayList();

        // Створюємо реальний об'єкт Vklad (через конкретний StrokovyVklad)
        com.deposits.model.StrokovyVklad vklad = new com.deposits.model.StrokovyVklad();
        vklad.setNazvaBanku("ПриватБанк");
        vklad.setNazvaVkladu("Стандарт");
        vklad.setValyuta(com.deposits.model.Valyuta.UAH);
        vklad.setRivniStavok(
                java.util.Collections.singletonList(new com.deposits.model.RivenStavky(0, 999999999, 15.0)));
        realVklad = vklad;
    }

    /**
     * Допоміжний метод для створення контролера.
     * Імітує налаштування View перед викликом конструктора.
     */
    private CatalogController createController(boolean isAdmin) {
        when(parent.isAdmin()).thenReturn(isAdmin);

        // Налаштування базових залежностей для loadCatalogData()
        when(view.getCatalogItems()).thenReturn(catalogItems);
        when(parent.getAllDeposits()).thenReturn(parentAllDeposits);
        when(view.getCountLabel()).thenReturn(countLabel);

        when(service.otrymatyVsi()).thenReturn(List.of(realVklad));

        // Налаштування для initHandlers()
        when(view.getCatalogTable()).thenReturn(catalogTable);
        when(catalogTable.getSelectionModel()).thenReturn(selectionModel);
        when(selectionModel.selectedItemProperty()).thenReturn(selectedItemProperty);

        if (isAdmin) {
            when(view.getBtnAdd()).thenReturn(btnAdd);
            when(view.getBtnEdit()).thenReturn(btnEdit);
            when(view.getBtnDelete()).thenReturn(btnDelete);
        }

        return new CatalogController(view, parent, service);
    }

    @Test
    void testConstructorAndLoadData_NotAdmin() {
        // Act
        CatalogController controller = createController(false);

        // Assert
        verify(service).otrymatyVsi();
        verify(view.getCountLabel()).setText("Показано: 1 вкладів");
        assertEquals(1, catalogItems.size(), "Елемент повинен бути доданий до таблиці");
        assertEquals(1, parentAllDeposits.size(), "Елемент повинен бути синхронізований з Parent");

        // Перевіряємо, що кнопки не були запитані, бо юзер не адмін
        verify(view, never()).getBtnAdd();
    }

    @Test
    void testSelectionListener_Admin() {
        // Arrange
        createController(true);

        // Перехоплюємо лямбду, передану в selectedItemProperty().addListener(...)
        verify(selectedItemProperty).addListener(selectionListenerCaptor.capture());
        ChangeListener<VkladRow> listener = selectionListenerCaptor.getValue();

        // Act & Assert 1: Нічого не вибрано (nv == null)
        listener.changed(selectedItemProperty, null, null);
        verify(btnEdit).setDisable(true);
        verify(btnDelete).setDisable(true);

        // Act & Assert 2: Вибрано елемент (nv != null)
        listener.changed(selectedItemProperty, null, mockVkladRow);
        verify(btnEdit).setDisable(false);
        verify(btnDelete).setDisable(false);
    }

    @Test
    void testBtnAddAction_Success() {
        // Arrange
        createController(true);
        verify(view.getBtnAdd()).setOnAction(actionEventCaptor.capture());
        EventHandler<ActionEvent> addHandler = actionEventCaptor.getValue();

        Vklad newVklad = mock(Vklad.class);
        when(view.showAddDialog()).thenReturn(newVklad);

        // Act
        addHandler.handle(new ActionEvent());

        // Assert
        verify(service).dodatyNovyjVklad(newVklad);
        // loadCatalogData() викликається знову, тому otrymatyVsi() викликано 2 рази (1
        // раз в конструкторі, 1 раз тут)
        verify(service, times(2)).otrymatyVsi();
    }

    @Test
    void testBtnAddAction_Cancelled() {
        // Arrange
        createController(true);
        verify(view.getBtnAdd()).setOnAction(actionEventCaptor.capture());
        EventHandler<ActionEvent> addHandler = actionEventCaptor.getValue();

        when(view.showAddDialog()).thenReturn(null); // Користувач скасував

        // Act
        addHandler.handle(new ActionEvent());

        // Assert
        verify(service, never()).dodatyNovyjVklad(any());
        verify(service, times(1)).otrymatyVsi(); // Тільки конструктор
    }

    @Test
    void testBtnEditAction_Success() {
        // Arrange
        createController(true);
        verify(view.getBtnEdit()).setOnAction(actionEventCaptor.capture());
        EventHandler<ActionEvent> editHandler = actionEventCaptor.getValue();

        when(selectionModel.getSelectedItem()).thenReturn(mockVkladRow);
        when(mockVkladRow.getOriginal()).thenReturn(realVklad);

        Vklad editedVklad = mock(Vklad.class);
        when(view.showEditDialog(mockVkladRow)).thenReturn(editedVklad);

        // Act
        editHandler.handle(new ActionEvent());

        // Assert
        verify(service).onovytyVklad(realVklad, editedVklad);
        verify(service, times(2)).otrymatyVsi(); // Перезавантаження даних відбулося
    }

    @Test
    void testBtnEditAction_NoSelectionOrCancelled() {
        // Arrange
        createController(true);
        verify(view.getBtnEdit()).setOnAction(actionEventCaptor.capture());
        EventHandler<ActionEvent> editHandler = actionEventCaptor.getValue();

        // Сценарій 1: Нічого не вибрано в таблиці
        when(selectionModel.getSelectedItem()).thenReturn(null);
        editHandler.handle(new ActionEvent());
        verify(view, never()).showEditDialog(any());

        // Сценарій 2: Вибрано, але діалог скасовано (повернув null)
        when(selectionModel.getSelectedItem()).thenReturn(mockVkladRow);
        when(view.showEditDialog(mockVkladRow)).thenReturn(null);
        editHandler.handle(new ActionEvent());
        verify(service, never()).onovytyVklad(any(), any());
    }

    @Test
    void testBtnDeleteAction_Success() {
        // Arrange
        createController(true);
        verify(view.getBtnDelete()).setOnAction(actionEventCaptor.capture());
        EventHandler<ActionEvent> deleteHandler = actionEventCaptor.getValue();

        when(selectionModel.getSelectedItem()).thenReturn(mockVkladRow);
        when(mockVkladRow.getOriginal()).thenReturn(realVklad);

        // Act
        deleteHandler.handle(new ActionEvent());

        // Assert
        verify(service).vydalytyVklad(realVklad);
        verify(service, times(2)).otrymatyVsi(); // Перезавантаження даних відбулося
    }

    @Test
    void testBtnDeleteAction_NoSelection() {
        // Arrange
        createController(true);
        verify(view.getBtnDelete()).setOnAction(actionEventCaptor.capture());
        EventHandler<ActionEvent> deleteHandler = actionEventCaptor.getValue();

        when(selectionModel.getSelectedItem()).thenReturn(null);

        // Act
        deleteHandler.handle(new ActionEvent());

        // Assert
        verify(service, never()).vydalytyVklad(any());
        verify(service, times(1)).otrymatyVsi(); // Перезавантаження даних НЕ відбулося
    }

    @Test
    void testSelectionListener_NotAdmin() {
        // Arrange
        // Створюємо контролер під виглядом звичайного користувача
        createController(false);

        // Перехоплюємо лямбду
        verify(selectedItemProperty).addListener(selectionListenerCaptor.capture());
        ChangeListener<VkladRow> listener = selectionListenerCaptor.getValue();

        // Act
        // Імітуємо вибір рядка в таблиці
        listener.changed(selectedItemProperty, null, mockVkladRow);

        // Assert
        // Оскільки користувач не адмін (parent.isAdmin() == false),
        // програма не повинна навіть намагатися звертатися до кнопок Edit/Delete
        verify(view, never()).getBtnEdit();
        verify(view, never()).getBtnDelete();
    }

    @Test
    void testLoadData_EmptyList() {
        // Arrange
        // Імітуємо порожній список з БД для покриття гілки порожнього циклу for
        when(service.otrymatyVsi()).thenReturn(List.of());

        // Act
        when(parent.isAdmin()).thenReturn(false);
        when(view.getCatalogItems()).thenReturn(catalogItems);
        when(parent.getAllDeposits()).thenReturn(parentAllDeposits);
        when(view.getCountLabel()).thenReturn(countLabel);
        
        when(view.getCatalogTable()).thenReturn(catalogTable);
        when(catalogTable.getSelectionModel()).thenReturn(selectionModel);
        when(selectionModel.selectedItemProperty()).thenReturn(selectedItemProperty);
        
        new CatalogController(view, parent, service);

        // Assert
        verify(view.getCountLabel()).setText("Показано: 0 вкладів");
        assertTrue(catalogItems.isEmpty(), "Список у View має бути порожнім");
        assertTrue(parentAllDeposits.isEmpty(), "Список у Parent має бути порожнім");
    }
}