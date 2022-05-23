package com.bennettzhang.zooseeker;

import androidx.annotation.NonNull;

import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.Graphs;
import org.jgrapht.alg.interfaces.ManyToManyShortestPathsAlgorithm;
import org.jgrapht.alg.shortestpath.DijkstraManyToManyShortestPaths;
import org.jgrapht.alg.tour.NearestNeighborHeuristicTSP;
import org.jgrapht.graph.AsSubgraph;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultUndirectedWeightedGraph;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.jgrapht.nio.json.JSONImporter;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Direction {
    // Zoo nodes (exhibits)
    Map<String, ZooData.EdgeInfo> edgeMap = ZooDatabase.getEdgeMap();

    // Zoo Map
    Graph<String,IdentifiedWeightedEdge> g = ZooDatabase.getGraph();


    public List<String> getDirection(String[] visit, String start, String goal) {

        //Calculating all the possible paths from each vertex
        ManyToManyShortestPathsAlgorithm.ManyToManyShortestPaths<String, IdentifiedWeightedEdge> shortestPaths = JGraph.getShortestPaths(g);

        //Making a new completed graph with the new shortest path
        Graph<String, IdentifiedWeightedEdge> zooGraph = JGraph.getCompleteGraph(g, shortestPaths);

        //Creating sub graph os vertices we want to visit
        Graph<String, IdentifiedWeightedEdge> zooSubGraph = JGraph.getSubGraph(visit, start, zooGraph);

        // Calculate TSP
        GraphPath<String, IdentifiedWeightedEdge> tour = JGraph.getTour(start, zooSubGraph);


        int step = 1; // step tracker
        String source = start;
        String s = start;
        String startName = getName(start);


        List<String> output = new LinkedList<>();

        String summary = "Summary of Route: \n";
        summary += startName + "\n";
        //Getting directions
        for (IdentifiedWeightedEdge e : tour.getEdgeList()) {
            GraphPath<String, IdentifiedWeightedEdge> path;
            if (g.getEdgeSource(e).equals(source)) {
                path = shortestPaths.getPath(g.getEdgeSource(e), g.getEdgeTarget(e));
                source = g.getEdgeTarget(e);
            } else {
                path = shortestPaths.getPath(g.getEdgeTarget(e), g.getEdgeSource(e));
                source = g.getEdgeSource(e);
            }

            StringBuilder rote = new StringBuilder();

            for (IdentifiedWeightedEdge p : path.getEdgeList()) {
                String begin = g.getEdgeSource(p);
                String end = g.getEdgeTarget(p);

                String beginName = getName(begin);
                String endName = getName(end);

                if (begin.equals(s)) {
                    rote.append(printDirection(p, step, beginName, endName));
                    summary += endName + " - " +shortestPaths.getWeight(end,begin) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                } else {
                    rote.append(printDirection(p, step, endName, beginName));
                    summary += beginName + " - " + shortestPaths.getWeight(end, begin) + " ft \n";
                    //summary += "From" + end + "to" + begin + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = begin;

                }
                step++;
            }
            output.add(rote.toString());
        }

        output.add(0, summary);
        return output;
    }

    public String getName(String name) {
        List<ZooData.VertexInfo> vertexList =  ZooDatabase.getVertexList();
        for(int num = 0; num < vertexList.size(); num++){
            if(vertexList.get(num).id.equals(name)){
                return vertexList.get(num).name;
            }
        }
        return null;
    }

    public String printDirection(IdentifiedWeightedEdge p, int step, String beginName, String endName) {
        return String.format(Locale.getDefault(), "  %d. Walk %.0f meters along %s from '%s' to '%s'.\n"
                , step
                , g.getEdgeWeight(p)
                , edgeMap.get(p.getId()).street
                , endName
                , beginName);
    }




}
