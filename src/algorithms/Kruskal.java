package algorithms;

import graph.Edge;
import graph.Graph;
import java.util.ArrayList;
import java.util.List;

/**
 * Algorithme de Kruskal avec {@link FastUnionFind}.
 *
 * <p>===== CLASSE À COMPLÉTER PAR LES ÉTUDIANTS =====</p>
 */
public final class Kruskal {

    private Kruskal() {
    }

    /**
     * Calcule un arbre couvrant minimal du graphe avec l'algorithme de Kruskal.
     *
     * <p>Contraintes :</p>
     * <ul>
     *   <li>trier les arêtes par poids croissant et utiliser {@link FastUnionFind} ;</li>
     *   <li>{@code graph.getEdges()} est non modifiable : trier une <b>copie</b>
     *       ({@code new ArrayList<>(graph.getEdges())}) ;</li>
     *   <li>s'arrêter dès que {@code V - 1} arêtes ont été sélectionnées ;</li>
     *   <li>retourner exactement {@code V - 1} arêtes si le graphe est connexe ;</li>
     *   <li>sinon, lever une {@link IllegalArgumentException} avec un message clair.</li>
     * </ul>
     *
     * @param graph graphe non orienté et pondéré
     * @return les arêtes de l'arbre couvrant minimal
     */
    public static List<Edge> computeMST(Graph graph) {
        // DONE : implanter l'algorithme de Kruskal.
        int v = graph.getVertexCount();

        //   1. copier et trier les arêtes par poids croissant ;
        List<Edge> arretes = new ArrayList<>(graph.getEdges());
        arretes.sort((a, b) -> a.getWeight() - b.getWeight());

        //   2. créer un FastUnionFind sur les sommets ;
        FastUnionFind fuf = new FastUnionFind(v);

        //   3. pour chaque arête : si ses extrémités sont dans deux composantes distinctes,
        //      la retenir et fusionner les composantes ;
        List<Edge> mst = new ArrayList<>();
        for(int i = 0; i < arretes.size(); i++){
            if (mst.size() == v - 1) break;
            Edge a = arretes.get(i);
            if(!fuf.connected(a.getSource(), a.getDestination())){
                mst.add(a);
                fuf.union(a.getSource(), a.getDestination());
            }
        }
        //   4. arrêter à V - 1 arêtes ; signaler clairement un graphe non connexe.
        if (v > 0 && mst.size() < v - 1) {
            int composantes = v - mst.size();          // chaque arête retenue fusionne 2 composantes
            throw new IllegalArgumentException(
                "Graphe non connexe : aucun arbre couvrant n'existe ("
                + mst.size() + " arêtes retenues sur " + (v - 1)
                + " nécessaires, " + composantes + " composantes connexes).");
        }
        return mst;
    }
}
