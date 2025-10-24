import cli.CLILauncher;

public class MainCLI {

    private static String projectPath = "";

    public static void main(String[] args) {
        parseArguments(args);
        validateArguments();
        launchApplication();
    }

    private static void parseArguments(String[] args) {
        if (args.length == 0) {
            System.err.println("Erreur : aucun argument fourni.");
            System.err.println("Utilisation : java -jar app.jar --path=/chemin/vers/projet");
            System.exit(1);
        }

        if (args.length == 1 && !args[0].startsWith("--")) {
            projectPath = args[0];
            System.out.println("Chemin du projet défini : " + projectPath);
            return;
        }

        for (String arg : args) {
            if (arg.startsWith("--path=")) {
                projectPath = arg.substring("--path=".length());
                System.out.println("Chemin du projet défini : " + projectPath);
            } else {
                System.out.println("Argument inconnu ignoré : " + arg);
            }
        }
    }

    private static void validateArguments() {
        if (projectPath.isEmpty()) {
            throw new IllegalArgumentException("Le chemin du projet doit être spécifié avec --path= ou comme premier argument.");
        }
    }

    private static void launchApplication() {
        System.out.println("Lancement en mode CLI...");
        new CLILauncher(projectPath);
    }
}
