package com.bennettzhang.zooseeker;

import androidx.annotation.NonNull;

import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.alg.interfaces.ManyToManyShortestPathsAlgorithm;
import org.jgrapht.alg.shortestpath.DijkstraManyToManyShortestPaths;
import org.jgrapht.alg.tour.NearestNeighborHeuristicTSP;
import org.jgrapht.graph.AsSubgraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleWeightedGraph;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class JGraph {

    @NonNull
    public static org.jgrapht.Graph<String, IdentifiedWeightedEdge> getCompleteGraph(org.jgrapht.Graph<String, IdentifiedWeightedEdge> g, ManyToManyShortestPathsAlgorithm.ManyToManyShortestPaths<String, IdentifiedWeightedEdge> shortestPaths) {
        org.jgrapht.Graph<String, IdentifiedWeightedEdge> zooGraph =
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
        return zooGraph;
    }

    public static ManyToManyShortestPathsAlgorithm.ManyToManyShortestPaths<String, IdentifiedWeightedEdge> getShortestPaths(Graph<String, IdentifiedWeightedEdge> g) {
        DijkstraManyToManyShortestPaths<String, IdentifiedWeightedEdge> manyShortestPaths =
                new DijkstraManyToManyShortestPaths<>(g);
        ManyToManyShortestPathsAlgorithm.ManyToManyShortestPaths<String, IdentifiedWeightedEdge> shortestPaths
                = manyShortestPaths.getManyToManyPaths(g.vertexSet(), g.vertexSet());
        return shortestPaths;
    }

    @NonNull
    public static Graph<String, IdentifiedWeightedEdge> getSubGraph(String[] visit, String start, Graph<String, IdentifiedWeightedEdge> zooGraph) {
        Set<String> vertexSubset = new HashSet<>(Arrays.asList(visit));
        vertexSubset.add(start);

        Graph<String, IdentifiedWeightedEdge> zooSubGraph = new AsSubgraph<>(zooGraph, vertexSubset);
        return zooSubGraph;
    }

    public static GraphPath<String, IdentifiedWeightedEdge> getTour(String start, Graph<String, IdentifiedWeightedEdge> zooSubGraph) {
        NearestNeighborHeuristicTSP<String, IdentifiedWeightedEdge> tsp = new NearestNeighborHeuristicTSP<>(start);
        GraphPath<String, IdentifiedWeightedEdge> tour = tsp.getTour(zooSubGraph);
        return tour;
    }
}
