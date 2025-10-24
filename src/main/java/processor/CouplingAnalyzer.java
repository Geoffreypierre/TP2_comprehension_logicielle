package processor;

import java.util.*;

public class CouplingAnalyzer {

    private Map<String, Set<String>> classToCalls = new HashMap<>();
    private Map<String, Map<String, Integer>> classRelationCounts = new HashMap<>();
    private int totalRelations = 0;

    public void analyzeCoupling(Map<String, Collection<String>> methodCallMap) {
        for (Map.Entry<String, Collection<String>> entry : methodCallMap.entrySet()) {
            String callerMethod = entry.getKey();
            String callerClass = extractClassName(callerMethod);

            for (String calledMethod : entry.getValue()) {
                String calledClass = extractClassName(calledMethod);

                if (callerClass != null && calledClass != null && !callerClass.equals(calledClass)) {
                    classToCalls.computeIfAbsent(callerClass, k -> new HashSet<>()).add(calledClass);

                    classRelationCounts.computeIfAbsent(callerClass, k -> new HashMap<>())
                            .merge(calledClass, 1, Integer::sum);

                    totalRelations++;
                }
            }
        }
    }

    public double calculateCoupling(String classA, String classB) {
        if (totalRelations == 0) {
            return 0.0;
        }

        int relationsAB = 0;

        if (classRelationCounts.containsKey(classA) && classRelationCounts.get(classA).containsKey(classB)) {
            relationsAB += classRelationCounts.get(classA).get(classB);
        }
        if (classRelationCounts.containsKey(classB) && classRelationCounts.get(classB).containsKey(classA)) {
            relationsAB += classRelationCounts.get(classB).get(classA);
        }

        return (double) relationsAB / totalRelations;
    }

    public void displayCouplingMatrix() {
        Set<String> allClasses = new TreeSet<>(classToCalls.keySet());

        for (Set<String> called : classToCalls.values()) {
            allClasses.addAll(called);
        }

        List<String> classList = new ArrayList<>(allClasses);
        double nbCouplage = 0.0;

        for (int i = 0; i < classList.size(); i++) {
            for (int j = i + 1; j < classList.size(); j++) {
                nbCouplage += calculateCoupling(classList.get(i), classList.get(j));
            }
        }

        System.out.println("Somme des couplage : " + nbCouplage);
        System.out.println("Matrice de couplage :");
        System.out.println("Total relations : " + totalRelations);
        System.out.println();

        for (int i = 0; i < classList.size(); i++) {
            for (int j = i + 1; j < classList.size(); j++) {
                String classA = classList.get(i);
                String classB = classList.get(j);
                double coupling = calculateCoupling(classA, classB);

                if (coupling > 0) {
                    System.out.println("Couplage(" + classA + ", " + classB + ") = " + coupling);
                }
            }
        }
    }

    public Map<String, Map<String, Double>> getCouplingMatrix() {
        Map<String, Map<String, Double>> couplingMatrix = new HashMap<>();
        Set<String> allClasses = new TreeSet<>(classToCalls.keySet());

        for (String classB : allClasses) {
            for (String classA : allClasses) {
                if (classToCalls.containsKey(classA) && classToCalls.get(classA).contains(classB)) {
                    allClasses.add(classB);
                }
            }
        }

        for (String classA : allClasses) {
            for (String classB : allClasses) {
                if (!classA.equals(classB)) {
                    double coupling = calculateCoupling(classA, classB);
                    if (coupling > 0) {
                        couplingMatrix.computeIfAbsent(classA, k -> new HashMap<>()).put(classB, coupling);
                    }
                }
            }
        }

        return couplingMatrix;
    }

    private String extractClassName(String methodSignature) {
        if (methodSignature == null || !methodSignature.contains(".")) {
            return null;
        }
        int lastDotIndex = methodSignature.lastIndexOf('.');
        return methodSignature.substring(0, lastDotIndex);
    }
}