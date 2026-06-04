package com.deposits.controller;

import com.deposits.service.DepositService;
import com.deposits.service.ReportGenerator;
import com.deposits.view.LoginView;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Вичерпні модульні тести для LoginController (100% покриття)")
public class LoginControllerTest extends ApplicationTest {

    private Stage stage;

    @Mock private LoginView mockView;
    @Mock private DepositService mockService;
    @Mock private ReportGenerator mockGenerator;

    @Mock private Button mockBtnClient;
    @Mock private Button mockBtnAdmin;
    @Mock private PasswordField mockPfAdmin;
    @Mock private Label mockLblError;
    @Mock private Scene mockScene;

    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> clientBtnCaptor;
    @Captor private ArgumentCaptor<EventHandler<ActionEvent>> adminBtnCaptor;
    @Captor private ArgumentCaptor<Scene> sceneCaptor;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
    }

    @BeforeEach
    void setUp() {
        // Stub standard UI gets to prevent NullPointerExceptions during handler registration
        lenient().when(mockView.getBtnClient()).thenReturn(mockBtnClient);
        lenient().when(mockView.getBtnAdmin()).thenReturn(mockBtnAdmin);
        lenient().when(mockView.getPfAdmin()).thenReturn(mockPfAdmin);
        lenient().when(mockView.getLblError()).thenReturn(mockLblError);

        // Stub the core service method needed when MainController is initialized internally on successful login
        lenient().when(mockService.otrymatyVsi()).thenReturn(Collections.emptyList());
    }

    @Test
    @DisplayName("Вхід клієнта: Існуюча сцена (scene != null)")
    void testClientLogin_SceneNotNull() {
        // Mock stage to return an active mock scene
        Stage spyStage = spy(stage);
        doReturn(mockScene).when(spyStage).getScene();

        new LoginController(spyStage, mockView, mockService, mockGenerator);

        verify(mockBtnClient).setOnAction(clientBtnCaptor.capture());
        EventHandler<ActionEvent> handler = clientBtnCaptor.getValue();
        assertNotNull(handler);

        // Act
        interact(() -> handler.handle(new ActionEvent()));

        // Assert: It should swap root on the existing scene rather than set a new scene
        verify(mockScene).setRoot(any());
        verify(spyStage, never()).setScene(any());
    }

    @Test
    @DisplayName("Вхід клієнта: Відсутня сцена (scene == null)")
    void testClientLogin_SceneNull() {
        // Mock stage to return null for getScene
        Stage spyStage = spy(stage);
        doReturn(null).when(spyStage).getScene();

        new LoginController(spyStage, mockView, mockService, mockGenerator);

        verify(mockBtnClient).setOnAction(clientBtnCaptor.capture());
        EventHandler<ActionEvent> handler = clientBtnCaptor.getValue();

        // Act
        interact(() -> handler.handle(new ActionEvent()));

        // Assert: It should set a brand new scene on the stage with exact width 1360 and height 820
        verify(spyStage).setScene(sceneCaptor.capture());
        Scene createdScene = sceneCaptor.getValue();
        assertNotNull(createdScene);
        assertEquals(1360.0, createdScene.getWidth());
        assertEquals(820.0, createdScene.getHeight());
    }

    @Test
    @DisplayName("Вхід адміністратора: Успішна аутентифікація")
    void testAdminLogin_Success() {
        Stage spyStage = spy(stage);
        doReturn(mockScene).when(spyStage).getScene();

        new LoginController(spyStage, mockView, mockService, mockGenerator);

        verify(mockBtnAdmin).setOnAction(adminBtnCaptor.capture());
        EventHandler<ActionEvent> handler = adminBtnCaptor.getValue();

        // Stub valid admin credentials
        when(mockPfAdmin.getText()).thenReturn("admin123");

        // Act
        interact(() -> handler.handle(new ActionEvent()));

        // Assert: Hide error, run login
        verify(mockLblError).setVisible(false);
        verify(mockScene).setRoot(any());
    }

    @Test
    @DisplayName("Вхід адміністратора: Неправильний пароль")
    void testAdminLogin_WrongPassword() {
        Stage spyStage = spy(stage);

        new LoginController(spyStage, mockView, mockService, mockGenerator);

        verify(mockBtnAdmin).setOnAction(adminBtnCaptor.capture());
        EventHandler<ActionEvent> handler = adminBtnCaptor.getValue();

        // Stub wrong credential
        when(mockPfAdmin.getText()).thenReturn("wrong_pass_here");

        // Act
        interact(() -> handler.handle(new ActionEvent()));

        // Assert: Show error, do not change scene roots or swap layout
        verify(mockLblError).setVisible(true);
        verify(mockLblError, never()).setVisible(false);
        verifyNoInteractions(mockScene);
    }
}
