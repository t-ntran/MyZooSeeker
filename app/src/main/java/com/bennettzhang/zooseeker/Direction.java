package com.bennettzhang.zooseeker;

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
    Map<String, ZooData.EdgeInfo> edgeMap = ZooDatabase.getEdgeMap();
    //Graph<String, IdentifiedWeightedEdge> graph;

    public List<String> getDirection(String[] visit, String start, String goal) {
        Graph<String,IdentifiedWeightedEdge> g = ZooDatabase.getGraph();

        //Calculating all the possible paths from each vertex
        DijkstraManyToManyShortestPaths<String, IdentifiedWeightedEdge> manyShortestPaths =
                new DijkstraManyToManyShortestPaths<>(g);
        ManyToManyShortestPathsAlgorithm.ManyToManyShortestPaths<String, IdentifiedWeightedEdge> shortestPaths
                = manyShortestPaths.getManyToManyPaths(g.vertexSet(), g.vertexSet());

        //Making a new completed graph with the new shortest path
        Graph<String, IdentifiedWeightedEdge> zooGraph =
                new SimpleWeightedGraph<>(IdentifiedWeightedEdge.class);

        //set -> array in order to iterate through vertices
        String[] vertices = g.vertexSet().toArray(new String[0]);

        for (int i = 0; i < vertices.length; i++) { //populating zooGraph with all combinations
            zooGraph.addVertex(vertices[i]);
            for (int j = i; j < vertices.length; j++) {
                if(!vertices[i].equals(vertices[j])) {
                    zooGraph.addVertex(vertices[j]);
                    zooGraph.setEdgeWeight(zooGraph.addEdge(vertices[i], vertices[j])
                            , shortestPaths.getWeight(vertices[i], vertices[j]));
                }
            }
        }

        //Creating sub graph os vertices we want to visit
        Set<String> vertexSubset = new HashSet<>(Arrays.asList(visit));
        vertexSubset.add(start);

        Graph<String, IdentifiedWeightedEdge> zooSubGraph = new AsSubgraph<>(zooGraph, vertexSubset);


        NearestNeighborHeuristicTSP<String, IdentifiedWeightedEdge> tsp = new NearestNeighborHeuristicTSP<>(start);
        GraphPath<String, IdentifiedWeightedEdge> tour = tsp.getTour(zooSubGraph);


        int i = 1;
        String source = start;
        String s = start;
        String startName = "";
        List<ZooData.VertexInfo> vertexList = ZooDatabase.getVertexList();
        for(int num = 0; num < vertexList.size(); num++){
            if(vertexList.get(num).id.equals(start)){
                startName = vertexList.get(num).name;
            }
        }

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

                String beginName = "";
                String endName = "";
                for(int num = 0; num < vertexList.size(); num++){
                    if(vertexList.get(num).id.equals(begin)){
                        beginName = vertexList.get(num).name;
                    }
                    if(vertexList.get(num).id.equals(end)){
                        endName = vertexList.get(num).name;
                    }
                }
                if (begin.equals(s)) {
                    rote.append(String.format(Locale.getDefault(), "  %d. Walk %.0f meters along %s from '%s' to '%s'.\n"
                            , i
                            , g.getEdgeWeight(p)
                            , edgeMap.get(p.getId()).street
                            , beginName
                            , endName));
                    summary += endName + " - " +shortestPaths.getWeight(end,begin) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                } else {
                    rote.append(String.format(Locale.getDefault(), "  %d. Walk %.0f meters along %s from '%s' to '%s'.\n"
                            , i
                            , g.getEdgeWeight(p)
                            , edgeMap.get(p.getId()).street
                            , endName
                            , beginName));
                    summary += beginName + " - " + shortestPaths.getWeight(end, begin) + " ft \n";
                    //summary += "From" + end + "to" + begin + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = begin;

                }
                i++;
            }
            output.add(rote.toString());
        }

        output.add(0, summary);
        return output;
    }
}
