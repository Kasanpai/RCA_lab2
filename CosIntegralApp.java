import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

// --- Класс для хранения данных одной записи ---
class RecIntegral {
    private static int counter = 0; // счетчик для уникального ID
    private final int id;           // уникальный идентификатор
    private double lowerBound;
    private double upperBound;
    private double step;
    private double result;

    public RecIntegral(double lowerBound, double upperBound, double step) {
        this.id = counter++;
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.step = step;
        this.result = 0.0;
    }

    public int getId() { return id; }
    public double getLowerBound() { return lowerBound; }
    public void setLowerBound(double lowerBound) { this.lowerBound = lowerBound; }
    public double getUpperBound() { return upperBound; }
    public void setUpperBound(double upperBound) { this.upperBound = upperBound; }
    public double getStep() { return step; }
    public void setStep(double step) { this.step = step; }
    public double getResult() { return result; }
    public void setResult(double result) { this.result = result; }
    
    public boolean equalsById(int otherId) {
        return this.id == otherId;
    }
}

// --- Основное приложение ---
public class CosIntegralApp extends JFrame {

    private JTextField lowerField;
    private JTextField upperField;
    private JTextField stepField;
    private JTable table;
    private DefaultTableModel tableModel;
    private ArrayList<RecIntegral> integralList;

    public CosIntegralApp() {
        setTitle("Вычисление интеграла cos(x) с коллекциями");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 800);
        setLocationRelativeTo(null);

        integralList = new ArrayList<>();

        // --- Панель ввода ---
        JPanel inputPanel = new JPanel(new FlowLayout());
        lowerField = new JTextField(5);
        upperField = new JTextField(5);
        stepField = new JTextField(5);

        inputPanel.add(new JLabel("Нижняя граница:"));
        inputPanel.add(lowerField);
        inputPanel.add(new JLabel("Верхняя граница:"));
        inputPanel.add(upperField);
        inputPanel.add(new JLabel("Шаг:"));
        inputPanel.add(stepField);

        // --- Таблица ---
        tableModel = new DefaultTableModel(new Object[]{"ID", "Нижняя граница", "Верхняя граница", "Шаг", "Результат"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 1 && column <= 3; // ID и результат нельзя редактировать
            }
        };
        table = new JTable(tableModel);
        table.getColumn("ID").setMinWidth(0);
        table.getColumn("ID").setMaxWidth(0);
        table.getColumn("ID").setWidth(0);

        JScrollPane scrollPane = new JScrollPane(table);

        // --- Кнопки ---
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Добавить");
        JButton deleteButton = new JButton("Удалить");
        JButton computeButton = new JButton("Вычислить");
        JButton clearButton = new JButton("Очистить");
        JButton fillButton = new JButton("Заполнить");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(computeButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(fillButton);

        addButton.addActionListener(e -> addRow());
        deleteButton.addActionListener(e -> deleteRow());
        computeButton.addActionListener(e -> computeIntegral());
        clearButton.addActionListener(e -> clearTable());
        fillButton.addActionListener(e -> fillTable());

        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addRow() {
        try {
            String lowerStr = lowerField.getText();
            String upperStr = upperField.getText();
            String stepStr = stepField.getText();

            if (lowerStr.isEmpty() || upperStr.isEmpty() || stepStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Пожалуйста, заполните все поля.");
                return;
            }

            double lower = Double.parseDouble(lowerStr);
            double upper = Double.parseDouble(upperStr);
            double step = Double.parseDouble(stepStr);

            RecIntegral record = new RecIntegral(lower, upper, step);
            integralList.add(record);

            tableModel.addRow(new Object[]{record.getId(), lower, upper, step, ""});
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Некорректный ввод чисел.");
        }
    }

    private void deleteRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            try {
                int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
                integralList.removeIf(rec -> rec.equalsById(id));
                tableModel.removeRow(selectedRow);
            } catch (Exception e) {
                // Игнорируем ошибки
            }
        } else {
            JOptionPane.showMessageDialog(this, "Выберите строку для удаления.");
        }
    }

    private void clearTable() {
        tableModel.setRowCount(0); // данные в списке остаются
    }

    private void fillTable() {
        tableModel.setRowCount(0);
        for (RecIntegral rec : integralList) {
            tableModel.addRow(new Object[]{
                rec.getId(),
                rec.getLowerBound(),
                rec.getUpperBound(),
                rec.getStep(),
                rec.getResult() == 0.0 ? "" : rec.getResult()
            });
        }
    }

    private void computeIntegral() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите строку для вычисления.");
            return;
        }

        try {
            int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            RecIntegral currentRec = null;
            for (RecIntegral rec : integralList) {
                if (rec.equalsById(id)) {
                    currentRec = rec;
                    break;
                }
            }

            if (currentRec != null) {
                double a = Double.parseDouble(tableModel.getValueAt(selectedRow, 1).toString());
                double b = Double.parseDouble(tableModel.getValueAt(selectedRow, 2).toString());
                double h = Double.parseDouble(tableModel.getValueAt(selectedRow, 3).toString());

                if (h <= 0 || b <= a) {
                    JOptionPane.showMessageDialog(this, "Некорректные границы или шаг.");
                    return;
                }

                double sum = 0;
                double x;
                for (x = a; x < b; x += h) sum += Math.cos(x) * h;
                sum += (x > b) ? Math.cos(b) * (b - (x - h)) : 0;

                currentRec.setLowerBound(a);
                currentRec.setUpperBound(b);
                currentRec.setStep(h);
                currentRec.setResult(sum);

                tableModel.setValueAt(sum, selectedRow, 4);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Некорректный ввод чисел в таблице.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CosIntegralApp app = new CosIntegralApp();
            app.setVisible(true);
        });
    }
}
