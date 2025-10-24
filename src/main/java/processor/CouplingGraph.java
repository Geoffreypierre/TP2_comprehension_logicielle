package processor;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;

import java.util.Map;

public class CouplingGraph {

    public static void visualizeCouplingGraph(Map<String, Map<String, Double>> couplingMatrix) {
        System.setProperty("org.graphstream.ui", "swing");

        Graph graph = new SingleGraph("Graphe de couplage");

        for (Map.Entry<String, Map<String, Double>> entry : couplingMatrix.entrySet()) {
            String classA = entry.getKey();

            if (graph.getNode(classA) == null) {
                graph.addNode(classA).setAttribute("ui.label", classA);
            }

            for (Map.Entry<String, Double> coupling : entry.getValue().entrySet()) {
                String classB = coupling.getKey();
                double weight = coupling.getValue();

                if (graph.getNode(classB) == null) {
                    graph.addNode(classB).setAttribute("ui.label", classB);
                }

                String edgeId = classA + "-" + classB;
                String reverseEdgeId = classB + "-" + classA;

                if (graph.getEdge(edgeId) == null && graph.getEdge(reverseEdgeId) == null) {
                    var edge = graph.addEdge(edgeId, classA, classB, false);
                    edge.setAttribute("ui.label", String.format("%.4f", weight));
                    edge.setAttribute("weight", weight);
                }
            }
        }

        graph.setAttribute("ui.stylesheet",
                "node { " +
                        "fill-color: lightgreen; " +
                        "size: 30px; " +
                        "text-size: 14px; " +
                        "text-alignment: under; " +
                        "} " +
                        "edge { " +
                        "fill-color: #555; " +
                        "text-size: 12px; " +
                        "text-background-mode: rounded-box; " +
                        "text-background-color: white; " +
                        "text-padding: 2px; " +
                        "}");

        graph.display();
    }
}