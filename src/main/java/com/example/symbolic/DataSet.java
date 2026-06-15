package com.example.symbolic;

import com.opencsv.CSVReader;
import java.io.*;
import java.util.*;

public class DataSet {
    public double[][] inputs;   // строки = образцы, столбцы = переменные (x1, x2, ...)
    public double[] outputs;    // y
    public int numVars;

    public void loadCSV(String filename) throws Exception {
        try (CSVReader reader = new CSVReader(new FileReader(filename))) {
            List<String[]> lines = reader.readAll();
            if (lines.isEmpty()) throw new Exception("Empty file");
            int rows = lines.size();
            String[] header = lines.get(0);
            // последний столбец считаем y
            numVars = header.length - 1;
            inputs = new double[rows][numVars];
            outputs = new double[rows];
            for (int i = 1; i < rows; i++) {
                String[] parts = lines.get(i);
                for (int j = 0; j < numVars; j++) {
                    inputs[i-1][j] = Double.parseDouble(parts[j]);
                }
                outputs[i-1] = Double.parseDouble(parts[numVars]);
            }
            // обрезаем до реального числа строк
            rows = rows - 1;
            double[][] trimmedInputs = new double[rows][numVars];
            double[] trimmedOutputs = new double[rows];
            System.arraycopy(inputs, 0, trimmedInputs, 0, rows);
            System.arraycopy(outputs, 0, trimmedOutputs, 0, rows);
            inputs = trimmedInputs;
            outputs = trimmedOutputs;
        }
    }
}