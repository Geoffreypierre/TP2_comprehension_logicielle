package clustering;

import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.ui.view.Viewer;

import java.util.HashMap;
import java.util.Map;

public class DendrogramVisualizer {

    private static int nodeIdCounter = 0;
    private static Map<Cluster, String> clusterToNodeId = new HashMap<>();

    public static void visualizeDendrogram(Cluster root) {
        System.setProperty("org.graphstream.ui", "swing");

        Graph graph = new SingleGraph("Dendrogramme");
        nodeIdCounter = 0;
        clusterToNodeId.clear();

        int leafCount = countLeaves(root);
        int maxDepth = calculateMaxDepth(root);

        buildGraph(graph, root, 0, 0, leafCount, maxDepth);

        graph.setAttribute("ui.stylesheet",
                "node { " +
                        "fill-color: lightblue; " +
                        "size: 25px; " +
                        "text-size: 10px; " +
                        "text-alignment: under; " +
                        "} " +
                        "node.leaf { " +
                        "fill-color: lightgreen; " +
                        "size: 30px; " +
                        "} " +
                        "node.internal { " +
                        "fill-color: orange; " +
                        "size: 20px; " +
                        "shape: box; " +
                        "} " +
                        "edge { " +
                        "fill-color: #555; " +
                        "size: 2px; " +
                        "}");

        Viewer viewer = graph.display();
        viewer.disableAutoLayout();
    }

    private static int countLeaves(Cluster cluster) {
        if (cluster.isLeaf()) {
            return 1;
        }
        return countLeaves(cluster.getLeft()) + countLeaves(cluster.getRight());
    }

    private static int calculateMaxDepth(Cluster cluster) {
        if (cluster.isLeaf()) {
            return 0;
        }
        return 1 + Math.max(calculateMaxDepth(cluster.getLeft()),
                calculateMaxDepth(cluster.getRight()));
    }

    private static NodeInfo buildGraph(Graph graph, Cluster cluster, int depth,
                                       double leftPos, double rightPos, int maxDepth) {
        String nodeId = "node_" + nodeIdCounter++;
        clusterToNodeId.put(cluster, nodeId);

        Node node = graph.addNode(nodeId);

        if (cluster.isLeaf()) {
            String className = cluster.getClasses().iterator().next();
            String shortName = getShortClassName(className);
            node.setAttribute("ui.label", shortName);
            node.setAttribute("ui.class", "leaf");

            double xPos = leftPos + (rightPos - leftPos) / 2.0;

            node.setAttribute("xyz", xPos, 0, 0);

            return new NodeInfo(nodeId, xPos, 0);
        } else {
            node.setAttribute("ui.label", "");
            node.setAttribute("ui.class", "internal");

            int leftLeaves = countLeaves(cluster.getLeft());
            int rightLeaves = countLeaves(cluster.getRight());
            int totalLeaves = leftLeaves + rightLeaves;

            double mid = leftPos + ((rightPos - leftPos) * leftLeaves / totalLeaves);

            NodeInfo leftInfo = buildGraph(graph, cluster.getLeft(), depth + 1,
                    leftPos, mid, maxDepth);
            NodeInfo rightInfo = buildGraph(graph, cluster.getRight(), depth + 1,
                    mid, rightPos, maxDepth);

            double xPos = (leftInfo.x + rightInfo.x) / 2.0;

            double yPos = maxDepth - depth;

            node.setAttribute("xyz", xPos, yPos, 0);

            graph.addEdge(nodeId + "-" + leftInfo.id, nodeId, leftInfo.id);
            graph.addEdge(nodeId + "-" + rightInfo.id, nodeId, rightInfo.id);

            return new NodeInfo(nodeId, xPos, yPos);
        }
    }

    private static String getShortClassName(String fullClassName) {
        if (fullClassName.contains(".")) {
            String[] parts = fullClassName.split("\\.");
            return parts[parts.length - 1];
        }
        return fullClassName;
    }

    private static class NodeInfo {
        String id;
        double x;
        double y;

        NodeInfo(String id, double x, double y) {
            this.id = id;
            this.x = x;
            this.y = y;
        }
    }
}