package clustering;

import processor.CouplingAnalyzer;
import java.util.*;

public class ModuleIdentifier {

    private CouplingAnalyzer analyzer;
    private double couplingThreshold;
    private int maxModules;

    public ModuleIdentifier(CouplingAnalyzer analyzer, double couplingThreshold, int totalClasses) {
        this.analyzer = analyzer;
        this.couplingThreshold = couplingThreshold;
        this.maxModules = totalClasses / 2;
    }

    public List<Module> identifyModules(Cluster dendrogram) {
        List<Module> modules = new ArrayList<>();
        Queue<Cluster> queue = new LinkedList<>();
        queue.add(dendrogram);

        while (!queue.isEmpty() && modules.size() < maxModules) {
            Cluster current = queue.poll();

            if (current.isLeaf()) {
                modules.add(new Module(current.getClasses()));
                continue;
            }

            double avgCoupling = calculateAverageIntraClusterCoupling(current);

            if (avgCoupling >= couplingThreshold) {
                modules.add(new Module(current.getClasses()));
            } else {
                if (current.getLeft() != null) {
                    queue.add(current.getLeft());
                }
                if (current.getRight() != null) {
                    queue.add(current.getRight());
                }
            }
        }

        while (!queue.isEmpty()) {
            Cluster remaining = queue.poll();
            modules.add(new Module(remaining.getClasses()));
        }

        return modules;
    }

    private double calculateAverageIntraClusterCoupling(Cluster cluster) {
        Set<String> classes = cluster.getClasses();

        if (classes.size() <= 1) {
            return 0.0;
        }

        List<String> classList = new ArrayList<>(classes);
        double totalCoupling = 0.0;
        int pairCount = 0;

        for (int i = 0; i < classList.size(); i++) {
            for (int j = i + 1; j < classList.size(); j++) {
                String classA = classList.get(i);
                String classB = classList.get(j);
                double coupling = analyzer.calculateCoupling(classA, classB);
                totalCoupling += coupling;
                pairCount++;
            }
        }

        return pairCount > 0 ? totalCoupling / pairCount : 0.0;
    }

    public void displayModules(List<Module> modules) {
        System.out.println("\n=== Modules identifiés ===");
        System.out.println("Nombre total de modules : " + modules.size());
        System.out.println("Nombre maximum de modules autorisé : " + maxModules);
        System.out.println("Seuil de couplage (CP) : " + couplingThreshold);
        System.out.println();

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            ModuleCouplingInfo info = calculateModuleCoupling(module);
            System.out.println("Module " + (i + 1) + " :");
            System.out.println("  Classes : " + module.getClasses());
            System.out.println("  Nombre de classes : " + module.getClasses().size());
            System.out.println("  Couplage moyen interne : " + String.format("%.6f", info.avgCoupling));
            System.out.println("  Couplage total interne : " + String.format("%.6f", info.totalCoupling));
            System.out.println("  Nombre de paires : " + info.pairCount);
            System.out.println();
        }
    }

    private ModuleCouplingInfo calculateModuleCoupling(Module module) {
        Set<String> classes = module.getClasses();

        if (classes.size() <= 1) {
            return new ModuleCouplingInfo(0.0, 0.0, 0);
        }

        List<String> classList = new ArrayList<>(classes);
        double totalCoupling = 0.0;
        int pairCount = 0;

        for (int i = 0; i < classList.size(); i++) {
            for (int j = i + 1; j < classList.size(); j++) {
                String classA = classList.get(i);
                String classB = classList.get(j);
                double coupling = analyzer.calculateCoupling(classA, classB);
                totalCoupling += coupling;
                pairCount++;
            }
        }

        double avgCoupling = pairCount > 0 ? totalCoupling / pairCount : 0.0;
        return new ModuleCouplingInfo(avgCoupling, totalCoupling, pairCount);
    }

    private static class ModuleCouplingInfo {
        double avgCoupling;
        double totalCoupling;
        int pairCount;

        ModuleCouplingInfo(double avgCoupling, double totalCoupling, int pairCount) {
            this.avgCoupling = avgCoupling;
            this.totalCoupling = totalCoupling;
            this.pairCount = pairCount;
        }
    }

    public static class Module {
        private Set<String> classes;

        public Module(Set<String> classes) {
            this.classes = new HashSet<>(classes);
        }

        public Set<String> getClasses() {
            return classes;
        }

        @Override
        public String toString() {
            return classes.toString();
        }
    }
}