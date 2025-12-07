package com.creditapp.model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Модель таблицы для отображения списка кредитных предложений.
 * Наследуется от AbstractTableModel для интеграции с JTable.
 */
public class OfferTableModel extends AbstractTableModel {
    
    private final String[] columns = {"Банк", "Сумма", "Ставка (%)", "Срок (мес)", "Ежемесячный платёж", "Переплата"};
    private final List<BankOffer> data = new ArrayList<>();

    @Override
    public int getRowCount() { return data.size(); }

    @Override
    public int getColumnCount() { return columns.length; }

    @Override
    public String getColumnName(int column) { return columns[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        BankOffer b = data.get(rowIndex);
        switch (columnIndex) {
            case 0: return b.getBankName();
            case 1: return b.getAmount();
            case 2: return b.getAnnualRate();
            case 3: return b.getMonths();
            case 4: return String.format("%.2f", b.getMonthlyPayment());
            case 5: return String.format("%.2f", b.getTotalOverpayment());
            default: return null;
        }
    }

    /**
     * Получить объект предложения по индексу строки.
     * @param row индекс строки
     * @return объект BankOffer
     */
    public BankOffer getOfferAt(int row) {
        return data.get(row);
    }

    /**
     * Добавить новое предложение в таблицу.
     * @param offer объект BankOffer
     */
    public void addOffer(BankOffer offer) {
        data.add(offer);
        fireTableRowsInserted(data.size()-1, data.size()-1);
    }

    /**
     * Обновить существующее предложение.
     * @param index индекс строки
     * @param offer новый объект BankOffer
     */
    public void updateOffer(int index, BankOffer offer) {
        data.set(index, offer);
        fireTableRowsUpdated(index, index);
    }

    /**
     * Удалить предложение из таблицы.
     * @param index индекс строки
     */
    public void removeOffer(int index) {
        data.remove(index);
        fireTableRowsDeleted(index, index);
    }

    /**
     * Очистить всю таблицу.
     */
    public void clear() {
        int size = data.size();
        data.clear();
        if (size>0) fireTableRowsDeleted(0, size-1);
    }

    /**
     * Получить список всех предложений.
     * @return список BankOffer
     */
    public List<BankOffer> getAll() {
        return new ArrayList<>(data);
    }

    /**
     * Заменить данные в таблице новым списком.
     * @param list новый список предложений
     */
    public void setAll(List<BankOffer> list) {
        data.clear();
        data.addAll(list);
        fireTableDataChanged();
    }
}