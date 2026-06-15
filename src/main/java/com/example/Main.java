import com.example.symbolic.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;

public class Main extends JFrame {
    private DataSet data = new DataSet();
    private JTextArea formulaArea;
    private JButton loadButton, runButton, exportJavaButton, exportExcelButton;
    private JLabel statusLabel;
    private ChartPanel chartPanel;
    private XYSeries series;
    private GeneticProgramming gp;

    public Main() {
        setTitle("Symbolic Regression with Genetic Programming");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLayout(new BorderLayout());

        // Панель управления
        JPanel controlPanel = new JPanel();
        loadButton = new JButton("Load CSV");
        runButton = new JButton("Start Evolution");
        exportJavaButton = new JButton("Export to Java");
        exportExcelButton = new JButton("Export to Excel");
        statusLabel = new JLabel("No data loaded", SwingConstants.CENTER);
        controlPanel.add(loadButton);
        controlPanel.add(runButton);
        controlPanel.add(exportJavaButton);
        controlPanel.add(exportExcelButton);
        add(controlPanel, BorderLayout.NORTH);

        // Текстовая область для формулы
        formulaArea = new JTextArea(8, 40);
        formulaArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(formulaArea);
        add(scrollPane, BorderLayout.CENTER);

        // График сходимости
        series = new XYSeries("Best MSE");
        XYSeriesCollection dataset = new XYSeriesCollection(series);
        JFreeChart chart = ChartFactory.createXYLineChart(
                "Convergence", "Generation", "MSE",
                dataset, PlotOrientation.VERTICAL, true, true, false);
        chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 300));
        add(chartPanel, BorderLayout.SOUTH);

        add(statusLabel, BorderLayout.EAST);

        // обработчики
        loadButton.addActionListener(e -> loadCSV());
        runButton.addActionListener(e -> runEvolution());
        exportJavaButton.addActionListener(e -> exportToJava());
        exportExcelButton.addActionListener(e -> exportToExcel());

        pack();
        setLocationRelativeTo(null);
    }

    private void loadCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                data.loadCSV(chooser.getSelectedFile().getAbsolutePath());
                statusLabel.setText("Loaded: " + data.inputs.length + " rows, " + data.numVars + " variables");
                formulaArea.setText("Data ready. Press Start Evolution.");
                runButton.setEnabled(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error loading CSV: " + ex.getMessage());
            }
        }
    }

    private void runEvolution() {
        if (data == null || data.inputs.length == 0) {
            JOptionPane.showMessageDialog(this, "Load data first!");
            return;
        }
        runButton.setEnabled(false);
        statusLabel.setText("Evolution running...");
        // параметры настройки (можно вынести в поля)
        gp = new GeneticProgramming(data, 100, 6, 0.8, 0.2, 50);
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                gp.run();
                return null;
            }
            @Override
            protected void done() {
                ExpressionTree best = gp.getBest();
                formulaArea.setText("Best formula: " + best.toString() + "\nMSE = " + FitnessEvaluator.computeMSE(best, data));
                // обновить график
                series.clear();
                java.util.List<Double> hist = gp.getFitnessHistory();
                for (int i = 0; i < hist.size(); i++) {
                    series.add(i, hist.get(i));
                }
                statusLabel.setText("Evolution finished");
                runButton.setEnabled(true);
            }
        };
        worker.execute();
    }

    private void exportToJava() {
        if (gp == null) {
            JOptionPane.showMessageDialog(this, "Run evolution first!");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile() + ".java")) {
                fw.write(ExportUtils.toJavaCode(gp.getBest(), "formula"));
                JOptionPane.showMessageDialog(this, "Java class exported.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
            }
        }
    }

    private void exportToExcel() {
        if (gp == null) {
            JOptionPane.showMessageDialog(this, "Run evolution first!");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile() + ".txt")) {
                fw.write("Excel formula: " + ExportUtils.toExcelFormula(gp.getBest()));
                JOptionPane.showMessageDialog(this, "Excel formula exported.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}