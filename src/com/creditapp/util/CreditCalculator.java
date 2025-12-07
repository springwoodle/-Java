package com.creditapp.util;

/**
 * Утилитный класс для финансовых расчетов.
 */
public class CreditCalculator {
    
    /**
     * Рассчитать ежемесячный платёж по формуле аннуитета.
     * * @param amount сумма кредита
     * @param annualRate годовая процентная ставка (в процентах, например 12.5)
     * @param months срок кредита в месяцах
     * @return размер ежемесячного платежа
     */
    public static double calculateMonthlyPayment(double amount, double annualRate, int months) {
        if (months <= 0) return 0;
        
        // Преобразуем годовую ставку в месячную долю
        double monthlyRate = annualRate / 12.0 / 100.0;
        
        if (monthlyRate == 0) {
            return amount / months;
        }
        
        // Формула аннуитета
        double payment = (amount * monthlyRate) / (1 - Math.pow(1 + monthlyRate, -months));
        return payment;
    }
}