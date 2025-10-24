# 🧩 Analyseur de Couplage et Clustering  
*Par Pierre Geoffrey & Douhane Nadim — 24 octobre 2025*  

## 📘 Description  
Cet outil permet d’analyser la structure d’un projet Java afin de **mesurer le couplage entre classes**, de **visualiser les relations d’appels**, et de **regrouper automatiquement les classes en modules cohérents** grâce à un **clustering hiérarchique ascendant**.  

Il repose sur :  
- **Spoon** → pour l’analyse du code source et la construction de l’AST,  
- **GraphStream** → pour la visualisation graphique interactive.  

---

## ⚙️ Architecture générale  

| Package | Rôle principal |
|----------|----------------|
| **main** | Point d’entrée `MainCLI` |
| **cli** | Interface en ligne de commande (CLI) |
| **visitor** | Parcours de l’AST Spoon et construction du graphe d’appels |
| **processor** | Calcul des métriques de couplage entre classes |
| **clustering** | Clustering hiérarchique et identification automatique de modules |

---

## 🧠 Fonctionnement global  

1. **Analyse du code source**  
   - Spoon construit l’arbre syntaxique abstrait (AST) du projet.  
   - `MethodInvocationVisitor` détecte les appels entre méthodes et classes.  

2. **Construction du graphe d’appels**  
   - Chaque relation *appelant → appelé* est enregistrée dans `CallGraph`.  

3. **Analyse du couplage**  
   - `CouplingAnalyzer` calcule le couplage entre classes :  
     \[
     Couplage(A,B) = \frac{Relations(A,B) + Relations(B,A)}{TotalRelations}
     \]
   - Génère une **matrice de couplage**.  

4. **Clustering hiérarchique**  
   - `ClusteringHierarchique` fusionne les classes selon leur couplage moyen (Average Linkage).  
   - Produit un **dendrogramme** illustrant la hiérarchie des relations.  

5. **Identification de modules**  
   - `ModuleIdentifier` découpe le dendrogramme selon un seuil de couplage (`CP`).  
   - Chaque sous-cluster au-dessus du seuil est considéré comme un **module cohérent**.  

6. **Visualisation**  
   - Graphe d’appels, dendrogramme et modules visualisables via GraphStream.  

---

## 💻 Utilisation de la CLI  

| Commande | Description |
|-----------|--------------|
| `getCouplage` | Calcule le couplage entre deux classes |
| `matriceCouplage` | Affiche la matrice complète de couplage |
| `grapheCouplage` | Visualise le graphe d’appels interactif |
| `dendrogramme` | Affiche le dendrogramme (texte ou graphique) |
| `identifierModules` | Identifie les modules selon un seuil CP |
| `grapheModules` | Visualise les modules sous forme de graphe coloré |
| `quit / exit` | Quitte l’application |

---

## 🏎️ Optimisations  

- **HashSet / HashMap** pour des accès rapides et sans doublons.  
- **Cache des couplages** pour éviter les recalculs inutiles.  
- **Parcours en largeur (BFS)** pour une découpe équilibrée des modules.  

---

## 🧰 Installation et exécution  

### 🔧 Prérequis  
- **Java 17+**  
- **Maven 3.6+**  
- Compatible **Windows / Linux / macOS**  
- **GraphStream** requis pour la visualisation graphique  

### 🚀 Compilation et lancement  

```bash
# Compilation
mvn clean compile

# Exécution avec Maven
mvn exec:java -Dexec.mainClass=MainCLI \
  -Dexec.args="--path=/chemin/vers/projet"
