import java.util.ArrayList;
import java.util.HashMap;

public class Display {
    static final int TAB_WIDTH = 4;

    static String row(int[] stops, String... cells) {
        String line = "";
        int column = 0;
        int target = 0;
        for (int cell = 0; cell < cells.length; cell++) {
            line += cells[cell];
            column += cells[cell].length();
            if (cell == cells.length - 1) break;
            target += stops[cell] * TAB_WIDTH;
            do {
                line += "\t";
                column = (column / TAB_WIDTH + 1) * TAB_WIDTH;
            } while (column < target);
        }
        return line;
    }

    static String place(String... cells) {
        String line = "";
        int column = 0;
        for (int cell = 0; cell < cells.length; cell++) {
            if (cells[cell].length() == 0) continue;
            int target = cell * 8;
            while (column < target) {
                line += "\t";
                column = (column / TAB_WIDTH + 1) * TAB_WIDTH;
            }
            line += cells[cell];
            column += cells[cell].length();
        }
        return line;
    }

    static String join(Graph graph, ArrayList<Integer> list, String separator) {
        String text = "";
        for (int position = 0; position < list.size(); position++) {
            if (position > 0) text += separator;
            text += graph.codes[list.get(position)];
        }
        return text;
    }

    static void edges(Graph graph) {
        System.out.println("Edges (" + graph.edges.length + " roads, " + graph.townCount + " nodes):");
        for (int[] edge : graph.edges) {
            System.out.println("\t" + graph.codes[edge[Graph.FROM_TOWN]] + " -> " + graph.codes[edge[Graph.TO_TOWN]] + " = " + edge[Graph.ROAD_KM]);
        }
    }

    static void adjacencyList(Graph graph) {
        int[] stops = {1, 2, 4};
        System.out.println("Adjacency list:");
        System.out.println(row(stops, "", "Node", "Name", "Neighbours (km)"));
        for (int town = 0; town < graph.townCount; town++) {
            String neighbours = "";
            for (int[] edge : graph.edges) {
                if (edge[Graph.FROM_TOWN] != town && edge[Graph.TO_TOWN] != town) continue;
                int other = edge[Graph.FROM_TOWN] == town ? edge[Graph.TO_TOWN] : edge[Graph.FROM_TOWN];
                if (neighbours.length() > 0) neighbours += ", ";
                neighbours += graph.codes[other] + " = " + edge[Graph.ROAD_KM];
            }
            System.out.println(row(stops, "", graph.codes[town], graph.names[town], neighbours));
        }
    }

    static void matrix(Graph graph) {
        System.out.println("Adjacency matrix (km, . = no direct road):");
        String header = "      ";
        for (int town = 0; town < graph.townCount; town++) header += String.format("%4s", graph.codes[town]);
        System.out.println(header);
        for (int rowTown = 0; rowTown < graph.townCount; rowTown++) {
            String line = String.format("  %-4s", graph.codes[rowTown]);
            for (int columnTown = 0; columnTown < graph.townCount; columnTown++) {
                String cell = ".";
                if (rowTown == columnTown) cell = "0";
                else if (graph.weight(rowTown, columnTown) > 0) cell = "" + graph.weight(rowTown, columnTown);
                line += String.format("%4s", cell);
            }
            System.out.println(line);
        }
    }

    static String across(Graph graph, int left, int right, HashMap<String, Integer> directions) {
        String roadKm = String.format("%2d", graph.weight(left, right));
        Integer origin = directions.get(graph.key(left, right));
        if (origin == null) return "<-" + roadKm + "->";
        if (origin == left) return "--" + roadKm + "->";
        return "<-" + roadKm + "--";
    }

    static char top(Graph graph, int upper, int lower, HashMap<String, Integer> directions) {
        Integer origin = directions.get(graph.key(upper, lower));
        if (origin != null && origin == upper) return '|';
        return '^';
    }

    static char bottom(Graph graph, int upper, int lower, HashMap<String, Integer> directions) {
        Integer origin = directions.get(graph.key(upper, lower));
        if (origin != null && origin == lower) return '|';
        return 'v';
    }

    static void map(Graph graph, HashMap<String, Integer> directions, String caption) {
        System.out.println(caption);
        int santaFe = graph.index("Sf");
        int aritao = graph.index("Ar");
        int dupax = graph.index("Du");
        int bambang = graph.index("Bm");
        int kasibu = graph.index("Ks");
        int kayapa = graph.index("Ka");
        int ambaguio = graph.index("Am");
        int bayombong = graph.index("By");
        int solano = graph.index("So");

        System.out.println(place("", "", graph.codes[kayapa] + across(graph, kayapa, ambaguio, directions),
                graph.codes[ambaguio] + across(graph, ambaguio, bayombong, directions),
                graph.codes[bayombong] + across(graph, bayombong, solano, directions), graph.codes[solano]));
        System.out.println(place("", "", "" + top(graph, kayapa, aritao, directions), "",
                "" + top(graph, bayombong, bambang, directions), "" + top(graph, solano, kasibu, directions)));
        System.out.println(place("", "", "|", "", "|", "|"));
        System.out.println(place("", "", String.format("%-2d", graph.weight(kayapa, aritao)), "",
                String.format("%-2d", graph.weight(bayombong, bambang)), String.format("%-2d", graph.weight(solano, kasibu))));
        System.out.println(place("", "", "|", "", "|", "|"));
        System.out.println(place("", "", "" + bottom(graph, kayapa, aritao, directions), "",
                "" + bottom(graph, bayombong, bambang, directions), "" + bottom(graph, solano, kasibu, directions)));
        System.out.println(place("", graph.codes[santaFe] + across(graph, santaFe, aritao, directions),
                graph.codes[aritao] + across(graph, aritao, dupax, directions),
                graph.codes[dupax] + across(graph, dupax, bambang, directions),
                graph.codes[bambang] + across(graph, bambang, kasibu, directions), graph.codes[kasibu]));

        String towns = "Towns: ";
        for (int town = 0; town < graph.townCount; town++) towns += graph.codes[town] + " = " + graph.names[town] + ", ";
        System.out.println(towns.substring(0, towns.length() - 2));
    }
}