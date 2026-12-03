package maze;

import algorithms.Kruskal;
import algorithms.MazeDFS;
import graph.Edge;
import graph.Graph;
import graph.GridGraphFactory;
import java.util.List;
import java.util.Random;

/**
 * BONUS — génération d'un labyrinthe selon un niveau de difficulté.
 *
 * <p>===== CLASSE À COMPLÉTER PAR LES ÉTUDIANTS (bonus seulement) =====</p>
 *
 * <p>Cette classe n'est jamais appelée par le banc d'essai obligatoire ({@code Main}).
 * Pour la tester séparément, utilisez {@code BonusMain}.</p>
 */
public final class MazeDifficultyGenerator {

    /** Nombre maximal de labyrinthes candidats à essayer (garantit que la méthode termine). */
    public static final int MAX_ATTEMPTS = 50;

    /** Tortuosité maximale (exclue) d'un labyrinthe facile. */
    public static final double EASY_MAX = 1.6;

    /** Tortuosité maximale (exclue) d'un labyrinthe moyen. */
    public static final double MEDIUM_MAX = 2.6;


    /**
     * Génère un labyrinthe (parfait) correspondant au niveau de difficulté demandé.
     *
     * <p>Exigences :</p>
     * <ul>
     *   <li>choisir et <b>justifier dans votre rapport</b> vos propres métriques de difficulté
     *       (longueur du chemin entrée-sortie, nombre d'impasses, changements de direction, etc.) ;</li>
     *   <li>réutiliser {@code Prim}, {@code Kruskal} et {@code MazeDFS} au lieu de les réécrire ;</li>
     *   <li>essayer au plus {@link #MAX_ATTEMPTS} candidats (par exemple en variant la graine
     *       ou en regénérant les poids avec {@code GridGraphFactory.generate(graph.getRows(), graph.getCols(), nouvelleGraine)}) ;</li>
     *   <li>si le niveau demandé n'est pas atteint après {@link #MAX_ATTEMPTS} tentatives, adopter un
     *       comportement documenté ci-dessous (retourner le meilleur candidat, ou lever une exception).</li>
     * </ul>
     *
     * <p>Convention de la classe {@code Maze} : l'entrée est la cellule 0 (en haut à gauche) et la sortie
     * est la dernière cellule (en bas à droite), voir {@code Maze.getEntrance()} et {@code Maze.getExit()}.</p>
     *
     * <p>Les dimensions de la grille sont accessibles par {@code graph.getRows()} et
     * {@code graph.getCols()} ; on convertit une liste d'arêtes en labyrinthe avec
     * {@code Maze.fromEdges(rows, cols, edges)}.</p>
     *
     * <p>DONE : documenter ici le comportement choisi lorsque le niveau n'est pas atteignable:
     * le meilleur candidat est retournée.</p>
     *
     * @param graph      graphe de grille connexe (construit par {@code GridGraphFactory})
     * @param difficulty niveau demandé
     * @param seed       graine (le résultat doit être reproductible)
     * @return un labyrinthe parfait
     */
    public static Maze generate(Graph graph, Difficulty difficulty, long seed) {
        if (graph == null || difficulty == null) {
            throw new IllegalArgumentException("Le graphe et la difficulté ne doivent pas être null.");
        }
        if (!graph.isGrid()) {
            throw new IllegalArgumentException("Le graphe doit provenir d'une grille (GridGraphFactory).");
        }
        int rows = graph.getRows();
        int cols = graph.getCols();
        Random random = new Random(seed);

        Maze best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        boolean firstMst = true;

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            long attemptSeed = random.nextLong();
            List<Edge> tree;
            if (useDfs(difficulty, attempt)) {
                tree = MazeDFS.generate(graph, attemptSeed);
            } else if (firstMst) {
                tree = Kruskal.computeMST(graph);
                firstMst = false;
            } else {
                tree = Kruskal.computeMST(GridGraphFactory.generate(rows, cols, attemptSeed));
            }

            Maze candidate = Maze.fromEdges(rows, cols, tree);
            double distance = distanceToLevel(tortuosity(candidate), difficulty);
            if (distance == 0.0) {
                return candidate;
            }
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    public static Difficulty classify(Maze maze) {
        double t = tortuosity(maze);
        if (t < EASY_MAX) {
            return Difficulty.EASY;
        }
        if (t < MEDIUM_MAX) {
            return Difficulty.MEDIUM;
        }
        return Difficulty.HARD;
    }


    static double tortuosity(Maze maze) {
        int min = minPathLength(maze);
        if (min == 0) {
            return 1.0;
        }
        return (solutionPath(maze).length - 1) / (double) min;
    }

    private static int minPathLength(Maze maze) {
        return (maze.getRows() - 1) + (maze.getCols() - 1);
    }


    static int[] solutionPath(Maze maze) {
        int rows = maze.getRows();
        int cols = maze.getCols();
        int n = rows * cols;
        int[] parent = new int[n];
        java.util.Arrays.fill(parent, -1);
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        int start = maze.getEntrance();
        parent[start] = start;
        queue[tail++] = start;
        while (head < tail) {
            int cell = queue[head++];
            int r = cell / cols;
            int c = cell % cols;
            int[] neighbors = {
                c + 1 < cols ? cell + 1 : -1,
                c > 0 ? cell - 1 : -1,
                r + 1 < rows ? cell + cols : -1,
                r > 0 ? cell - cols : -1
            };
            for (int next : neighbors) {
                if (next >= 0 && parent[next] == -1 && maze.isPassageOpen(cell, next)) {
                    parent[next] = cell;
                    queue[tail++] = next;
                }
            }
        }
        int exit = maze.getExit();
        if (parent[exit] == -1) {
            throw new IllegalStateException("La sortie n'est pas accessible depuis l'entrée.");
        }
        int length = 1;
        for (int cell = exit; cell != start; cell = parent[cell]) {
            length++;
        }
        int[] path = new int[length];
        int cell = exit;
        for (int i = length - 1; i >= 0; i--) {
            path[i] = cell;
            cell = parent[cell];
        }
        return path;
    }

    

    // EASY : toujours Kruskal ; HARD : toujours DFS ; MEDIUM : alternance (pair = Kruskal).
    private static boolean useDfs(Difficulty difficulty, int attempt) {
        switch (difficulty) {
            case EASY:
                return false;
            case HARD:
                return true;
            default:
                return attempt % 2 == 1;
        }
    }

    // 0 si la tortuosité est dans l'intervalle du niveau, sinon l'écart à cet intervalle.
    private static double distanceToLevel(double t, Difficulty difficulty) {
        double low;
        double high;
        switch (difficulty) {
            case EASY:
                low = 0.0;
                high = EASY_MAX;
                break;
            case MEDIUM:
                low = EASY_MAX;
                high = MEDIUM_MAX;
                break;
            default:
                low = MEDIUM_MAX;
                high = Double.POSITIVE_INFINITY;
                break;
        }
        if (t < low) {
            return low - t;
        }
        if (t >= high) {
            return t - high + 1e-9;
        }
        return 0.0;
    }
}
