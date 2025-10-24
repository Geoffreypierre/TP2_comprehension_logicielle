package cli;

import clustering.ClusteringHierarchique;
import clustering.Cluster;
import clustering.ModuleIdentifier;
import clustering.ModuleGraphVisualizer;
import processor.CouplingAnalyzer;
import processor.CouplingGraph;
import spoon.Launcher;
import spoon.reflect.CtModel;
import spoon.reflect.declaration.CtClass;
import spoon.reflect.declaration.CtElement;
import spoon.reflect.declaration.CtPackage;
import visitor.CallGraph;
import visitor.MethodInvocationVisitor;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class CLILauncher {

    protected static String projectPath;
    private CouplingAnalyzer analyzer;
    private Scanner scanner;

    public CLILauncher(String path) {
        projectPath = path;
        scanner = new Scanner(System.in);
        System.out.println("Analyse du projet : " + projectPath);
        performAnalysis();
        startCLI();
    }

    private void performAnalysis() {
        try {
            Launcher launcher = new Launcher();
            launcher.addInputResource(projectPath);
            launcher.buildModel();
            CtModel model = launcher.getModel();

            MethodInvocationVisitor visitor = new MethodInvocationVisitor();

            for (CtPackage pkg : model.getAllPackages()) {
                for (CtElement ctClass : pkg.getElements(e -> e instanceof CtClass)) {
                    ctClass.accept(visitor);
                }
            }

            analyzer = new CouplingAnalyzer();
            Map<String, Collection<String>> methodCallMap = getMethodCallMap();
            analyzer.analyzeCoupling(methodCallMap);

            System.out.println("Analyse terminée.\n");
        } catch (Exception e) {
            System.err.println("Erreur lors de l'analyse : " + e.getMessage());
            e.printStackTrace();
            analyzer = new CouplingAnalyzer();
        }
    }

    private void startCLI() {
        boolean running = true;

        while (running) {
            displayMenu();
            String command = scanner.nextLine().trim();

            switch (command.toLowerCase()) {
                case "getcouplage":
                    handleGetCouplage();
                    break;
                case "graphecouplage":
                    handleGrapheCouplage();
                    break;
                case "listeclasses":
                    handleListeClasses();
                    break;
                case "matricecouplage":
                    handleMatriceCouplage();
                    break;
                case "dendrogramme":
                    handleDendrogramme();
                    break;
                case "graphedendrogramme":
                    handleGrapheDendrogramme();
                    break;
                case "identifiermodules":
                    handleIdentifierModules();
                    break;
                case "graphemodules":
                    handleGrapheModules();
                    break;
                case "quit":
                case "exit":
                    running = false;
                    System.out.println("Fermeture de l'application.");
                    break;
                default:
                    System.out.println("Commande inconnue. Veuillez réessayer.\n");
            }
        }

        scanner.close();
    }

    private void displayMenu() {
        System.out.println("=== Commandes disponibles ===");
        System.out.println("1. getCouplage - Calculer le couplage entre deux classes");
        System.out.println("2. grapheCouplage - Afficher le graphe de couplage");
        System.out.println("3. listeClasses - Lister toutes les classes analysées");
        System.out.println("4. matriceCouplage - Afficher la matrice de couplage complète");
        System.out.println("5. dendrogramme - Afficher le dendrogramme de clustering hiérarchique");
        System.out.println("6. grapheDendrogramme - Visualiser le dendrogramme graphiquement");
        System.out.println("7. identifierModules - Identifier les modules/composants");
        System.out.println("8. grapheModules - Visualiser les modules graphiquement");
        System.out.println("9. quit/exit - Quitter l'application");
        System.out.print("\nEntrez une commande : ");
    }

    private void handleGetCouplage() {
        System.out.print("Entrez le nom de la première classe : ");
        String classA = scanner.nextLine().trim();

        System.out.print("Entrez le nom de la deuxième classe : ");
        String classB = scanner.nextLine().trim();

        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        double coupling = analyzer.calculateCoupling(classA, classB);

        System.out.println("\nCouplage(" + classA + ", " + classB + ") = " + coupling);
        System.out.println();
    }

    private void handleGrapheCouplage() {
        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        System.out.println("\nAffichage du graphe de couplage...\n");
        Map<String, Map<String, Double>> couplingMatrix = analyzer.getCouplingMatrix();
        CouplingGraph.visualizeCouplingGraph(couplingMatrix);
        System.out.println("Graphe affiché dans une nouvelle fenêtre.\n");
    }

    private void handleListeClasses() {
        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        System.out.println("\n=== Classes analysées ===");
        Map<String, Map<String, Double>> couplingMatrix = analyzer.getCouplingMatrix();

        if (couplingMatrix.isEmpty()) {
            System.out.println("Aucune classe avec couplage détectée.");
        } else {
            int count = 1;
            for (String className : couplingMatrix.keySet()) {
                System.out.println(count + ". " + className);
                count++;
            }
        }
        System.out.println();
    }

    private void handleMatriceCouplage() {
        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        System.out.println();
        analyzer.displayCouplingMatrix();
        System.out.println();
    }

    private void handleDendrogramme() {
        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        ClusteringHierarchique clustering = new ClusteringHierarchique(analyzer);
        clustering.displayDendrogram();
    }

    private void handleGrapheDendrogramme() {
        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        System.out.println("\nAffichage du dendrogramme graphique...\n");
        ClusteringHierarchique clustering = new ClusteringHierarchique(analyzer);
        clustering.visualizeDendrogram();
        System.out.println("Dendrogramme affiché dans une nouvelle fenêtre.\n");
    }

    private void handleIdentifierModules() {
        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        Map<String, Map<String, Double>> couplingMatrix = analyzer.getCouplingMatrix();
        int totalClasses = couplingMatrix.keySet().size();

        if (totalClasses == 0) {
            System.out.println("\nAucune classe à analyser.\n");
            return;
        }

        System.out.print("\nEntrez le seuil de couplage (CP) : ");
        String cpInput = scanner.nextLine().trim();
        double couplingThreshold;

        try {
            couplingThreshold = Double.parseDouble(cpInput);
        } catch (NumberFormatException e) {
            System.out.println("\nValeur invalide. Utilisation de la valeur par défaut : 0.01\n");
            couplingThreshold = 0.01;
        }

        ClusteringHierarchique clustering = new ClusteringHierarchique(analyzer);
        Cluster dendrogram = clustering.buildDendrogram();

        ModuleIdentifier identifier = new ModuleIdentifier(analyzer, couplingThreshold, totalClasses);
        List<ModuleIdentifier.Module> modules = identifier.identifyModules(dendrogram);
        identifier.displayModules(modules);
    }

    private void handleGrapheModules() {
        if (analyzer == null) {
            System.out.println("\nErreur : l'analyseur n'est pas initialisé.\n");
            return;
        }

        Map<String, Map<String, Double>> couplingMatrix = analyzer.getCouplingMatrix();
        int totalClasses = couplingMatrix.keySet().size();

        if (totalClasses == 0) {
            System.out.println("\nAucune classe à analyser.\n");
            return;
        }

        System.out.print("\nEntrez le seuil de couplage (CP) : ");
        String cpInput = scanner.nextLine().trim();
        double couplingThreshold;

        try {
            couplingThreshold = Double.parseDouble(cpInput);
        } catch (NumberFormatException e) {
            System.out.println("\nValeur invalide. Utilisation de la valeur par défaut : 0.01\n");
            couplingThreshold = 0.01;
        }

        ClusteringHierarchique clustering = new ClusteringHierarchique(analyzer);
        Cluster dendrogram = clustering.buildDendrogram();

        ModuleIdentifier identifier = new ModuleIdentifier(analyzer, couplingThreshold, totalClasses);
        List<ModuleIdentifier.Module> modules = identifier.identifyModules(dendrogram);

        System.out.println("\nAffichage du graphe des modules...\n");
        ModuleGraphVisualizer.visualizeModules(modules);
        System.out.println("Graphe des modules affiché dans une nouvelle fenêtre.\n");
    }

    private Map<String, Collection<String>> getMethodCallMap() {
        try {
            java.lang.reflect.Field field = CallGraph.class.getDeclaredField("methodCallMap");
            field.setAccessible(true);
            return (Map<String, Collection<String>>) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la récupération du methodCallMap", e);
        }
    }
}