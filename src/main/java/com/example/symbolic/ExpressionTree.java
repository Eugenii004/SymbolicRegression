package com.example.symbolic;

import java.util.*;

public class ExpressionTree {
    public interface Node {
        double eval(double[] vars);   // vars[0]=x1, vars[1]=x2, ...
        String toExpression();        // строковое представление
        Node copy();
        int height();
    }

    public static class ConstNode implements Node {
        double value;
        public ConstNode(double v) { value = v; }
        public double eval(double[] vars) { return value; }
        public String toExpression() { return Double.toString(value); }
        public Node copy() { return new ConstNode(value); }
        public int height() { return 1; }
    }

    public static class VarNode implements Node {
        int index; // 0 -> x1, 1 -> x2, ...
        public VarNode(int idx) { index = idx; }
        public double eval(double[] vars) { return vars[index]; }
        public String toExpression() { return "x" + (index+1); }
        public Node copy() { return new VarNode(index); }
        public int height() { return 1; }
    }

    public static abstract class OpNode implements Node {
        Node left, right;
        public OpNode(Node l, Node r) { left = l; right = r; }
        public int height() { return 1 + Math.max(left.height(), right.height()); }
    }

    public static class AddNode extends OpNode {
        public AddNode(Node l, Node r) { super(l, r); }
        public double eval(double[] vars) { return left.eval(vars) + right.eval(vars); }
        public String toExpression() { return "(" + left.toExpression() + "+" + right.toExpression() + ")"; }
        public Node copy() { return new AddNode(left.copy(), right.copy()); }
    }

    public static class SubNode extends OpNode {
        public SubNode(Node l, Node r) { super(l, r); }
        public double eval(double[] vars) { return left.eval(vars) - right.eval(vars); }
        public String toExpression() { return "(" + left.toExpression() + "-" + right.toExpression() + ")"; }
        public Node copy() { return new SubNode(left.copy(), right.copy()); }
    }

    public static class MulNode extends OpNode {
        public MulNode(Node l, Node r) { super(l, r); }
        public double eval(double[] vars) { return left.eval(vars) * right.eval(vars); }
        public String toExpression() { return "(" + left.toExpression() + "*" + right.toExpression() + ")"; }
        public Node copy() { return new MulNode(left.copy(), right.copy()); }
    }

    public static class DivNode extends OpNode {
        public DivNode(Node l, Node r) { super(l, r); }
        public double eval(double[] vars) {
            double denom = right.eval(vars);
            if (Math.abs(denom) < 1e-9) return 1.0; // защита от деления на ноль
            return left.eval(vars) / denom;
        }
        public String toExpression() { return "(" + left.toExpression() + "/" + right.toExpression() + ")"; }
        public Node copy() { return new DivNode(left.copy(), right.copy()); }
    }

    // корень дерева
    private Node root;
    public ExpressionTree(Node r) { root = r; }
    public double eval(double[] vars) { return root.eval(vars); }
    public String toString() { return root.toExpression(); }
    public Node getRoot() { return root; }
    public void setRoot(Node r) { root = r; }
    public int height() { return root.height(); }
    public ExpressionTree copy() { return new ExpressionTree(root.copy()); }
}