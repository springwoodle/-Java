package com.creditapp.ui;

import com.creditapp.model.BankOffer;
import com.creditapp.util.CreditCalculator;
import javax.swing.*;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Диалоговое окно для добавления или редактирования кредитного предложения.
 */
public class OfferDialog extends JDialog {
    
    private static final Logger logger = Logger.getLogger(OfferDialog.class.getName());
    
    private final JTextField bankField = new JTextField(20);
    private final JTextField amountField = new JTextField(15);
    private final JTextField rateField = new JTextField(10);
    private final JTextField monthsField = new JTextField(5);

    private BankOffer result = null;

    /**
     * Конструктор диалога.
     * @param owner родительское окно
     */
    public OfferDialog(Frame owner) {
        super(owner, "Добавить/Редактировать предложение", true);
        init();
    }

    private void init() {
        setLayout(new BorderLayout(10,10));
        JPanel center = new JPanel(new GridLayout(4,2,5,5));

        center.add(new JLabel("Название банка:"));
        center.add(bankField);

        center.add(new JLabel("Сумма кредита:"));
        center.add(amountField);

        center.add(new JLabel("Годовая ставка (%):"));
        center.add(rateField);

        center.add(new JLabel("Срок (месяцев):"));
        center.add(monthsField);

        add(center, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("ОК");
        JButton cancel = new JButton("Отмена");
        btns.add(ok);
        btns.add(cancel);
        add(btns, BorderLayout.SOUTH);

        ok.addActionListener(e -> {
            try {
                // Валидация ввода
                String bank = bankField.getText().trim();
                if (bank.isEmpty()) throw new IllegalArgumentException("Введите название банка");
                
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть положительной");
                
                double rate = Double.parseDouble(rateField.getText().trim());
                if (rate < 0) throw new IllegalArgumentException("Ставка не может быть отрицательной");
                
                int months = Integer.parseInt(monthsField.getText().trim());
                if (months <= 0) throw new IllegalArgumentException("Срок должен быть положительным");
                
                double payment = CreditCalculator.calculateMonthlyPayment(amount, rate, months);
                
                result = new BankOffer(bank, amount, rate, months, payment);
                logger.info("Создан новый объект предложения: " + bank);
                setVisible(false);
                
            } catch (NumberFormatException ex) {
                logger.log(Level.WARNING, "Ошибка формата числа при вводе", ex);
                JOptionPane.showMessageDialog(this, "Ошибка: Сумма, ставка и срок должны быть числами.", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                logger.log(Level.WARNING, "Ошибка валидации данных: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                logger.log(Level.SEVERE, "Неизвестная ошибка в диалоге", ex);
                JOptionPane.showMessageDialog(this, "Неизвестная ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancel.addActionListener(e -> {
            result = null;
            setVisible(false);
        });

        pack();
        setLocationRelativeTo(getOwner());
    }

    /**
     * Заполнить поля диалога данными существующего предложения.
     * @param o объект BankOffer
     */
    public void setOffer(BankOffer o) {
        bankField.setText(o.getBankName());
        amountField.setText(String.valueOf(o.getAmount()));
        rateField.setText(String.valueOf(o.getAnnualRate()));
        monthsField.setText(String.valueOf(o.getMonths()));
    }

    /**
     * Получить результат работы диалога.
     * @return объект BankOffer или null, если отмена
     */
    public BankOffer getResult() {
        return result;
    }
}