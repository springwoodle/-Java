package com.creditapp.util;

import com.creditapp.model.BankOffer;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Утилиты для сохранения и загрузки данных (CSV).
 * Содержит методы импорта и экспорта.
 */
public class PersistenceUtils {

    private static final Logger logger = Logger.getLogger(PersistenceUtils.class.getName());

    /**
     * Сохранить список предложений в CSV файл.
     * @param file целевой файл
     * @param offers список предложений
     * @throws IOException если произошла ошибка записи
     */
    public static void saveToCsv(File file, List<BankOffer> offers) throws IOException {
        logger.info("Начало экспорта в файл: " + file.getName());
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            pw.println("bankName,amount,annualRate,months");
            for (BankOffer o : offers) {
                pw.printf("\"%s\",%f,%f,%d%n",
                        o.getBankName().replace("\"","'"),
                        o.getAmount(),
                        o.getAnnualRate(),
                        o.getMonths());
            }
            logger.info("Экспорт успешно завершен. Записей: " + offers.size());
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Ошибка при записи файла CSV", e);
            throw e; // Пробрасываем дальше для UI
        }
    }

    /**
     * Загрузить список предложений из CSV файла.
     * @param file исходный файл
     * @return список загруженных объектов BankOffer
     * @throws IOException если произошла ошибка чтения
     */
    public static List<BankOffer> loadFromCsv(File file) throws IOException {
        logger.info("Начало импорта из файла: " + file.getName());
        List<BankOffer> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line = br.readLine(); // пропускаем заголовок
            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = splitCsvLine(line);
                    if (parts.length >= 4) {
                        String bank = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        double rate = Double.parseDouble(parts[2]);
                        int months = Integer.parseInt(parts[3]);
                        double payment = CreditCalculator.calculateMonthlyPayment(amount, rate, months);
                        list.add(new BankOffer(bank, amount, rate, months, payment));
                    }
                } catch (NumberFormatException nfe) {
                    logger.log(Level.WARNING, "Ошибка парсинга строки CSV: " + line, nfe);
                }
            }
            logger.info("Импорт завершен. Загружено записей: " + list.size());
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Ошибка при чтении файла CSV", e);
            throw e;
        }
        return list;
    }

    /**
     * Вспомогательный метод для разбора строки CSV.
     * @param line строка
     * @return массив значений
     */
    private static String[] splitCsvLine(String line) {
        List<String> res = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"' ) {
                inQuotes = !inQuotes;
                continue;
            }
            if (c == ',' && !inQuotes) {
                res.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        res.add(cur.toString().trim());
        return res.toArray(new String[0]);
    }
}