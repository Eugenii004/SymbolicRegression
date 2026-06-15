package com.example.symbolic;

import com.example.symbolic.ExpressionTree.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class GeneticProgramming {
    private DataSet data;
    private int popSize;
    private int maxDepth;
    private double crossoverRate;
    private double mutationRate;
    private int maxGenerations;
    private int numVars;

    private List<ExpressionTree> population;
    private List<Double> fitnessHistory; // лучшее MSE по поколениям

    private Random rand = ThreadLocalRandom.current();

    public GeneticProgramming(DataSet data, int popSize, int maxDepth,
                              double crossoverRate, double mutationRate, int maxGenerations) {
        this.data = data;
        this.popSize = popSize;
        this.maxDepth = maxDepth;
        this.crossoverRate = crossoverRate;
        this.mutationRate = mutationRate;
        this.maxGenerations = maxGenerations;
        this.numVars = data.numVars;
        fitnessHistory = new ArrayList<>();
    }

    // Создание случайного дерева (полный метод "grow")
    private Node randomTree(int depth, boolean full) {
        if (depth >= maxDepth) {
            return randomTerminal();
        }
        // если full, то всегда оператор (если не превысили глубину)
        if (full || rand.nextBoolean()) {
            Node op = randomOperator();
            if (op instanceof ExpressionTree.OpNode) {
                ExpressionTree.OpNode opNode = (ExpressionTree.OpNode) op;
                opNode.left = randomTree(depth+1, full);
                opNode.right = randomTree(depth+1, full);
                return opNode;
            } else {
                return randomTerminal(); // fallback
            }
        } else {
            return randomTerminal();
        }
    }

    private Node randomTerminal() {
        if (rand.nextDouble() < 0.5) {
            // переменная
            int idx = rand.nextInt(numVars);
            return new ExpressionTree.VarNode(idx);
        } else {
            // константа от -5 до 5
            double val = rand.nextDouble() * 10 - 5;
            return new ExpressionTree.ConstNode(val);
        }
    }

    private Node randomOperator() {
        int op = rand.nextInt(4);
        switch (op) {
            case 0: return new ExpressionTree.AddNode(null, null);
            case 1: return new ExpressionTree.SubNode(null, null);
            case 2: return new ExpressionTree.MulNode(null, null);
            case 3: return new ExpressionTree.DivNode(null, null);
            default: return new ExpressionTree.AddNode(null, null);
        }
    }

    public void initPopulation() {
        population = new ArrayList<>();
        for (int i = 0; i < popSize; i++) {
            Node root = randomTree(0, rand.nextBoolean()); // mix full & grow
            ExpressionTree tree = new ExpressionTree(root);
            population.add(tree);
        }
    }

    private double evaluate(ExpressionTree tree) {
        return FitnessEvaluator.computeMSE(tree, data);
    }

    private ExpressionTree tournamentSelection(int tournamentSize) {
        ExpressionTree best = null;
        double bestFitness = Double.MAX_VALUE;
        for (int i = 0; i < tournamentSize; i++) {
            int idx = rand.nextInt(popSize);
            ExpressionTree ind = population.get(idx);
            double fit = evaluate(ind);
            if (fit < bestFitness) {
                bestFitness = fit;
                best = ind;
            }
        }
        return best.copy();
    }

    // Кроссовер: обмен случайными поддеревьями
    private ExpressionTree crossover(ExpressionTree p1, ExpressionTree p2) {
        Node n1 = p1.getRoot();
        Node n2 = p2.getRoot();
        Node copy1 = n1.copy();
        Node copy2 = n2.copy();

        // Заменяем случайный узел в copy1 на случайный узел из copy2
        List<Node> nodes1 = collectNodes(copy1);
        List<Node> nodes2 = collectNodes(copy2);
        if (nodes1.isEmpty() || nodes2.isEmpty()) return new ExpressionTree(copy1);
        Node selected1 = nodes1.get(rand.nextInt(nodes1.size()));
        Node selected2 = nodes2.get(rand.nextInt(nodes2.size()));

        // Нужно заменить selected1 на копию selected2 (сохраняя тип)
        replaceNode(copy1, selected1, selected2.copy());
        return new ExpressionTree(copy1);
    }

    private List<Node> collectNodes(Node node) {
        List<Node> list = new ArrayList<>();
        collectNodesRec(node, list);
        return list;
    }
    private void collectNodesRec(Node node, List<Node> list) {
        list.add(node);
        if (node instanceof ExpressionTree.OpNode) {
            ExpressionTree.OpNode op = (ExpressionTree.OpNode) node;
            collectNodesRec(op.left, list);
            collectNodesRec(op.right, list);
        }
    }
    private void replaceNode(Node root, Node target, Node replacement) {
        if (root == target) {
            // нельзя просто так заменить, нужно изменить ссылку у родителя
            // упростим: будем менять поля у OpNode, но для корня отдельно
            return;
        }
        // Обходим и заменяем ссылки
        if (root instanceof ExpressionTree.OpNode) {
            ExpressionTree.OpNode op = (ExpressionTree.OpNode) root;
            if (op.left == target) op.left = replacement;
            else if (op.right == target) op.right = replacement;
            else {
                replaceNode(op.left, target, replacement);
                replaceNode(op.right, target, replacement);
            }
        }
    }

    // Мутация: замена поддерева случайным новым
    private ExpressionTree mutate(ExpressionTree tree) {
        Node root = tree.getRoot().copy();
        List<Node> nodes = collectNodes(root);
        if (nodes.isEmpty()) return tree;
        Node target = nodes.get(rand.nextInt(nodes.size()));
        Node newSubtree = randomTree(0, false);
        replaceNode(root, target, newSubtree);
        return new ExpressionTree(root);
    }

    public void run() {
        initPopulation();
        for (int gen = 0; gen < maxGenerations; gen++) {
            List<ExpressionTree> newPop = new ArrayList<>();
            // элитизм: сохраняем лучшего
            ExpressionTree best = population.stream().min(Comparator.comparingDouble(this::evaluate)).get();
            newPop.add(best.copy());

            while (newPop.size() < popSize) {
                ExpressionTree parent1 = tournamentSelection(5);
                ExpressionTree parent2 = tournamentSelection(5);
                ExpressionTree child;
                if (rand.nextDouble() < crossoverRate) {
                    child = crossover(parent1, parent2);
                } else {
                    child = parent1.copy();
                }
                if (rand.nextDouble() < mutationRate) {
                    child = mutate(child);
                }
                newPop.add(child);
            }
            population = newPop;

            double bestMSE = evaluate(best);
            fitnessHistory.add(bestMSE);
            System.out.printf("Generation %d, best MSE = %.6f, expr = %s%n", gen, bestMSE, best);
        }
    }

    public ExpressionTree getBest() {
        return population.stream().min(Comparator.comparingDouble(this::evaluate)).get();
    }

    public List<Double> getFitnessHistory() {
        return fitnessHistory;
    }
}