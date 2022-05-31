package com.bennettzhang.zooseeker;


import androidx.annotation.NonNull;

import com.google.common.annotations.Beta;
import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;

import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.Graphs;
import org.jgrapht.alg.interfaces.HamiltonianCycleAlgorithm;
import org.jgrapht.alg.interfaces.ShortestPathAlgorithm;
import org.jgrapht.alg.shortestpath.CHManyToManyShortestPaths;
import org.jgrapht.alg.tour.GreedyHeuristicTSP;
import org.jgrapht.alg.tour.NearestInsertionHeuristicTSP;
import org.jgrapht.alg.tour.NearestNeighborHeuristicTSP;
import org.jgrapht.graph.AsSubgraph;
import org.jgrapht.graph.SimpleWeightedGraph;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;

class Zoo {
    Graph<String, IdentifiedWeightedEdge> zooGraph;
    Graph<String, IdentifiedWeightedEdge> zooCompleteGraph;

    ShortestPathAlgorithm<String, IdentifiedWeightedEdge> zooShortestPath;

    Zoo(Graph<String, IdentifiedWeightedEdge> zooGraph) {
        this.zooGraph = zooGraph;
        this.zooShortestPath = getAllShortestPaths(this.zooGraph);
        this.zooCompleteGraph = getCompleteGraph(this.zooGraph);
    }

    Graph<String, IdentifiedWeightedEdge> getCompleteGraph(
            @NonNull Graph<String, IdentifiedWeightedEdge> graph) {
        // Generate a new empty graph
        Graph<String, IdentifiedWeightedEdge> completeGraph =
                new SimpleWeightedGraph<>(IdentifiedWeightedEdge.class);

        // Calculate all the combinations of the graph vertex
        Set<Set<String>> combinations = Sets.combinations(graph.vertexSet(), 2);


        // Put each combination and weight back to the empty graph
        combinations.forEach(combination ->
                Graphs.addEdgeWithVertices(
                        completeGraph,
                        Iterables.get(combination, 0),
                        Iterables.get(combination, 1),
                        zooShortestPath.getPathWeight(
                                Iterables.get(combination, 0),
                                Iterables.get(combination, 1))));

        return completeGraph;
    }

    Graph<String, IdentifiedWeightedEdge> getSubGraph(Set<String> vertices) {
        return new AsSubgraph<>(zooCompleteGraph, vertices);
    }

    GraphPath<String, IdentifiedWeightedEdge> getTour(
            Graph<String, IdentifiedWeightedEdge> graph,
            String sourceVertex) {
        HamiltonianCycleAlgorithm<String, IdentifiedWeightedEdge> tsp =
                new NearestNeighborHeuristicTSP<>(sourceVertex);
        return tsp.getTour(graph);
    }

    ShortestPathAlgorithm<String, IdentifiedWeightedEdge> getAllShortestPaths(Graph<String, IdentifiedWeightedEdge> graph) {
        return new CHManyToManyShortestPaths<>(graph);
    }

    List<String> getExhibitVisitOrder(Set<String> exhibitsToVisit, String start) {
        return getTour(getSubGraph(exhibitsToVisit), start).getVertexList();
    }






}
