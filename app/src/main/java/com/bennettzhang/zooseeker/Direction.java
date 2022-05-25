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
    String summary = "Summary of Route: \n";

    //Paths and Graphs
    ManyToManyShortestPathsAlgorithm.ManyToManyShortestPaths<String, IdentifiedWeightedEdge> shortestPaths;
    Graph<String, IdentifiedWeightedEdge> zooGraph;
    Graph<String, IdentifiedWeightedEdge> zooSubGraph;
    GraphPath<String, IdentifiedWeightedEdge> tour;

    List<ZooData.VertexInfo> vertexList =  ZooDatabase.getVertexList();

    /*
    public Direction(Graph<String,IdentifiedWeightedEdge> g){

    }

     */
    public List<String> getDirectionOrder(String[] visit, String start, String goal) {
        //Calculating all the possible paths from each vertex
       shortestPaths = JGraph.getShortestPaths(g);

        //Making a new completed graph with the new shortest path
        zooGraph = JGraph.getCompleteGraph(g, shortestPaths);

        //Creating sub graph os vertices we want to visit
        zooSubGraph = JGraph.getSubGraph(visit, start, zooGraph);

        // Calculate TSP
        tour = JGraph.getTour(start, zooSubGraph);
        return tour.getVertexList();
    }

    public String getDetailedDirection(String start, String goal) {
        int step = 1; // step tracker
        String source = start;
        String s = start;
        String startName = getName(start);
        List<String> output = new LinkedList<>();

        //Getting directions
            GraphPath<String, IdentifiedWeightedEdge> path;
            ZooData.VertexInfo startVertex = getVertex(start);
            ZooData.VertexInfo endVertex = getVertex(goal);

            path = shortestPaths.getPath(start, goal);



            StringBuilder rote = new StringBuilder();

            for (IdentifiedWeightedEdge p : path.getEdgeList()) {
                String begin = g.getEdgeSource(p);
                String end = g.getEdgeTarget(p);

                String beginName = getName(begin);
                String endName = getName(end);

                if (begin.equals(s)) {
                    rote.append(printDirection(p, g.getEdgeWeight(p), step, beginName, endName));
                    summary += endName + " - " + shortestPaths.getWeight(end, begin) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                } else {
                    rote.append(printDirection(p, g.getEdgeWeight(p), step, endName, beginName));
                    summary += beginName + " - " + shortestPaths.getWeight(end, begin) + " ft \n";
                    //summary += "From" + end + "to" + begin + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = begin;

                }
                step++;
            }
            output.add(rote.toString());
        return output.get(0);
    }

    public String getBriefDirection(String start, String goal) {
        int step = 0; // step tracker
        String source = start;
        String s = start;
        String startName = getName(start);
        List<String> output = new LinkedList<>();

        //Getting directions
        GraphPath<String, IdentifiedWeightedEdge> path;
        ZooData.VertexInfo startVertex = getVertex(start);
        ZooData.VertexInfo endVertex = getVertex(goal);

        path = shortestPaths.getPath(start, goal);


List<String> roteList = new LinkedList<>();
        String rote = "";
        String previousStreet = "";
        String previousVertex = "";
        double previousEdgeWeight = 0;

        for (IdentifiedWeightedEdge pathEdge : path.getEdgeList()) {
            String begin = g.getEdgeSource(pathEdge);
            String end = g.getEdgeTarget(pathEdge);

            String beginName = getName(begin);
            String endName = getName(end);
            String street = edgeMap.get(pathEdge.getId()).street;
            if (previousStreet.equals(street)) {
                roteList.remove(roteList.size()-1);
                previousEdgeWeight = previousEdgeWeight + g.getEdgeWeight(pathEdge) ;
                if (begin.equals(s)) {

                    rote = printDirection(pathEdge, previousEdgeWeight, step, previousVertex, endName);

//                    summary += endName + " - " + shortestPaths.getWeight(end, previousVertex) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                } else {
                    rote = printDirection(pathEdge, previousEdgeWeight,step, endName, previousVertex);
//                    summary += beginName + " - " + shortestPaths.getWeight(previousVertex, begin) + " ft \n";
                    //summary += "From" + end + "to" + begin + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = begin;
                }
                roteList.add(rote);
                previousEdgeWeight = 0;

            } else {
                previousStreet = street;
                //prevPrevWeight = previousEdgeWeight;
                previousEdgeWeight = 0;
                previousEdgeWeight += g.getEdgeWeight(pathEdge);

                step++;
                if (begin.equals(s)) {
                    rote = printDirection(pathEdge, g.getEdgeWeight(pathEdge), step, beginName, endName);

                    summary += endName + " - " + shortestPaths.getWeight(end, begin) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                    previousVertex = beginName;
                } else {
                    rote = printDirection(pathEdge, g.getEdgeWeight(pathEdge), step, endName, beginName);
                    summary += beginName + " - " + shortestPaths.getWeight(end, begin) + " ft \n";
                    //summary += "From" + end + "to" + begin + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = begin;
                    previousVertex = endName;

                }
                roteList.add(rote);

            }
        }

        output.add(roteList.toString().replace("[", "")
                .replace("]", "").replace(",", ""));
        return output.get(0);
    }

    public List<String> getFullDirections(String[] visit, String start, String goal) {

        //Calculating all the possible paths from each vertex
        shortestPaths = JGraph.getShortestPaths(g);

        //Making a new completed graph with the new shortest path
        zooGraph = JGraph.getCompleteGraph(g, shortestPaths);

        //Creating sub graph os vertices we want to visit
        zooSubGraph = JGraph.getSubGraph(visit, start, zooGraph);

        // Calculate TSP
        tour = JGraph.getTour(start, zooSubGraph);

        int step = 1; // step tracker
        String source = start;
        String s = start;
        String startName = getName(start);


        List<String> output = new LinkedList<>();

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
                    rote.append(printDirection(p, g.getEdgeWeight(p), step, beginName, endName));
                    summary += endName + " - " +shortestPaths.getWeight(end,begin) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                } else {
                    rote.append(printDirection(p, g.getEdgeWeight(p), step, endName, beginName));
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
//        List<ZooData.VertexInfo> vertexList =  ZooDatabase.getVertexList();
        for(int num = 0; num < vertexList.size(); num++){
            if(vertexList.get(num).id.equals(name)){
                return vertexList.get(num).name;
            }
        }
        return null;
    }




    public String printDirection(IdentifiedWeightedEdge p, double weightEdge, int step, String beginName,
                                 String endName) {
        return String.format(Locale.getDefault(), "  %d. Walk %.0f meters along %s from '%s' to '%s'.\n"
                , step
                , weightEdge
                , edgeMap.get(p.getId()).street
                , beginName
                , endName);
    }

    public String getSummary(){
        return summary;
    }

    public ZooData.VertexInfo getVertex(String name) {
//        List<ZooData.VertexInfo> vertexList = ZooDatabase.getVertexList();
        ZooData.VertexInfo vertex = null;
        for(int i = 0; i < vertexList.size(); i++){
            if(vertexList.get(i).name == name) {
                vertex = vertexList.get(i);
            }
        }
        return vertex;
    }



}
