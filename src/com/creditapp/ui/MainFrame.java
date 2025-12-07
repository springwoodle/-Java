package com.creditapp.ui;

import com.creditapp.model.BankOffer;
import com.creditapp.model.OfferTableModel;
import com.creditapp.util.PersistenceUtils;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Главное окно приложения.
 * Содержит таблицу данных и панель управления.
 */
public class MainFrame extends JFrame {
    
    private static final Logger logger = Logger.getLogger(MainFrame.class.getName());
    
    private final OfferTableModel model = new OfferTableModel();
    private final JTable table = new JTable(model);

    /**
     * Конструктор главного окна.
     */
    public MainFrame() {
        super("Сравнение кредитных предложений банков");
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLayout(new BorderLayout(10,10));
        setLocationRelativeTo(null);

        // Панель кнопок
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Добавить");
        JButton editBtn = new JButton("Редактировать");
        JButton delBtn = new JButton("Удалить");
        JButton clearBtn = new JButton("Очистить");
        JButton importBtn = new JButton("Импорт CSV...");
        JButton exportBtn = new JButton("Экспорт CSV...");
        JButton graphBtn = new JButton("График переплат"); 
        
        topPanel.add(addBtn);
        topPanel.add(editBtn);
        topPanel.add(delBtn);
        topPanel.add(clearBtn);
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        topPanel.add(importBtn);
        topPanel.add(exportBtn);
        topPanel.add(graphBtn);

        add(topPanel, BorderLayout.NORTH);

        // Таблица
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowSorter(new TableRowSorter<>(model)); 
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        JLabel status = new JLabel("Добавляйте предложения банков. Выберите строку для редактирования.");
        add(status, BorderLayout.SOUTH);

        // === ОБРАБОТЧИКИ СОБЫТИЙ С ЛОГИРОВАНИЕМ ===
        
        addBtn.addActionListener(e -> {
            logger.info("Нажата кнопка: Добавить");
            OfferDialog dlg = new OfferDialog(this);
            dlg.setVisible(true);
            BankOffer o = dlg.getResult();
            if (o != null) {
                model.addOffer(o);
                logger.info("Предложение добавлено в таблицу.");
            }
        });

        editBtn.addActionListener(e -> {
            logger.info("Нажата кнопка: Редактировать");
            int sel = table.getSelectedRow();
            if (sel == -1) { 
                JOptionPane.showMessageDialog(this, "Выберите запись для редактирования");
                return; 
            }
            int modelIndex = table.convertRowIndexToModel(sel); 
            BankOffer current = model.getOfferAt(modelIndex);
            OfferDialog dlg = new OfferDialog(this);
            dlg.setOffer(current);
            dlg.setVisible(true);
            BankOffer res = dlg.getResult();
            if (res != null) {
                model.updateOffer(modelIndex, res);
                logger.info("Предложение обновлено.");
            }
        });

        delBtn.addActionListener(e -> {
            logger.info("Нажата кнопка: Удалить");
            int sel = table.getSelectedRow();
            if (sel == -1) { 
                JOptionPane.showMessageDialog(this, "Выберите запись для удаления"); 
                return; 
            }
            if (JOptionPane.showConfirmDialog(this, "Удалить выбранную запись?", "Подтвердите", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                int modelIndex = table.convertRowIndexToModel(sel);
                model.removeOffer(modelIndex);
                logger.info("Запись удалена.");
            }
        });

        clearBtn.addActionListener(e -> {
            logger.info("Нажата кнопка: Очистить");
            if (JOptionPane.showConfirmDialog(this, "Очистить всю таблицу?", "Подтвердите", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                model.clear();
                logger.info("Таблица очищена.");
            }
        });

        importBtn.addActionListener(e -> {
            logger.info("Нажата кнопка: Импорт");
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                try {
                    List<BankOffer> list = PersistenceUtils.loadFromCsv(file);
                    model.setAll(list);
                    JOptionPane.showMessageDialog(this, "Импортировано " + list.size() + " записей.");
                } catch (Exception ex) {
                    // Логирование ошибки уже есть в PersistenceUtils, здесь только GUI уведомление
                    JOptionPane.showMessageDialog(this, "Ошибка импорта: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        exportBtn.addActionListener(e -> {
            logger.info("Нажата кнопка: Экспорт");
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                try {
                    PersistenceUtils.saveToCsv(file, model.getAll());
                    JOptionPane.showMessageDialog(this, "Экспорт выполнен.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Ошибка экспорта: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        graphBtn.addActionListener(e -> {
            logger.info("Нажата кнопка: График");
            showGraphData();
        });
    }
    
    /**
     * Отображает данные для графика в диалоговом окне.
     */
    private void showGraphData() {
        try {
            List<BankOffer> offers = model.getAll();
            if (offers.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Сначала добавьте предложения для сравнения.", "Нет данных", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Данные для графика 'Общая переплата':\n\n");

            for (BankOffer offer : offers) {
                sb.append(String.format("%s: %.2f руб. (Сумма: %.0f, Ставка: %.1f%%)%n", 
                        offer.getBankName(), 
                        offer.getTotalOverpayment(), 
                        offer.getAmount(), 
                        offer.getAnnualRate()));
            }

            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(450, 300));

            JOptionPane.showMessageDialog(this, scrollPane, "График переплат (Данные)", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Ошибка при построении данных графика", e);
            JOptionPane.showMessageDialog(this, "Ошибка отображения графика", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}