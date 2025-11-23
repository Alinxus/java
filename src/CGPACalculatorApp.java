import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * CGPA calculator UI with adjustable grading scale and course table.
 */
public class CGPACalculatorApp extends JFrame {
    private final DefaultTableModel model;
    private final JLabel resultLabel;
    private final JLabel totalCreditsLabel;
    private final JLabel normalizedLabel;
    private final JTable table;
    private final JTextField courseField;
    private final JSpinner creditsSpinner;
    private final JSpinner gradeSpinner;
    private final JSpinner scaleSpinner;
    private final SpinnerNumberModel gradeModel;

    /**
     * Builds the Swing layout and wires form, table, and summary panels.
     */
    private CGPACalculatorApp() {
        super("CGPA Calculator");
        setLayout(new BorderLayout(16, 16));
        model = new DefaultTableModel(new Object[]{"Course", "Credits", "Grade Point"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? String.class : Double.class;
            }
        };
        table = new JTable(model);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(table.getForeground());
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(560, 220));
        JLabel header = new JLabel("CGPA Planner");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 22f));
        header.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel helper = new JLabel("Add each course, set credits and grade points, then calculate.");
        helper.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel heading = new JPanel(new GridBagLayout());
        GridBagConstraints headingConstraints = new GridBagConstraints();
        headingConstraints.gridx = 0;
        headingConstraints.gridy = 0;
        headingConstraints.insets = new Insets(4, 4, 4, 4);
        heading.add(header, headingConstraints);
        headingConstraints.gridy = 1;
        heading.add(helper, headingConstraints);
        courseField = new JTextField(16);
        creditsSpinner = new JSpinner(new SpinnerNumberModel(3.0, 0.5, 30.0, 0.5));
        gradeModel = new SpinnerNumberModel(8.0, 0.0, 10.0, 0.1);
        gradeSpinner = new JSpinner(gradeModel);
        scaleSpinner = new JSpinner(new SpinnerNumberModel(10.0, 1.0, 20.0, 0.5));
        scaleSpinner.addChangeListener(createScaleListener());
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Add Course"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        formPanel.add(new JLabel("Course name"), c);
        c.gridx = 1;
        formPanel.add(courseField, c);
        c.gridx = 0;
        c.gridy = 1;
        formPanel.add(new JLabel("Credits"), c);
        c.gridx = 1;
        creditsSpinner.setPreferredSize(new Dimension(80, creditsSpinner.getPreferredSize().height));
        formPanel.add(creditsSpinner, c);
        c.gridx = 0;
        c.gridy = 2;
        formPanel.add(new JLabel("Grade point"), c);
        c.gridx = 1;
        gradeSpinner.setPreferredSize(new Dimension(80, gradeSpinner.getPreferredSize().height));
        formPanel.add(gradeSpinner, c);
        c.gridx = 0;
        c.gridy = 3;
        formPanel.add(new JLabel("Scale max"), c);
        c.gridx = 1;
        scaleSpinner.setPreferredSize(new Dimension(80, scaleSpinner.getPreferredSize().height));
        formPanel.add(scaleSpinner, c);
        JButton addButton = new JButton("Add to list");
        addButton.addActionListener(e -> addCourseFromForm());
        c.gridx = 1;
        c.gridy = 4;
        c.anchor = GridBagConstraints.EAST;
        formPanel.add(addButton, c);
        JButton removeRowButton = new JButton("Remove selected");
        removeRowButton.addActionListener(e -> removeSelectedRow());
        JButton clearButton = new JButton("Clear all");
        clearButton.addActionListener(e -> clearAllRows());
        JButton calculateButton = new JButton("Calculate CGPA");
        calculateButton.addActionListener(e -> calculateCgpa());
        JPanel actions = new JPanel();
        actions.add(removeRowButton);
        actions.add(clearButton);
        actions.add(calculateButton);
        resultLabel = new JLabel("CGPA: --");
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 18f));
        resultLabel.setHorizontalAlignment(SwingConstants.CENTER);
        totalCreditsLabel = new JLabel("Total credits: --");
        totalCreditsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        normalizedLabel = new JLabel("Normalized CGPA (out of 10): --");
        normalizedLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel summary = new JPanel(new GridBagLayout());
        summary.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Summary"), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        GridBagConstraints summaryConstraints = new GridBagConstraints();
        summaryConstraints.gridx = 0;
        summaryConstraints.gridy = 0;
        summaryConstraints.insets = new Insets(4, 4, 4, 4);
        summary.add(resultLabel, summaryConstraints);
        summaryConstraints.gridy = 1;
        summary.add(totalCreditsLabel, summaryConstraints);
        summaryConstraints.gridy = 2;
        summary.add(normalizedLabel, summaryConstraints);
        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.add(formPanel, BorderLayout.WEST);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        add(summary, BorderLayout.EAST);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(840, 420));
        setLocationRelativeTo(null);
    }

    /**
     * Computes weighted CGPA based on table rows and selected scale.
     */
    private void calculateCgpa() {
        double totalCredits = 0;
        double weightedSum = 0;
        double scale = ((Number) scaleSpinner.getValue()).doubleValue();
        for (int i = 0; i < model.getRowCount(); i++) {
            Double credits = toDouble(model.getValueAt(i, 1));
            Double gradePoint = toDouble(model.getValueAt(i, 2));
            if (credits == null && gradePoint == null) {
                continue;
            }
            if (credits == null || gradePoint == null) {
                JOptionPane.showMessageDialog(this, "Complete all numeric fields before calculating.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (credits <= 0) {
                JOptionPane.showMessageDialog(this, "Credits must be greater than zero.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (gradePoint < 0 || gradePoint > scale) {
                JOptionPane.showMessageDialog(this, "Grade points should be between 0 and the selected scale.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            totalCredits += credits;
            weightedSum += credits * gradePoint;
        }
        if (totalCredits == 0) {
            resultLabel.setText("CGPA: --");
            totalCreditsLabel.setText("Total credits: --");
            normalizedLabel.setText("Normalized CGPA (out of 10): --");
            return;
        }
        double cgpa = weightedSum / totalCredits;
        resultLabel.setText(String.format("CGPA (out of %.1f): %.2f", scale, cgpa));
        totalCreditsLabel.setText(String.format("Total credits: %.1f", totalCredits));
        double normalized = scale == 0 ? 0 : (cgpa / scale) * 10;
        if (scale == 10) {
            normalizedLabel.setText("Normalized CGPA (out of 10): --");
        } else {
            normalizedLabel.setText(String.format("Normalized CGPA (out of 10): %.2f", normalized));
        }
    }

    /**
     * Validates form inputs and appends a new course row.
     */
    private void addCourseFromForm() {
        String course = courseField.getText().trim();
        double credits = ((Number) creditsSpinner.getValue()).doubleValue();
        double gradePoint = ((Number) gradeSpinner.getValue()).doubleValue();
        double scale = ((Number) scaleSpinner.getValue()).doubleValue();
        if (credits <= 0) {
            JOptionPane.showMessageDialog(this, "Credits must be greater than zero.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (gradePoint < 0 || gradePoint > scale) {
            JOptionPane.showMessageDialog(this, "Grade points should be between 0 and the selected scale.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (course.isEmpty()) {
            course = "Course " + (model.getRowCount() + 1);
        }
        model.addRow(new Object[]{course, credits, gradePoint});
        courseField.setText("");
        creditsSpinner.setValue(3.0);
        gradeSpinner.setValue(8.0);
        courseField.requestFocusInWindow();
    }

    /**
     * Removes the highlighted course from the table model.
     */
    private void removeSelectedRow() {
        int selected = table.getSelectedRow();
        if (selected >= 0) {
            model.removeRow(selected);
        }
    }

    /**
     * Clears all course rows and resets summary values.
     */
    private void clearAllRows() {
        while (model.getRowCount() > 0) {
            model.removeRow(0);
        }
        resultLabel.setText("CGPA: --");
        totalCreditsLabel.setText("Total credits: --");
        normalizedLabel.setText("Normalized CGPA (out of 10): --");
    }

    /**
     * Converts a table cell value into a {@link Double} if possible.
     */
    private Double toDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            if (!text.isEmpty()) {
                try {
                    return Double.parseDouble(text);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return null;
    }

    /**
     * Keeps grade spinner bounds aligned with the current scale selection.
     */
    private ChangeListener createScaleListener() {
        return new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                double scale = ((Number) scaleSpinner.getValue()).doubleValue();
                double step = scale <= 5 ? 0.1 : 0.5;
                gradeModel.setStepSize(step);
                gradeModel.setMaximum(scale);
                Double current = ((Number) gradeModel.getNumber()).doubleValue();
                if (current > scale) {
                    gradeSpinner.setValue(scale);
                }
            }
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CGPACalculatorApp().setVisible(true));
    }
}



