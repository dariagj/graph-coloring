package graph;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import ui.scenes.FileSelection;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AlgoResultsChart {
    public static void main(String[] args) {

        // List<Long> backtrackingResults = List.of(50L, 70L, 120L, 90L, 150L);
        // List<Long> dsaturResults = List.of(60L, 80L, 110L, 85L, 140L);
        List<Long> backtrackingResults = new ArrayList<Long>();
        List<Long>dsaturResults = new ArrayList<Long>();
        List<Long>greedyResults = new ArrayList<Long>();

        List<Integer> dsaturCN = new ArrayList<>();
        List<Integer> backtrackingCN = new ArrayList<>();
        List<Integer> greedyCN = new ArrayList<>();
        // List<Integer> chromaticNumberBT
        // Vertex counts for the x-axis
        List<Integer> vertexCounts = new ArrayList<Integer>();

        long start, finish;

        final int VERTEX_COUNT = 100;

        backtrackingResults.add(0L); dsaturResults.add(0L); greedyResults.add(0L);
        for(int i = 1; i <= VERTEX_COUNT; i++) {
            vertexCounts.add(i);
            backtrackingResults.add(0L);
            dsaturResults.add(0L);
            greedyResults.add(0L);
            dsaturCN.add(0);
            backtrackingCN.add(0);
            greedyCN.add(0);
        } 
        
        int runs = 1; 
        for(int j = 0; j < runs; j++) {
            for(int i = 1; i < VERTEX_COUNT; i++) {
                System.out.println(i);
                // Random rand = new Random();
                // int numEdges = rand.nextInt(i * (i - 1) / 2 - i + 2) + i-1;
                Graph graph = FileSelection.getGraphFromFile("graph-bipartite.txt");
                // System.out.println(numEdges);
                // int numEdges = i * (i - 1) / 2;
                // Graph graph = new Graph(i, numEdges);
                //graph.generateRandomConnectedGraph();
                // start = System.nanoTime();
                // graph.calculateLowerBound();
                // finish = System.nanoTime();
                // // System.out.println("hey" + i);
                // // backtrackingResults.set(i, backtrackingResults.get(i)+(finish - start));
                // backtrackingResults.add(finish-start);
                // backtrackingCN.set(i, graph.getChromaticNumber());
                // System.out.println(graph.getChromaticNumber());;
                start = System.nanoTime();
                graph.DSatur();
                finish = System.nanoTime();
                dsaturResults.set(i, dsaturResults.get(i)+(finish - start));               
                dsaturCN.set(i, graph.getChromaticNumber());
                System.out.println(graph.getChromaticNumber());;


                start = System.nanoTime();
                System.out.println(graph.isBipartite());
                finish = System.nanoTime();
                backtrackingResults.set(i, backtrackingResults.get(i) + (finish - start));
                backtrackingCN.set(i, graph.getChromaticNumber());

                start = System.nanoTime();
                graph.greedyUpperBound();
                finish = System.nanoTime();
                greedyResults.set(i, greedyResults.get(i)+(finish - start));
                greedyCN.set(i, graph.getChromaticNumber());
                System.out.println(graph.getChromaticNumber());;

            }
        }

         for(int i = 1; i < VERTEX_COUNT; i++) {
            greedyResults.set(i, greedyResults.get(i)/runs);
            dsaturResults.set(i, dsaturResults.get(i)/runs);
         }


        // Create dataset for the line chart
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 1; i < VERTEX_COUNT; i++) {
            if (i % 1 == 0) {
                dataset.addValue(greedyResults.get(i), "Greedy",vertexCounts.get(i).toString());
                dataset.addValue(dsaturResults.get(i), "Dsatur", vertexCounts.get(i).toString());
                dataset.addValue(backtrackingResults.get(i), "Bipartite", vertexCounts.get(i).toString()); // Skip label
                } 
            // else {
            //     dataset.addValue(dsaturResults.get(i), "Dsatur", "");            // Skip label
            // }
        }
        // for (int i = 1; i < backtrackingResults.size(); i++) {
        //     if (i % 1 == 0) {
        //         dataset.addValue(backtrackingCN.get(i), "Backtracking/Lower",vertexCounts.get(i).toString());
        //         dataset.addValue(dsaturCN.get(i), "Dsatur", vertexCounts.get(i).toString());
        //         dataset.addValue(greedyCN.get(i), "Greedy", vertexCounts.get(i).toString());
        //     } else {
        //         dataset.addValue(backtrackingCN.get(i), "Backtracking/Lower", ""); // Skip label
        //         dataset.addValue(dsaturCN.get(i), "Dsatur", "");            // Skip label
        //         dataset.addValue(greedyCN.get(i), "Greedy", "");
        //     }
        // }

        // Create the chart
        // JFreeChart lineChart = ChartFactory.createLineChart(
        //         "Graph Algorithm Performance",  // Chart title
        //         "Vertex Count",                // X-Axis Label
        //         "Time (ms)",                   // Y-Axis Label
        //         dataset                        // Dataset
        // );
        JFreeChart lineChart = ChartFactory.createLineChart(
                "Graph Algorithm Performance",  // Chart title
                "Vertex Count",                // X-Axis Label
                "Time in nanoseconds",                   // Y-Axis Label
                dataset                        // Dataset
        );

        // Customize the chart
        CategoryPlot plot = (CategoryPlot) lineChart.getPlot();
        plot.setBackgroundPaint(Color.WHITE); // Set background color to white

        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setSeriesStroke(0, new BasicStroke(3.0f)); // Thicker line for series 0
        renderer.setSeriesStroke(1, new BasicStroke(4.0f)); // Thicker line for series 1
        renderer.setSeriesStroke(2, new BasicStroke(2.0f)); // Thicker line for series 1
        renderer.setSeriesPaint(0, Color.BLUE);            // Set line color for series 0
        renderer.setSeriesPaint(1, Color.magenta);          // Set line color for series 1
        renderer.setSeriesPaint(2, Color.GREEN);          // Set line color for series 1

        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45); // Optional: tilt labels for better readability
        xAxis.setTickLabelsVisible(true);
        xAxis.setCategoryLabelPositionOffset(5);
        xAxis.setCategoryMargin(0.0);

        // NumberAxis primaryAxis = (NumberAxis) plot.getRangeAxis();
        // primaryAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());


        // Display the chart in a JFrame
        ChartPanel chartPanel = new ChartPanel(lineChart);
        chartPanel.setPreferredSize(new java.awt.Dimension(1200, 800));
        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(chartPanel);
        frame.pack();
        frame.setVisible(true);
    }
}