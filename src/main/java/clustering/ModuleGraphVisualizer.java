package clustering;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;

import java.util.List;
import java.util.Random;

public class ModuleGraphVisualizer {

    public static void visualizeModules(List<ModuleIdentifier.Module> modules) {
        System.setProperty("org.graphstream.ui", "swing");

        Graph graph = new SingleGraph("Graphe des Modules");

        String[] colors = {
                "#FF6B6B", "#4ECDC4", "#45B7D1", "#FFA07A", "#98D8C8",
                "#F7DC6F", "#BB8FCE", "#85C1E2", "#F8B739", "#52B788",
                "#E63946", "#A8DADC", "#457B9D", "#F1FAEE", "#E07A5F"
        };

        Random random = new Random(42);

        for (int i = 0; i < modules.size(); i++) {
            ModuleIdentifier.Module module = modules.get(i);
            String color = colors[i % colors.length];

            for (String className : module.getClasses()) {
                if (graph.getNode(className) == null) {
                    Node node = graph.addNode(className);
                    node.setAttribute("ui.label", className);
                    node.setAttribute("ui.style", "fill-color: " + color + ";");
                    node.setAttribute("module", i);
                }
            }
        }

        for (int i = 0; i < modules.size(); i++) {
            ModuleIdentifier.Module module = modules.get(i);
            List<String> classList = new java.util.ArrayList<>(module.getClasses());

            for (int j = 0; j < classList.size(); j++) {
                for (int k = j + 1; k < classList.size(); k++) {
                    String classA = classList.get(j);
                    String classB = classList.get(k);
                    String edgeId = classA + "-" + classB;

                    if (graph.getEdge(edgeId) == null) {
                        graph.addEdge(edgeId, classA, classB, false);
                    }
                }
            }
        }

        graph.setAttribute("ui.stylesheet",
                "node { " +
                        "size: 35px; " +
                        "text-size: 14px; " +
                        "text-alignment: under; " +
                        "stroke-mode: plain; " +
                        "stroke-color: #333; " +
                        "stroke-width: 2px; " +
                        "} " +
                        "edge { " +
                        "fill-color: #999; " +
                        "size: 2px; " +
                        "}");

        graph.setAttribute("ui.quality");
        graph.setAttribute("ui.antialias");

        graph.display();
    }
}