import java.util.ArrayList;
import java.util.HashMap;

public class Dijkstra {
    static final int INF = Integer.MAX_VALUE;

    Graph graph;
    int source;
    int[] distance;
    int[] previous;
    boolean[] visited;
    ArrayList<Integer> order = new ArrayList<Integer>();
    int selections = 0;
    int checks = 0;
    int updates = 0;

    Dijkstra(Graph graph, int source, boolean show) {
        this.graph = graph;
        this.source = source;
        int townCount = graph.townCount;
        distance = new int[townCount];
        previous = new int[townCount];
        visited = new boolean[townCount];
        for (int town = 0; town < townCount; town++) {
            distance[town] = INF;
            previous[town] = -1;
        }
        distance[source] = 0;

        if (show) {
            System.out.println("Start: dist = INF and prev = NIL for every town, dist[" + graph.codes[source] + "] = 0");
            printTable(-1);
        }

        for (int iteration = 1; iteration <= townCount; iteration++) {
            int current = -1;
            for (int town = 0; town < townCount; town++) {
                if (visited[town]) continue;
                selections++;
                if (current == -1 || distance[town] < distance[current]) current = town;
            }
            visited[current] = true;
            order.add(current);

            if (show) {
                System.out.println();
                System.out.println("Iteration " + iteration + ": pick " + graph.codes[current] + " (" + graph.names[current] + "), dist = " + text(distance[current]));
            }
            if (distance[current] == INF) {
                if (show) System.out.println("\tdist is INF, the remaining towns cannot be reached");
                break;
            }

            boolean anyChecked = false;
            for (int[] edge : graph.edges) {
                if (edge[Graph.FROM_TOWN] != current && edge[Graph.TO_TOWN] != current) continue;
                int neighbour = edge[Graph.FROM_TOWN] == current ? edge[Graph.TO_TOWN] : edge[Graph.FROM_TOWN];
                if (visited[neighbour]) {
                    if (show) System.out.println("\tneighbour " + graph.codes[neighbour] + ": already visited, skip");
                    continue;
                }
                anyChecked = true;
                checks++;
                int newDistance = distance[current] + edge[Graph.ROAD_KM];
                boolean better = newDistance < distance[neighbour];
                if (show) {
                    String line = "\tcheck " + graph.codes[neighbour] + ": " + distance[current] + " + " + edge[Graph.ROAD_KM] + " = " + newDistance + " < " + text(distance[neighbour]) + " ? ";
                    if (better) {
                        line += "YES, dist[" + graph.codes[neighbour] + "] = " + newDistance + ", prev[" + graph.codes[neighbour] + "] = " + graph.codes[current];
                    } else {
                        line += "NO, no change";
                    }
                    System.out.println(line);
                }
                if (better) {
                    distance[neighbour] = newDistance;
                    previous[neighbour] = current;
                    updates++;
                }
            }
            if (show) {
                if (!anyChecked) System.out.println("\t(no unvisited neighbours to check)");
                printTable(current);
            }
        }
    }

    static String text(int value) {
        if (value == INF) return "INF";
        return "" + value;
    }

    void printTable(int justVisited) {
        int[] stops = {1, 2, 2, 2};
        System.out.println(Display.row(stops, "", "Node", "dist", "prev", "status"));
        for (int town = 0; town < graph.townCount; town++) {
            String status = "in Q";
            if (visited[town]) status = (town == justVisited) ? "VISITED*" : "visited";
            String previousCode = (previous[town] == -1) ? "NIL" : graph.codes[previous[town]];
            System.out.println(Display.row(stops, "", graph.codes[town], text(distance[town]), previousCode, status));
        }
    }

    ArrayList<Integer> path(int target) {
        ArrayList<Integer> route = new ArrayList<Integer>();
        for (int town = target; town != -1; town = previous[town]) route.add(0, town);
        if (route.get(0) != source) return null;
        return route;
    }

    String describe(ArrayList<Integer> route) {
        String text = graph.codes[route.get(0)];
        int total = 0;
        for (int position = 1; position < route.size(); position++) {
            int roadKm = graph.weight(route.get(position - 1), route.get(position));
            total += roadKm;
            text += " -(" + roadKm + ")-> " + graph.codes[route.get(position)];
        }
        return text + " = " + total;
    }

    HashMap<String, Integer> treeEdges() {
        HashMap<String, Integer> directions = new HashMap<String, Integer>();
        for (int town = 0; town < graph.townCount; town++) {
            if (previous[town] != -1) directions.put(graph.key(town, previous[town]), previous[town]);
        }
        return directions;
    }
}