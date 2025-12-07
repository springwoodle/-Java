package com.creditapp.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Модель данных "Кредитное предложение".
 * Хранит информацию о банке, сумме, ставке и сроке кредита.
 * Реализует интерфейс Serializable для возможности сохранения состояния.
 */
public class BankOffer implements Serializable {
    private String bankName;
    private double amount;
    private double annualRate;
    private int months;
    private double monthlyPayment;
    private double totalOverpayment;

    /**
     * Конструктор по умолчанию.
     */
    public BankOffer() {}

    /**
     * Полный конструктор для создания объекта предложения.
     * Автоматически рассчитывает переплату.
     *
     * @param bankName название банка
     * @param amount сумма кредита
     * @param annualRate годовая процентная ставка
     * @param months срок в месяцах
     * @param monthlyPayment рассчитанный ежемесячный платеж
     */
    public BankOffer(String bankName, double amount, double annualRate, int months, double monthlyPayment) {
        this.bankName = bankName;
        this.amount = amount;
        this.annualRate = annualRate;
        this.months = months;
        this.monthlyPayment = monthlyPayment;
        this.totalOverpayment = (monthlyPayment * months) - amount;
    }

    /**
     * Получить название банка.
     * @return название банка
     */
    public String getBankName() { return bankName; }
    
    /**
     * Установить название банка.
     * @param bankName название банка
     */
    public void setBankName(String bankName) { this.bankName = bankName; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getAnnualRate() { return annualRate; }
    public void setAnnualRate(double annualRate) { this.annualRate = annualRate; }

    public int getMonths() { return months; }
    public void setMonths(int months) { this.months = months; }

    public double getMonthlyPayment() { return monthlyPayment; }
    
    /**
     * Устанавливает ежемесячный платеж и пересчитывает общую переплату.
     * @param monthlyPayment ежемесячный платеж
     */
    public void setMonthlyPayment(double monthlyPayment) { 
        this.monthlyPayment = monthlyPayment; 
        this.totalOverpayment = (monthlyPayment * months) - amount;
    }

    /**
     * Получить общую переплату по кредиту.
     * @return сумма переплаты
     */
    public double getTotalOverpayment() { return totalOverpayment; }

    @Override
    public String toString() {
        return bankName + " | " + amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BankOffer)) return false;
        BankOffer bankOffer = (BankOffer) o;
        return Double.compare(bankOffer.amount, amount) == 0 &&
                Double.compare(bankOffer.annualRate, annualRate) == 0 &&
                months == bankOffer.months &&
                Objects.equals(bankName, bankOffer.bankName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bankName, amount, annualRate, months);
    }
}