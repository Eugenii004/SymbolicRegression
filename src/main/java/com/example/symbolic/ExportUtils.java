package com.example.symbolic;

public class ExportUtils {
    public static String toJavaCode(ExpressionTree tree, String methodName) {
        StringBuilder sb = new StringBuilder();
        sb.append("public static double ").append(methodName).append("(double[] x) {\n");
        sb.append("    return ").append(tree.toString()).append(";\n");
        sb.append("}\n");
        return sb.toString();
    }

    public static String toExcelFormula(ExpressionTree tree) {
        // очень упрощённо: заменяем x1 на A1, x2 на B1 и т.д.
        String expr = tree.toString();
        expr = expr.replace("x1", "A1");
        expr = expr.replace("x2", "B1");
        expr = expr.replace("x3", "C1");
        return expr;
    }
}