package es.urjc.grafo.ABII.Model;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Instance {

    private String name;
    private double[][] distances;
    private int numberOfElements;
    private int numberOfGroups;
    private int sizeOfGroups;

    /**
     * Reads a instance file and parses its content
     * @param filePath Path to the instance file
     */
    public Instance(String filePath) {
        File file = new File(filePath);
        try {
            this.name = file.getName();
            Scanner scanner = new Scanner(file);
            // Read first line
            if (scanner.hasNextLine()) {
                String[] firstLine = scanner.nextLine().trim().split("\\s+");
                numberOfElements = Integer.parseInt(firstLine[0]);
                numberOfGroups = Integer.parseInt(firstLine[1]);
                distances = new double[numberOfElements][numberOfElements];
            }
            // Read distances
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                int a = Integer.parseInt(parts[0]);
                int b = Integer.parseInt(parts[1]);
                double dist = Double.parseDouble(parts[2]);
                distances[a][b] = dist;
                distances[b][a] = dist; // Assuming symmetric distances
            }
            scanner.close();

            // The size of each groud is numberOfElements / numberOfGroups
            sizeOfGroups = numberOfElements / numberOfGroups;

            // It must be  numberOfElements % numberOfGroups == 0
            if (numberOfElements % numberOfGroups != 0) {
                throw new IllegalArgumentException("The number of elements must be divisible by the number of groups.");
            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns the name of the instance (file name).
     * @return Name of the instance
     */
    public String getName() {
        return name;
    }
    

    /**
     * Returns the distance matrix.
     * @return Distance matrix
     */
    public double[][] getDistances() {
        return distances;
    }

    /**
     * Returns the distance between element i and j.
     * @param i Element i
     * @param j Element j
     * @return Distance between element i and j
     */
    public double getDistance(int i, int j) {
        return distances[i][j];
    }

    /**
     * Returns the number of elements.
     * @return Number of elements
     */
    public int getNumberOfElements() {
        return numberOfElements;
    }

    /**
     * Returns the number of groups.
     * @return Number of groups
     */
    public int getNumberOfGroups() {
        return numberOfGroups;
    }

    /**
     * Returns the size of each group.
     * This is calculated as numberOfElements / numberOfGroups.
     * @return Size of each group
     */
    public int getSizeOfGroups() {
        return sizeOfGroups;
    }


}
