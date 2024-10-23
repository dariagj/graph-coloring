public class Bounds{

// Function to find the greedy upper bound (chromatic number approximation)
public int greedyColoring() {
    ArrayList<Integer> color = new ArrayList<>(verticies);
    Collections.fill(color, -1); // Initialize all vertices as uncolored (-1)

    // Boolean array to check if color is available
    ArrayList<Boolean> available = new ArrayList<>(verticies);

    // Assign the first color to the first vertex
    color.set(0, 0);

    // Iterate through the remaining vertices
    for (int u = 1; u < verticies; u++) {
        // Mark colors of adjacent vertices as unavailable
        Collections.fill(available, true);

        for (int neighbor : adjacencyList.get(u)) {
            if (color.get(neighbor) != -1) {
                available.set(color.get(neighbor), false);
            }
        }

        // Find the first available color
        int firstColor;
        for (firstColor = 0; firstColor < verticies; firstColor++) {
            if (available.get(firstColor)) {
                break;
            }
        }

        color.set(u, firstColor); // Assign the color
    }

    // The maximum color assigned + 1 is the upper bound for chromatic number
    int upperBound = 0;
    for (int i = 0; i < verticies; i++) {
        upperBound = Math.max(upperBound, color.get(i));
    }
    return upperBound + 1; // Since colors start from 0
}
}