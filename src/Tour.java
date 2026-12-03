import java.util.ArrayList;
import java.util.HashMap;

public class Tour {
    static final double CO2_PER_KM = 0.25;

    Graph graph;
    int townCount;
    int[][] distances;
    Dijkstra[] shortestPaths;

    int bruteBest, bruteWorst, bruteCount, bruteOptimal, bruteAtMost;
    long bruteSum;
    ArrayList<Integer> bruteOrder;
    int[] bestByLastTown;

    class Plan {
        int totalKm;
        ArrayList<Integer> order = new ArrayList<Integer>();
        int states;
    }

    class Days {
        int maxKm;
        ArrayList<ArrayList<Integer>> groups = new ArrayList<ArrayList<Integer>>();
        ArrayList<Integer> dayKm = new ArrayList<Integer>();
    }

    Tour(Graph graph) {
        this.graph = graph;
        townCount = graph.townCount;
        distances = new int[townCount][townCount];
        shortestPaths = new Dijkstra[townCount];
        for (int origin = 0; origin < townCount; origin++) {
            shortestPaths[origin] = new Dijkstra(graph, origin, false);
            for (int destination = 0; destination < townCount; destination++) {
                distances[origin][destination] = shortestPaths[origin].distance[destination];
            }
        }
    }

    int length(ArrayList<Integer> order) {
        int total = 0;
        for (int position = 1; position < order.size(); position++) {
            total += distances[order.get(position - 1)][order.get(position)];
        }
        return total;
    }

    void printDistances() {
        System.out.println("All-pairs shortest distances (Dijkstra run from every town), km:");
        String header = "      ";
        for (int town = 0; town < townCount; town++) header += String.format("%5s", graph.codes[town]);
        System.out.println(header);
        for (int rowTown = 0; rowTown < townCount; rowTown++) {
            String line = String.format("  %-4s", graph.codes[rowTown]);
            for (int columnTown = 0; columnTown < townCount; columnTown++) {
                line += String.format("%5d", distances[rowTown][columnTown]);
            }
            System.out.println(line);
        }
    }

    Plan heldKarp(int start, boolean closed) {
        int otherCount = townCount - 1;
        int[] others = new int[otherCount];
        int filled = 0;
        for (int town = 0; town < townCount; town++) {
            if (town != start) {
                others[filled] = town;
                filled++;
            }
        }
        int fullMask = (1 << otherCount) - 1;
        int unreachable = 1000000;
        int[][] bestCost = new int[1 << otherCount][otherCount];
        int[][] cameFrom = new int[1 << otherCount][otherCount];
        for (int mask = 0; mask <= fullMask; mask++) {
            for (int lastTown = 0; lastTown < otherCount; lastTown++) {
                bestCost[mask][lastTown] = unreachable;
                cameFrom[mask][lastTown] = -1;
            }
        }
        for (int town = 0; town < otherCount; town++) {
            bestCost[1 << town][town] = distances[start][others[town]];
        }

        int states = 0;
        for (int mask = 1; mask <= fullMask; mask++) {
            for (int lastTown = 0; lastTown < otherCount; lastTown++) {
                if ((mask & (1 << lastTown)) == 0 || bestCost[mask][lastTown] >= unreachable) continue;
                states++;
                for (int nextTown = 0; nextTown < otherCount; nextTown++) {
                    if ((mask & (1 << nextTown)) != 0) continue;
                    int nextMask = mask | (1 << nextTown);
                    int cost = bestCost[mask][lastTown] + distances[others[lastTown]][others[nextTown]];
                    if (cost < bestCost[nextMask][nextTown]) {
                        bestCost[nextMask][nextTown] = cost;
                        cameFrom[nextMask][nextTown] = lastTown;
                    }
                }
            }
        }

        int bestTotal = Integer.MAX_VALUE;
        int bestLast = 0;
        for (int lastTown = 0; lastTown < otherCount; lastTown++) {
            int cost = bestCost[fullMask][lastTown];
            if (closed) cost += distances[others[lastTown]][start];
            if (cost < bestTotal) {
                bestTotal = cost;
                bestLast = lastTown;
            }
        }

        Plan plan = new Plan();
        plan.totalKm = bestTotal;
        plan.states = states;
        int remainingMask = fullMask;
        int current = bestLast;
        while (current != -1) {
            plan.order.add(0, others[current]);
            int before = cameFrom[remainingMask][current];
            remainingMask = remainingMask ^ (1 << current);
            current = before;
        }
        plan.order.add(0, start);
        if (closed) plan.order.add(start);
        return plan;
    }

