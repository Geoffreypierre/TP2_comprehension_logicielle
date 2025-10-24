package clustering;

import java.util.HashSet;
import java.util.Set;

public class Cluster {
    private Set<String> classes;
    private Cluster left;
    private Cluster right;

    public Cluster(String className) {
        this.classes = new HashSet<>();
        this.classes.add(className);
        this.left = null;
        this.right = null;
    }

    public Cluster(Cluster c1, Cluster c2) {
        this.classes = new HashSet<>();
        this.classes.addAll(c1.getClasses());
        this.classes.addAll(c2.getClasses());
        this.left = c1;
        this.right = c2;
    }

    public Set<String> getClasses() {
        return classes;
    }

    public Cluster getLeft() {
        return left;
    }

    public Cluster getRight() {
        return right;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    @Override
    public String toString() {
        if (isLeaf()) {
            return classes.iterator().next();
        }
        return "{" + left.toString() + ", " + right.toString() + "}";
    }
}