package graph;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AlgoResultsChart {
    public static void main(String[] args) {

        // List<Long> backtrackingResults = List.of(50L, 70L, 120L, 90L, 150L);
        // List<Long> dsaturResults = List.of(60L, 80L, 110L, 85L, 140L);
        List<Long> backtrackingResults = new ArrayList<Long>();
        List<Long>dsaturResults = new ArrayList<Long>();
        // List<Integer> chromaticNumberBT
        // Vertex counts for the x-axis
        List<Integer> vertexCounts = new ArrayList<Integer>();

        long start, finish;

        for(int i = 0; i <= 500; i++) {
            vertexCounts.add(i);
            backtrackingResults.add(0L);
            dsaturResults.add(0L);
        } 
        
        int runs = 1; 

            for(int i = 1; i <= 50; i++) {
                System.out.println(i);
                Random rand = new Random();
                int numEdges = rand.nextInt(i * (i - 1) / 2 - i + 2) + i-1;
                System.out.println(numEdges);
                // int numEdges = i * (i - 1) / 2;
                Graph graph = new Graph(i, numEdges);
                graph.generateRandomConnectedGraph();
                start = System.nanoTime();
                graph.backtrackingExact();
                finish = System.nanoTime();
                // System.out.println("hey" + i);
                backtrackingResults.set(i, backtrackingResults.get(i)+(finish - start));
                start = System.nanoTime();
                graph.DSatur();
                finish = System.nanoTime();
                dsaturResults.add((finish - start));
            }

        // for(int i = 1; i <= 500;i++)
        //     backtrackingResults.set(i, backtrackingResults.get(i)/runs);
        
        


        // Create dataset for the line chart
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < backtrackingResults.size(); i++) {
            if (i % 10 == 0) {
                // dataset.addValue(backtrackingResults.get(i), "Backtracking",vertexCounts.get(i).toString());
                dataset.addValue(dsaturResults.get(i), "Dsatur", vertexCounts.get(i).toString());
            } else {
                // dataset.addValue(backtrackingResults.get(i), "Backtracking", ""); // Skip label
                dataset.addValue(dsaturResults.get(i), "Dsatur", "");            // Skip label
            }
        }

        // Create the chart
        JFreeChart lineChart = ChartFactory.createLineChart(
                "Graph Algorithm Performance",  // Chart title
                "Vertex Count",                // X-Axis Label
                "Time (ms)",                   // Y-Axis Label
                dataset                        // Dataset
        );

        // Customize the chart
        CategoryPlot plot = (CategoryPlot) lineChart.getPlot();
        plot.setBackgroundPaint(Color.WHITE); // Set background color to white

        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setSeriesStroke(0, new BasicStroke(3.0f)); // Thicker line for series 0
        renderer.setSeriesStroke(1, new BasicStroke(3.0f)); // Thicker line for series 1
        renderer.setSeriesPaint(0, Color.BLUE);            // Set line color for series 0
        renderer.setSeriesPaint(1, Color.ORANGE);          // Set line color for series 1

        CategoryAxis xAxis = plot.getDomainAxis();
        xAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45); // Optional: tilt labels for better readability
        xAxis.setTickLabelsVisible(true);
        xAxis.setCategoryLabelPositionOffset(5);
        xAxis.setCategoryMargin(0.0);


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
