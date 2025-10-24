package clustering;

import processor.CouplingAnalyzer;

import java.util.*;

public class ClusteringHierarchique {

    private CouplingAnalyzer analyzer;
    private Map<String, Map<String, Double>> couplingMatrix;

    public ClusteringHierarchique(CouplingAnalyzer analyzer) {
        this.analyzer = analyzer;
        this.couplingMatrix = analyzer.getCouplingMatrix();
    }

    public Cluster buildDendrogram() {
        Set<String> classes = extractionInformation();
        List<Cluster> clusters = new ArrayList<>();

        for (String className : classes) {
            clusters.add(new Cluster(className));
        }

        while (clusters.size() > 1) {
            ClusterPair pair = clusterProche(clusters);
            Cluster c1 = pair.getCluster1();
            Cluster c2 = pair.getCluster2();

            Cluster c3 = new Cluster(c1, c2);

            clusters.remove(c1);
            clusters.remove(c2);
            clusters.add(c3);
        }

        Cluster dendro = clusters.get(0);
        return dendro;
    }

    public void displayDendrogram() {
        Cluster dendro = buildDendrogram();
        System.out.println("\n=== Dendrogramme de clustering hiérarchique ===");
        System.out.println(dendro.toString());
        System.out.println();
    }

    public void visualizeDendrogram() {
        Cluster dendro = buildDendrogram();
        clustering.DendrogramVisualizer.visualizeDendrogram(dendro);
    }

    private Set<String> extractionInformation() {
        Set<String> allClasses = new HashSet<>();
        allClasses.addAll(couplingMatrix.keySet());

        for (Map<String, Double> connections : couplingMatrix.values()) {
            allClasses.addAll(connections.keySet());
        }

        return allClasses;
    }

    private ClusterPair clusterProche(List<Cluster> clusters) {
        Cluster bestC1 = null;
        Cluster bestC2 = null;
        double maxCoupling = -1.0;

        for (int i = 0; i < clusters.size(); i++) {
            for (int j = i + 1; j < clusters.size(); j++) {
                Cluster c1 = clusters.get(i);
                Cluster c2 = clusters.get(j);

                double coupling = calculateClusterCoupling(c1, c2);

                if (coupling > maxCoupling) {
                    maxCoupling = coupling;
                    bestC1 = c1;
                    bestC2 = c2;
                }
            }
        }

        return new ClusterPair(bestC1, bestC2, maxCoupling);
    }

    private double calculateClusterCoupling(Cluster c1, Cluster c2) {
        double totalCoupling = 0.0;
        int count = 0;

        for (String classA : c1.getClasses()) {
            for (String classB : c2.getClasses()) {
                double coupling = analyzer.calculateCoupling(classA, classB);
                totalCoupling += coupling;
                count++;
            }
        }

        return count > 0 ? totalCoupling / count : 0.0;
    }

    private static class ClusterPair {
        private Cluster cluster1;
        private Cluster cluster2;
        private double coupling;

        public ClusterPair(Cluster cluster1, Cluster cluster2, double coupling) {
            this.cluster1 = cluster1;
            this.cluster2 = cluster2;
            this.coupling = coupling;
        }

        public Cluster getCluster1() {
            return cluster1;
        }

        public Cluster getCluster2() {
            return cluster2;
        }

        public double getCoupling() {
            return coupling;
        }
    }
}