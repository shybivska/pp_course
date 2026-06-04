package com.deposits.main;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;
import static org.junit.platform.engine.discovery.ClassNameFilter.excludeClassNamePatterns;

public class TestRunner {
    public static void main(String[] args) {
        boolean hasGraphics = true;
        try {
            // Test if JavaFX toolkit can be successfully initialized
            javafx.application.Platform.startup(() -> {});
        } catch (Throwable t) {
            hasGraphics = false;
            System.out.println("[ПОПЕРЕДЖЕННЯ] Графічне оточення JavaFX не знайдено (No toolkit found).");
            System.out.println("[ПОПЕРЕДЖЕННЯ] Тести інтерфейсу TestFX (MainViewTest) будуть автоматично пропущені.");
        }

        LauncherDiscoveryRequestBuilder builder = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("com.deposits"));

        if (!hasGraphics) {
            // Exclude the View GUI tests from scanning when in a headless non-GUI environment
            builder.filters(
                excludeClassNamePatterns(".*ViewTest.*"),
                excludeClassNamePatterns(".*UITest.*")
            );
        }

        LauncherDiscoveryRequest request = builder.build();

        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        TestExecutionSummary summary = listener.getSummary();
        System.out.println("\n=== РЕЗУЛЬТАТИ ТЕСТУВАННЯ ===");
        System.out.println("Всього тестів запущено: " + summary.getTestsStartedCount());
        System.out.println("Успішних тестів:      " + summary.getTestsSucceededCount());
        System.out.println("Тестів із помилками:  " + summary.getTestsFailedCount());

        if (summary.getTestsFailedCount() > 0) {
            System.out.println("\n--- Деталі помилок: ---");
            summary.getFailures().forEach(failure -> {
                System.out.println("Тест: " + failure.getTestIdentifier().getDisplayName());
                System.out.println("Помилка: " + failure.getException().getMessage());
                failure.getException().printStackTrace(System.out);
                System.out.println();
            });
            System.exit(1);
        } else {
            System.out.println("\nВітаємо! Усі запущені тести пройшли успішно!");
            System.exit(0);
        }
    }
}
