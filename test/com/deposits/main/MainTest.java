package com.deposits.main;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Вичерпні модульні тести для Main (100% покриття)")
class MainTest {

    @Test
    @DisplayName("Перевірка ініціалізації об'єкта Main")
    void testMainInstantiation() {
        Main main = new Main();
        assertNotNull(main);
    }

    @Test
    @DisplayName("Перевірка виклику методу main з аргументами")
    void testMainStaticCall() {
        try (MockedStatic<MainApp> mockMainApp = mockStatic(MainApp.class)) {
            String[] args = new String[]{"arg1"};

            // Act
            Main.main(args);

            // Assert
            mockMainApp.verify(() -> MainApp.main(args), times(1));
        }
    }
}