public class Graph {
    static final int FROM_TOWN = 0;
    static final int TO_TOWN = 1;
    static final int ROAD_KM = 2;

    String title;
    String[] codes;
    String[] names;
    int[][] edges;
    int townCount;

    Graph(String title, String[] codes, String[] names, String[][] roads) {
        this.title = title;
        this.codes = codes;
        this.names = names;
        townCount = codes.length;
        edges = new int[roads.length][3];
        for (int road = 0; road < roads.length; road++) {
            edges[road][FROM_TOWN] = index(roads[road][0]);
            edges[road][TO_TOWN] = index(roads[road][1]);
            edges[road][ROAD_KM] = Integer.parseInt(roads[road][2]);
        }
    }

    int index(String code) {
        for (int town = 0; town < codes.length; town++) {
            if (codes[town].equalsIgnoreCase(code)) return town;
        }
        return -1;
    }

    int weight(int firstTown, int secondTown) {
        for (int[] edge : edges) {
            if ((edge[FROM_TOWN] == firstTown && edge[TO_TOWN] == secondTown) || (edge[FROM_TOWN] == secondTown && edge[TO_TOWN] == firstTown)) {
                return edge[ROAD_KM];
            }
        }
        return 0;
    }

    String key(int firstTown, int secondTown) {
        return Math.min(firstTown, secondTown) + "-" + Math.max(firstTown, secondTown);
    }

    static Graph nuevaVizcaya() {
        String[] codes = {"Sf", "Ar", "Ka", "Am", "Du", "Bm", "By", "So", "Ks"};
        String[] names = {"Santa Fe", "Aritao", "Kayapa", "Ambaguio", "Dupax del Sur",
                "Bambang", "Bayombong", "Solano", "Kasibu"};
        String[][] roads = {
                {"Sf", "Ar", "20"}, {"Ar", "Ka", "25"}, {"Ar", "Du", "15"}, {"Ka", "Am", "30"},
                {"Am", "By", "12"}, {"By", "So", "9"}, {"By", "Bm", "14"}, {"So", "Ks", "30"},
                {"Ks", "Bm", "28"}, {"Bm", "Du", "12"}
        };
        return new Graph("Nueva Vizcaya road network (km)", codes, names, roads);
    }

    static Graph toy() {
        String[] codes = {"A", "B", "C", "D", "E", "F"};
        String[] names = {"Node A", "Node B", "Node C", "Node D", "Node E", "Node F"};
        String[][] roads = {
                {"A", "B", "4"}, {"A", "C", "2"}, {"B", "C", "1"}, {"B", "D", "5"}, {"C", "D", "8"},
                {"C", "E", "10"}, {"D", "E", "2"}, {"D", "F", "6"}, {"E", "F", "3"}
        };
        return new Graph("Toy example from the midterm report", codes, names, roads);
    }
}