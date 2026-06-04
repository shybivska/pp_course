package com.deposits.main;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@DisplayName("Вичерпні модульні тести для Launcher (100% покриття)")
public class LauncherTest {

    @Test
    @DisplayName("Перевірка ініціалізації об'єкта Launcher")
    public void testLauncherConstructor() {
        Launcher launcher = new Launcher();
        assertNotNull(launcher);
    }

    @Test
    @DisplayName("Перевірка виклику методу main з аргументами")
    public void testLauncherMain() {
        try (MockedStatic<MainApp> mockMainApp = mockStatic(MainApp.class)) {
            String[] args = new String[]{"test_arg"};

            // Act
            Launcher.main(args);

            // Assert
            mockMainApp.verify(() -> MainApp.main(args), times(1));
        }
    }
}
