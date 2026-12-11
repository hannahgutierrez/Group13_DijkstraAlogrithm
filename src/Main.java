import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Main {
    static Scanner scanner = new Scanner(System.in);
    static String[] chainCodes = {"Sf", "Ar", "Ka", "Am", "By", "So", "Ks", "Bm", "Du"};

    public static void main(String[] args) {
        Graph nuevaVizcaya = Graph.nuevaVizcaya();
        if (args.length > 0 && args[0].equals("--all")) {
            runAll(nuevaVizcaya);
            return;
        }
        while (true) {
            menu();
            String choice = ask("Choose an option: ");
            if (choice == null) break;
            choice = choice.trim();
            if (choice.equals("2"))
                showGraph(nuevaVizcaya);
            else if (choice.equals("1"))
                toyDemo();
            else if (choice.equals("0")) {
                System.out.println("Goodbye!");
                break;
            } else System.out.println("Please enter a number from the menu.");
            if (ask("\nPress Enter to return to the menu...") == null) break;
        }
    }

    static String ask(String prompt) {
        System.out.print(prompt);
        if (scanner.hasNextLine()) return scanner.nextLine();
        return null;
    }

    static void menu() {
        System.out.println();
        System.out.println("MENU");
        System.out.println("\t1. Toy example");
        System.out.println("\t2. Tour of Nueva Vizcaya");
        System.out.println("\t3. Exit");
    }

    static int pickTown(Graph graph, String prompt, String defaultCode) {
        while (true) {
            String answer = ask(prompt);
            if (answer == null || answer.trim().equals("")) return graph.index(defaultCode);
            int town = graph.index(answer.trim());
            if (town != -1) return town;
            System.out.println("Unknown code, use one of: " + String.join(" ", graph.codes));
        }
    }

    static void showGraph(Graph graph) {
        System.out.println("\n\nTHE GRAPH: " + graph.title);
        System.out.println("G = (V, E, w), |V| = " + graph.townCount + ", |E| = " + graph.edges.length + ", roads are two-way, weights in km");
        System.out.println();
        if (graph.townCount == 9) {
            Display.map(graph, new HashMap<String, Integer>(), "Map (<-> means a two-way road):");
            System.out.println();
        }
        Display.edges(graph);
        System.out.println();
        Display.adjacencyList(graph);
        System.out.println();
        Display.matrix(graph);
    }

    static void dijkstraDemo(Graph graph, int source) {
        System.out.println("\n2. DIJKSTRA STEP BY STEP (source = " + graph.codes[source] + ", " + graph.names[source] + ")");
        Dijkstra dijkstra = new Dijkstra(graph, source, true);

        int[] stops = {6, 2};
        System.out.println("\nOUTPUT: shortest distances and routes from " + graph.codes[source]);
        System.out.println(Display.row(stops, "Town", "km", "Route"));
        int[] sortedTowns = new int[graph.townCount];
        for (int town = 0; town < graph.townCount; town++) sortedTowns[town] = town;
        for (int pass = 0; pass < graph.townCount; pass++) {
            for (int position = 0; position < graph.townCount - 1 - pass; position++) {
                if (dijkstra.distance[sortedTowns[position]] > dijkstra.distance[sortedTowns[position + 1]]) {
                    int swap = sortedTowns[position];
                    sortedTowns[position] = sortedTowns[position + 1];
                    sortedTowns[position + 1] = swap;
                }
            }
        }
        for (int town : sortedTowns) {
            String label = graph.names[town] + " (" + graph.codes[town] + ")";
            ArrayList<Integer> path = dijkstra.path(town);
            String route = (path == null) ? "no path" : dijkstra.describe(path);
            System.out.println(Display.row(stops, label, Dijkstra.text(dijkstra.distance[town]), route));
        }

        System.out.println();
        System.out.println("Order in which towns were finalised: " + Display.join(graph, dijkstra.order, " -> "));
        System.out.println();
        if (graph.townCount == 9) {
            Display.map(graph, dijkstra.treeEdges(), "Shortest path tree from " + graph.codes[source] + " (arrows show the direction of travel, <-> = road not used):");
            System.out.println();
        }
        int townCount = graph.townCount;
        System.out.println("Minimum-selection steps: " + dijkstra.selections + " (n(n+1)/2 = " + townCount * (townCount + 1) / 2 + ")");
        System.out.println("Relaxation checks: " + dijkstra.checks + ", successful updates: " + dijkstra.updates);
    }

    static void pathQuery(Graph graph) {
        System.out.println("\n3. SHORTEST PATH BETWEEN TWO TOWNS");
        System.out.println("Towns: " + String.join(" ", graph.codes));
        int startTown = pickTown(graph, "From [Sf]: ", "Sf");
        int endTown = pickTown(graph, "To [Ks]: ", "Ks");
        Dijkstra dijkstra = new Dijkstra(graph, startTown, false);
        ArrayList<Integer> path = dijkstra.path(endTown);
        System.out.println();
        System.out.println("Shortest route " + graph.names[startTown] + " to " + graph.names[endTown] + ":");
        if (path == null) {
            System.out.println("\tno path");
            return;
        }
        System.out.println("\t" + dijkstra.describe(path) + " km");
        System.out.println();
        HashMap<String, Integer> directions = new HashMap<String, Integer>();
        for (int position = 1; position < path.size(); position++) {
            directions.put(graph.key(path.get(position - 1), path.get(position)), path.get(position - 1));
        }
        Display.map(graph, directions, "Route on the map:");
    }

    static void toyDemo() {
        Graph toy = Graph.toy();
        System.out.println("\nTOY EXAMPLE (midterm report), source = A");
        Display.edges(toy);
        System.out.println();
        Display.adjacencyList(toy);
        System.out.println();
        Display.matrix(toy);
        System.out.println();
        Dijkstra dijkstra = new Dijkstra(toy, 0, true);

        int[] stops = {2, 2};
        System.out.println("\nOUTPUT (toy example)");
        for (int town = 0; town < toy.townCount; town++) {
            System.out.println(Display.row(stops, "A to " + toy.codes[town], dijkstra.distance[town] + " km",
                    dijkstra.describe(dijkstra.path(town))));
        }
        boolean matches = dijkstra.distance[1] == 3 && dijkstra.distance[2] == 2 && dijkstra.distance[3] == 8
                && dijkstra.distance[4] == 10 && dijkstra.distance[5] == 13;
        System.out.println("Expected from the report: B = 3, C = 2, D = 8, E = 10, F = 13: " + (matches ? "MATCH" : "MISMATCH"));
    }

    static ArrayList<Integer> chain(Graph graph) {
        ArrayList<Integer> list = new ArrayList<Integer>();
        for (String code : chainCodes) list.add(graph.index(code));
        return list;
    }

    static void tourPlanner(Graph graph) {
        System.out.println("\n5. TOUR PLANNER: Dijkstra distances + Held-Karp ordering");
        System.out.println("A tour needs an order of visits, not only shortest paths. Steps:");
        System.out.println("\t(1) run Dijkstra from every town to get a distance table");
        System.out.println("\t(2) Held-Karp dynamic programming for the shortest route from Sf that visits all towns");
        System.out.println("\t(3) brute force over all 8! = 40320 orders to check the answer");
        System.out.println();
        Tour tour = new Tour(graph);
        tour.printDistances();

        int santaFe = graph.index("Sf");
        ArrayList<Integer> chain = chain(graph);
        int chainKm = tour.length(chain);
        Tour.Plan openPlan = tour.heldKarp(santaFe, false);
        tour.bruteForce(santaFe, chainKm);
        Tour.Plan closedPlan = tour.heldKarp(santaFe, true);

        int[] planStops = {4};
        System.out.println();
        System.out.println(Display.row(planStops, "Held-Karp:", Display.join(graph, openPlan.order, " -> ")
                + " = " + openPlan.totalKm + " km (" + openPlan.states + " DP states filled)"));
        System.out.println(Display.row(planStops, "Brute force:", Display.join(graph, tour.bruteOrder, " -> ")
                + " = " + tour.bruteBest + " km (" + tour.bruteCount + " orders checked)"));
        System.out.println("Same answer: " + (openPlan.totalKm == tour.bruteBest ? "YES" : "NO") + ", number of optimal orders = " + tour.bruteOptimal);
        System.out.println();
        Display.map(graph, tour.routeRoads(openPlan.order), "Best open route on the map (arrows show the direction of travel):");

        int[] legStops = {1, 2, 4, 2};
        System.out.println();
        System.out.println("Leg by leg:");
        int total = 0;
        for (int position = 1; position < openPlan.order.size(); position++) {
            int origin = openPlan.order.get(position - 1);
            int destination = openPlan.order.get(position);
            total += tour.distances[origin][destination];
            System.out.println(Display.row(legStops, "", "" + position, graph.codes[origin] + " -> " + graph.codes[destination],
                    tour.distances[origin][destination] + " km", "cumulative " + total + " km"));
        }

        double mean = (double) tour.bruteSum / tour.bruteCount;
        System.out.println();
        System.out.println("Comparison (CO2e assumes " + Tour.CO2_PER_KM + " kg per km for one vehicle, only an illustration):");
        System.out.println(Display.row(new int[] {2, 4}, "km", "CO2e (kg)", "Route"));
        comparisonRow(openPlan.totalKm, "Best open route (Held-Karp)");
        comparisonRow(chainKm, "Midterm chain (" + Display.join(graph, chain, "-") + ")");
        comparisonRow(mean, "Average of all 40320 orders");
        comparisonRow(tour.bruteWorst, "Worst order");
        System.out.println(String.format("Saving vs average order: %.1f km (%.1f%%), about %.1f kg CO2e",
                mean - openPlan.totalKm, 100 * (mean - openPlan.totalKm) / mean, (mean - openPlan.totalKm) * Tour.CO2_PER_KM));
        System.out.println(String.format("Saving vs midterm chain: %d km (%.1f%%)", chainKm - openPlan.totalKm, 100.0 * (chainKm - openPlan.totalKm) / chainKm));
        System.out.println("Orders at most as short as the midterm chain: " + tour.bruteAtMost + " of " + tour.bruteCount);

        int spanningTreeKm = spanningTreeWeight(graph);
        System.out.println();
        System.out.println(String.format("Lower bound (minimum spanning tree) = %d km, the best route is %.1f%% above it.",
                spanningTreeKm, 100.0 * (openPlan.totalKm - spanningTreeKm) / spanningTreeKm));
        System.out.println();
        System.out.println("Open vs closed tour:");
        System.out.println("\tBest open route ends at " + graph.codes[openPlan.order.get(openPlan.order.size() - 1)] + " (" + openPlan.totalKm + " km)");
        System.out.println("\tBest closed tour (back to Sf): " + Display.join(graph, closedPlan.order, " -> ") + " = " + closedPlan.totalKm + " km");
        int chainClosedKm = chainKm + tour.distances[graph.index("Du")][santaFe];
        String verdict = (chainClosedKm == closedPlan.totalKm) ? "also optimal for a round trip" : "not optimal for a round trip";
        System.out.println("\tMidterm chain as a round trip: " + chainClosedKm + " km, " + verdict);

        System.out.println();
        System.out.println("Best open route length by last town:");
        int[] endTowns = new int[graph.townCount - 1];
        int filled = 0;
        for (int town = 0; town < graph.townCount; town++) {
            if (town != santaFe) {
                endTowns[filled] = town;
                filled++;
            }
        }
        for (int pass = 0; pass < endTowns.length; pass++) {
            for (int position = 0; position < endTowns.length - 1 - pass; position++) {
                if (tour.bestByLastTown[endTowns[position]] > tour.bestByLastTown[endTowns[position + 1]]) {
                    int swap = endTowns[position];
                    endTowns[position] = endTowns[position + 1];
                    endTowns[position + 1] = swap;
                }
            }
        }
        String line = "\t";
        for (int position = 0; position < endTowns.length; position++) {
            if (position > 0) line += ", ";
            line += graph.codes[endTowns[position]] + " = " + tour.bestByLastTown[endTowns[position]];
        }
        System.out.println(line);
    }

    static void comparisonRow(double distanceKm, String label) {
        System.out.println(Display.row(new int[] {2, 4}, String.format("%.1f", distanceKm), String.format("%.1f", distanceKm * Tour.CO2_PER_KM), label));
    }

    static int spanningTreeWeight(Graph graph) {
        boolean[] inTree = new boolean[graph.townCount];
        inTree[0] = true;
        int total = 0;
        for (int added = 1; added < graph.townCount; added++) {
            int[] cheapest = null;
            for (int[] edge : graph.edges) {
                if (inTree[edge[Graph.FROM_TOWN]] == inTree[edge[Graph.TO_TOWN]]) continue;
                if (cheapest == null || edge[Graph.ROAD_KM] < cheapest[Graph.ROAD_KM]) cheapest = edge;
            }
            total += cheapest[Graph.ROAD_KM];
            inTree[cheapest[Graph.FROM_TOWN]] = true;
            inTree[cheapest[Graph.TO_TOWN]] = true;
        }
        return total;
    }

    static void itinerary(Graph graph) {
        System.out.println("\n6. FIVE-DAY ITINERARY (longest driving day made as short as possible)");
        Tour tour = new Tour(graph);
        Tour.Plan openPlan = tour.heldKarp(graph.index("Sf"), false);
        Tour.Days days = tour.splitDays(openPlan.order, 5);
        System.out.println("Visiting order: " + Display.join(graph, openPlan.order, " -> "));
        System.out.println("Ways to split 9 stops into 5 consecutive days: C(8,4) = 70, the DP picks the best one.");
        System.out.println();
        int[] columnStops = {2, 2};
        System.out.println(Display.row(columnStops, "Day", "km", "Stops"));
        int total = 0;
        for (int day = 0; day < days.groups.size(); day++) {
            String stops = "";
            for (int town : days.groups.get(day)) {
                if (stops.length() > 0) stops += ", ";
                stops += graph.names[town];
            }
            total += days.dayKm.get(day);
            System.out.println(Display.row(columnStops, "" + (day + 1), "" + days.dayKm.get(day), stops));
        }
        System.out.println();
        System.out.println("Total " + total + " km, longest day " + days.maxKm + " km. Day 1 starts at Santa Fe (Dalton Pass), the trip from Manila is not counted.");
        System.out.println("At each stop: a scenic or historical site, local food and local products (SDG 8.9 and 11.4).");
    }

    static int passed = 0;
    static int tests = 0;

    static void check(String name, boolean passedTest) {
        tests++;
        if (passedTest) passed++;
        System.out.println("\t[" + (passedTest ? "PASS" : "FAIL") + "] " + name);
    }

    static void selfTest(Graph graph) {
        System.out.println("\n7. SELF-TESTS");
        passed = 0;
        tests = 0;
        Graph toy = Graph.toy();
        Dijkstra toyResult = new Dijkstra(toy, 0, false);
        check("Toy example distances (B 3, C 2, D 8, E 10, F 13)",
                toyResult.distance[1] == 3 && toyResult.distance[2] == 2 && toyResult.distance[3] == 8
                        && toyResult.distance[4] == 10 && toyResult.distance[5] == 13);
        check("Toy path A to F is A -> C -> B -> D -> E -> F",
                Display.join(toy, toyResult.path(5), " -> ").equals("A -> C -> B -> D -> E -> F"));

        Dijkstra result = new Dijkstra(graph, 0, false);
        int[] expected = {0, 20, 45, 73, 35, 47, 61, 70, 75};
        boolean sameDistances = true;
        for (int town = 0; town < expected.length; town++) {
            if (result.distance[town] != expected[town]) sameDistances = false;
        }
        check("Nueva Vizcaya distances match the midterm table", sameDistances);
        check("Finalised order is Sf Ar Du Ka Bm By So Am Ks", Display.join(graph, result.order, " ").equals("Sf Ar Du Ka Bm By So Am Ks"));
        check("Selection steps = n(n+1)/2 = 45", result.selections == 45);

        Tour tour = new Tour(graph);
        Tour.Plan openPlan = tour.heldKarp(0, false);
        tour.bruteForce(0, 166);
        check("Held-Karp = brute force = 156 km over 40320 orders",
                openPlan.totalKm == 156 && tour.bruteBest == 156 && tour.bruteCount == 40320);
        check("Midterm chain length = 166 km", tour.length(chain(graph)) == 166);
        check("Closed tour = 201 km", tour.heldKarp(0, true).totalKm == 201);
        check("Minimum spanning tree = 135 km", spanningTreeWeight(graph) == 135);
        check("5-day split: longest day = 40 km", tour.splitDays(openPlan.order, 5).maxKm == 40);
        System.out.println();
        System.out.println(passed + " / " + tests + " tests passed.");
    }

    static void runAll(Graph graph) {
        showGraph(graph);
        dijkstraDemo(graph, graph.index("Sf"));
        toyDemo();
        tourPlanner(graph);
        itinerary(graph);
        selfTest(graph);
    }
}