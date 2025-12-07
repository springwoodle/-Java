package com.creditapp;

import com.creditapp.ui.MainFrame;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.util.logging.*;

/**
 * Главный класс приложения.
 * Инициализирует систему логирования и запускает графический интерфейс.
 */
public class AppMain {
    
    // Логгер для этого класса
    private static final Logger logger = Logger.getLogger(AppMain.class.getName());

    /**
     * Точка входа в программу.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        setupLogging(); // Настройка логирования в файл
        
        SwingUtilities.invokeLater(() -> {
            try {
                // Установка современного вида (Nimbus)
                for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        javax.swing.UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
                logger.info("Интерфейс Nimbus установлен.");
            } catch (Exception e) {
                logger.log(Level.WARNING, "Не удалось установить Nimbus LookAndFeel", e);
            }
            
            new MainFrame().setVisible(true);
            logger.info("Приложение запущено.");
        });
    }

    /**
     * Настройка системы логирования.
     * Логи будут записываться в файл app.log в корне проекта.
     */
    private static void setupLogging() {
        try {
            // Создаем файловый хендлер (app.log, макс 5МБ, 1 файл, append=true)
            FileHandler fh = new FileHandler("app.log", 5242880, 1, true);
            fh.setFormatter(new SimpleFormatter());
            
            // Получаем корневой логгер и добавляем хендлер
            Logger rootLogger = Logger.getLogger("");
            rootLogger.addHandler(fh);
            rootLogger.setLevel(Level.INFO);
            
        } catch (IOException e) {
            System.err.println("ОШИБКА: Не удалось настроить логирование в файл: " + e.getMessage());
        }
    }
}