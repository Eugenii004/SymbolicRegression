package com.example.symbolic;

public class FitnessEvaluator {
    public static double computeMSE(ExpressionTree tree, DataSet data) {
        double sum = 0;
        for (int i = 0; i < data.inputs.length; i++) {
            double pred = tree.eval(data.inputs[i]);
            double diff = pred - data.outputs[i];
            sum += diff * diff;
        }
        return sum / data.inputs.length;
    }
}