    void bruteForce(int start, int reference) {
        bruteBest = Integer.MAX_VALUE;
        bruteWorst = 0;
        bruteCount = 0;
        bruteOptimal = 0;
        bruteAtMost = 0;
        bruteSum = 0;
        bestByLastTown = new int[townCount];
        for (int town = 0; town < townCount; town++) bestByLastTown[town] = Integer.MAX_VALUE;
        int[] order = new int[townCount];
        boolean[] used = new boolean[townCount];
        order[0] = start;
        used[start] = true;
        permute(order, used, 1, 0, reference);
    }

    void permute(int[] order, boolean[] used, int position, int length, int reference) {
        if (position == townCount) {
            bruteCount++;
            bruteSum += length;
            if (length > bruteWorst) bruteWorst = length;
            if (length <= reference) bruteAtMost++;
            int lastTown = order[townCount - 1];
            if (length < bestByLastTown[lastTown]) bestByLastTown[lastTown] = length;
            if (length < bruteBest) {
                bruteBest = length;
                bruteOptimal = 1;
                bruteOrder = new ArrayList<Integer>();
                for (int town : order) bruteOrder.add(town);
            } else if (length == bruteBest) {
                bruteOptimal++;
            }
            return;
        }
        for (int town = 0; town < townCount; town++) {
            if (used[town]) continue;
            used[town] = true;
            order[position] = town;
            permute(order, used, position + 1, length + distances[order[position - 1]][town], reference);
            used[town] = false;
        }
    }

    HashMap<String, Integer> routeRoads(ArrayList<Integer> order) {
        HashMap<String, Integer> directions = new HashMap<String, Integer>();
        for (int position = 1; position < order.size(); position++) {
            int origin = order.get(position - 1);
            int destination = order.get(position);
            ArrayList<Integer> path = shortestPaths[origin].path(destination);
            for (int step = 1; step < path.size(); step++) {
                directions.put(graph.key(path.get(step - 1), path.get(step)), path.get(step - 1));
            }
        }
        return directions;
    }

    int dayCost(ArrayList<Integer> order, int first, int last) {
        int cost = 0;
        if (first > 0) cost += distances[order.get(first - 1)][order.get(first)];
        for (int position = first + 1; position <= last; position++) {
            cost += distances[order.get(position - 1)][order.get(position)];
        }
        return cost;
    }

    Days splitDays(ArrayList<Integer> order, int dayCount) {
        int stopCount = order.size();
        int unreachable = 1000000;
        int[][] longestDay = new int[stopCount + 1][dayCount + 1];
        int[][] cutPoint = new int[stopCount + 1][dayCount + 1];
        for (int stops = 0; stops <= stopCount; stops++) {
            for (int day = 0; day <= dayCount; day++) longestDay[stops][day] = unreachable;
        }
        longestDay[0][0] = 0;
        for (int stops = 1; stops <= stopCount; stops++) {
            for (int day = 1; day <= dayCount; day++) {
                for (int firstStop = day - 1; firstStop < stops; firstStop++) {
                    if (longestDay[firstStop][day - 1] >= unreachable) continue;
                    int worst = Math.max(longestDay[firstStop][day - 1], dayCost(order, firstStop, stops - 1));
                    if (worst < longestDay[stops][day]) {
                        longestDay[stops][day] = worst;
                        cutPoint[stops][day] = firstStop;
                    }
                }
            }
        }
        Days result = new Days();
        result.maxKm = longestDay[stopCount][dayCount];
        int endStop = stopCount;
        for (int day = dayCount; day >= 1; day--) {
            int firstStop = cutPoint[endStop][day];
            ArrayList<Integer> group = new ArrayList<Integer>(order.subList(firstStop, endStop));
            result.groups.add(0, group);
            result.dayKm.add(0, dayCost(order, firstStop, endStop - 1));
            endStop = firstStop;
        }
        return result;
    }
}