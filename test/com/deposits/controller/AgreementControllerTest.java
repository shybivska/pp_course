package com.deposits.controller;

import com.deposits.main.MainApp.VkladRow;
import com.deposits.model.StrokovyVklad;
import com.deposits.model.Valyuta;
import com.deposits.model.Vklad;
import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.AgreementView;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationTest;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Вичерпні модульні тести для AgreementController (100% покриття)")
public class AgreementControllerTest extends ApplicationTest {

    private Stage stage;

    @Mock private AgreementView mockView;
    @Mock private MainController mockParent;
    @Mock private DepositService mockService;
    @Mock private ReportGenerator mockGenerator;

    @Mock private Button mockGoBtn;
    @Mock private Button mockBtnGen;
    @Mock private TextField mockTfPib;
    @Mock private CheckBox mockChkConsent;

    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> goBtnHandlerCaptor;
    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> btnGenHandlerCaptor;
    @Captor private ArgumentCaptor<Runnable> successCallbackCaptor;

    private VkladRow validRow;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
    }

    @BeforeEach
    void setUp() {
        StrokovyVklad vklad = new StrokovyVklad();
        vklad.setNazvaBanku("MegaBank");
        vklad.setNazvaVkladu("SuperDeposit");
        vklad.setValyuta(Valyuta.USD);

        validRow = new VkladRow("MegaBank", "SuperDeposit", "USD", 6.0, 300.0, vklad);

        // Stub standard UI component gets to avoid NullPointerException
        lenient().when(mockView.getGoBtn()).thenReturn(mockGoBtn);
        lenient().when(mockView.getBtnGen()).thenReturn(mockBtnGen);
        lenient().when(mockView.getTfPib()).thenReturn(mockTfPib);
        lenient().when(mockView.getChkConsent()).thenReturn(mockChkConsent);
    }

    @Test
    @DisplayName("Ініціалізація: Обраний вклад null, goBtn присутня")
    void testInit_NullSelectedRow_GoBtnNotNull() {
        when(mockParent.getSelectedVkladRow()).thenReturn(null);
        when(mockParent.getCurrentSuma()).thenReturn(0.0);

        // Act
        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        // Assert
        verify(mockView).setup(null, 0.0);
        verify(mockGoBtn).setOnAction(goBtnHandlerCaptor.capture());

        // Trigger action
        EventHandler<ActionEvent> handler = goBtnHandlerCaptor.getValue();
        assertNotNull(handler);
        handler.handle(new ActionEvent());
        verify(mockParent).navigateToSearch();
    }

    @Test
    @DisplayName("Ініціалізація: Обраний вклад null, goBtn відсутня (null)")
    void testInit_NullSelectedRow_GoBtnNull() {
        when(mockParent.getSelectedVkladRow()).thenReturn(null);
        when(mockParent.getCurrentSuma()).thenReturn(0.0);
        when(mockView.getGoBtn()).thenReturn(null);

        // Act & Assert (Should not throw any exceptions)
        assertDoesNotThrow(() -> {
            new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);
        });

        verify(mockView).setup(null, 0.0);
    }

    @Test
    @DisplayName("Валідація ПІБ: Порожній ввід")
    void testValidation_PibEmpty() {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        // Stub empty input
        when(mockTfPib.getText()).thenReturn("");

        // Act
        handler.handle(new ActionEvent());

        // Assert
        verify(mockView).triggerPibError("Введіть повне ПІБ (мінімум прізвище та ім'я)");
        verify(mockView, never()).clearPibError();
    }

    @Test
    @DisplayName("Валідація ПІБ: Менше 2-х слів")
    void testValidation_PibTooShort() {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        // Stub single word input
        when(mockTfPib.getText()).thenReturn("  Шибівська  ");

        // Act
        handler.handle(new ActionEvent());

        // Assert
        verify(mockView).triggerPibError("Введіть повне ПІБ (мінімум прізвище та ім'я)");
        verify(mockView, never()).clearPibError();
    }

    @Test
    @DisplayName("Валідація: Відсутня згода з умовами договору")
    void testValidation_ConsentMissing() {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        when(mockTfPib.getText()).thenReturn("Шибівська Ангеліна");
        when(mockChkConsent.isSelected()).thenReturn(false);

        // Act
        handler.handle(new ActionEvent());

        // Assert
        verify(mockView).showWarning("⚠  Підтвердіть згоду з умовами договору");
        verify(mockView, never()).clearPibError();
    }

    @Test
    @DisplayName("Діалог збереження файлу скасовано (file == null)")
    void testSave_FileSelectionCancelled() {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        when(mockTfPib.getText()).thenReturn("Шибівська Ангеліна Юріївна");
        when(mockChkConsent.isSelected()).thenReturn(true);

        // Mock FileChooser construction to simulate user clicking "Cancel" (returning null)
        try (MockedConstruction<FileChooser> mockChooserConstruction = mockConstruction(FileChooser.class, (mock, context) -> {
            when(mock.showSaveDialog(any())).thenReturn(null);
            when(mock.getExtensionFilters()).thenReturn(javafx.collections.FXCollections.observableArrayList());
        })) {
            // Act
            handler.handle(new ActionEvent());

            // Assert
            verify(mockView).clearPibError();
            verifyNoInteractions(mockGenerator);
            verify(mockView, never()).showSuccessCard(anyString(), any());
        }
    }

    @Test
    @DisplayName("Успішне збереження договору та виконання callback")
    void testSave_SuccessFlow() throws Exception {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        when(mockTfPib.getText()).thenReturn("Шибівська Ангеліна Юріївна");
        when(mockChkConsent.isSelected()).thenReturn(true);

        File dummyFile = mock(File.class);
        when(dummyFile.getAbsolutePath()).thenReturn("C:\\Users\\Ангеліна\\dogovir.txt");
        File parentDir = mock(File.class);
        when(dummyFile.getParentFile()).thenReturn(parentDir);

        try (MockedConstruction<FileChooser> mockChooserConstruction = mockConstruction(FileChooser.class, (mock, context) -> {
            when(mock.showSaveDialog(any())).thenReturn(dummyFile);
            when(mock.getExtensionFilters()).thenReturn(javafx.collections.FXCollections.observableArrayList());
        })) {
            // Act
            handler.handle(new ActionEvent());

            // Assert
            verify(mockView).clearPibError();
            verify(mockGenerator).zberegtyDogovirUFail(
                    eq(dummyFile),
                    eq(validRow.getOriginal()),
                    eq(10000.0),
                    eq(6.0),
                    eq(300.0),
                    eq("Шибівська Ангеліна Юріївна")
            );

            verify(mockView).showSuccessCard(eq("C:\\Users\\Ангеліна\\dogovir.txt"), successCallbackCaptor.capture());

            // Test Success Card Callback
            Runnable callback = successCallbackCaptor.getValue();
            assertNotNull(callback);

            // Mock Desktop to test the Desktop opening logic
            try (MockedStatic<Desktop> mockDesktop = mockStatic(Desktop.class)) {
                Desktop mockDesktopInstance = mock(Desktop.class);
                mockDesktop.when(Desktop::isDesktopSupported).thenReturn(true);
                mockDesktop.when(Desktop::getDesktop).thenReturn(mockDesktopInstance);

                // Act
                callback.run();

                // Assert
                verify(mockDesktopInstance).open(parentDir);
            }
        }
    }

    @Test
    @DisplayName("Успішне збереження договору, але Desktop не підтримується")
    void testSave_Success_DesktopNotSupported() throws Exception {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        when(mockTfPib.getText()).thenReturn("Шибівська Ангеліна Юріївна");
        when(mockChkConsent.isSelected()).thenReturn(true);

        File dummyFile = mock(File.class);
        when(dummyFile.getAbsolutePath()).thenReturn("C:\\Users\\Ангеліна\\dogovir.txt");

        try (MockedConstruction<FileChooser> mockChooserConstruction = mockConstruction(FileChooser.class, (mock, context) -> {
            when(mock.showSaveDialog(any())).thenReturn(dummyFile);
            when(mock.getExtensionFilters()).thenReturn(javafx.collections.FXCollections.observableArrayList());
        })) {
            handler.handle(new ActionEvent());

            verify(mockView).showSuccessCard(anyString(), successCallbackCaptor.capture());
            Runnable callback = successCallbackCaptor.getValue();

            // Mock Desktop to return false for isDesktopSupported
            try (MockedStatic<Desktop> mockDesktop = mockStatic(Desktop.class)) {
                mockDesktop.when(Desktop::isDesktopSupported).thenReturn(false);

                // Act & Assert (Should complete without exception or interactions)
                assertDoesNotThrow(callback::run);
            }
        }
    }

    @Test
    @DisplayName("Успішне збереження договору, але Desktop викидає IOException")
    void testSave_Success_DesktopException() throws Exception {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        when(mockTfPib.getText()).thenReturn("Шибівська Ангеліна Юріївна");
        when(mockChkConsent.isSelected()).thenReturn(true);

        File dummyFile = mock(File.class);
        when(dummyFile.getAbsolutePath()).thenReturn("C:\\Users\\Ангеліна\\dogovir.txt");
        File parentDir = mock(File.class);
        when(dummyFile.getParentFile()).thenReturn(parentDir);

        try (MockedConstruction<FileChooser> mockChooserConstruction = mockConstruction(FileChooser.class, (mock, context) -> {
            when(mock.showSaveDialog(any())).thenReturn(dummyFile);
            when(mock.getExtensionFilters()).thenReturn(javafx.collections.FXCollections.observableArrayList());
        })) {
            handler.handle(new ActionEvent());

            verify(mockView).showSuccessCard(anyString(), successCallbackCaptor.capture());
            Runnable callback = successCallbackCaptor.getValue();

            try (MockedStatic<Desktop> mockDesktop = mockStatic(Desktop.class)) {
                Desktop mockDesktopInstance = mock(Desktop.class);
                mockDesktop.when(Desktop::isDesktopSupported).thenReturn(true);
                mockDesktop.when(Desktop::getDesktop).thenReturn(mockDesktopInstance);
                
                // Simulate IOException when opening directory
                doThrow(new IOException("Simulated OS Open Error")).when(mockDesktopInstance).open(any());

                // Redirect System.err to intercept printStackTrace output
                java.io.ByteArrayOutputStream errContent = new java.io.ByteArrayOutputStream();
                java.io.PrintStream originalErr = System.err;
                System.setErr(new java.io.PrintStream(errContent));
                
                try {
                    callback.run();
                    assertTrue(errContent.toString().contains("Simulated OS Open Error"));
                } finally {
                    System.setErr(originalErr);
                }
            }
        }
    }

    @Test
    @DisplayName("Помилка при збереженні договору (викидання винятку)")
    void testSave_ExceptionOnWrite() throws Exception {
        when(mockParent.getSelectedVkladRow()).thenReturn(validRow);
        when(mockParent.getCurrentSuma()).thenReturn(10000.0);

        new AgreementController(stage, mockView, mockParent, mockService, mockGenerator);

        verify(mockBtnGen).setOnAction(btnGenHandlerCaptor.capture());
        EventHandler<ActionEvent> handler = btnGenHandlerCaptor.getValue();

        when(mockTfPib.getText()).thenReturn("Шибівська Ангеліна Юріївна");
        when(mockChkConsent.isSelected()).thenReturn(true);

        File dummyFile = mock(File.class);

        try (MockedConstruction<FileChooser> mockChooserConstruction = mockConstruction(FileChooser.class, (mock, context) -> {
            when(mock.showSaveDialog(any())).thenReturn(dummyFile);
            when(mock.getExtensionFilters()).thenReturn(javafx.collections.FXCollections.observableArrayList());
        })) {
            // Setup writer to throw write error
            doThrow(new RuntimeException("Simulated Write Error"))
                    .when(mockGenerator)
                    .zberegtyDogovirUFail(any(), any(), anyDouble(), anyDouble(), anyDouble(), anyString());

            // Act
            handler.handle(new ActionEvent());

            // Assert
            verify(mockView).showError("❌  Помилка збереження: Simulated Write Error");
        }
    }
}
