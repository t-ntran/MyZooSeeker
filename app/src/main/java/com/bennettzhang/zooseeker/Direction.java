package com.bennettzhang.zooseeker;

import com.google.common.collect.ImmutableSet;

import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.alg.interfaces.ShortestPathAlgorithm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Direction {
    // Zoo nodes (exhibits)
//    Map<String, Trail> edgeMap = ZooData.getEdgeMap();

    // Zoo Map
//    Zoo g = ZooData.getGraph();
    String summary = "Summary of Route: \n";

    //Paths and Graphs
//    Graph<String, IdentifiedWeightedEdge> zooGraph;
//    Graph<String, IdentifiedWeightedEdge> zooSubGraph;
//    GraphPath<String, IdentifiedWeightedEdge> tour;

//    Map<String, Exhibit> vertexList =  ZooData.getVertexList();

    // Paths
    List<String> exhibitOrder = new ArrayList<>();

    /*
    public Direction(Graph<String,IdentifiedWeightedEdge> g){

    }

     */
    public List<String> getDirectionOrder(Set<String> exhibitsToVisit, String start, String goal) {
        exhibitOrder = ZooData.getGraph().getExhibitVisitOrder(exhibitsToVisit, start);

        if (exhibitOrder.size() > 1) {
            exhibitOrder.set(exhibitOrder.size()-1, goal);
        } else {
            List<String> temp = new ArrayList<>();
            temp.add(exhibitOrder.get(0));
            temp.add(goal);
            exhibitOrder = temp;
        }
        return exhibitOrder;
    }

//    public List<String> getExhibitOrder() {
//        return exhibitOrder;
//    }

    public List<String> getReplan(int index, String start, String goal){

        List<String> previousExhibitOrder = exhibitOrder;
        List<String> newExhibitOrder = new ArrayList<>();
        for(int i = 0; i <= index; i++){
            newExhibitOrder.add(previousExhibitOrder.get(i));
        }
        List<String> futureExhibits = new ArrayList<>();
        for(int j = index+1; j < previousExhibitOrder.size()-1; j++){
            futureExhibits.add(previousExhibitOrder.get(j));
        }

        List<String> rePlanExhibits = getDirectionOrder(ImmutableSet.copyOf(futureExhibits), start, goal);
        for(int k = 0; k < rePlanExhibits.size(); k++) {
            newExhibitOrder.add(rePlanExhibits.get(k));
        }
        return newExhibitOrder;

    }

    public List<String> getReplanSkip(int index, String start, String goal){
        List<String> previousExhibitOrder = exhibitOrder;
        List<String> exhibitOrder = new ArrayList<>();
        for(int i = 0; i <= index; i++){
            exhibitOrder.add(previousExhibitOrder.get(i));
        }
        List<String> futureExhibits = new ArrayList<>();
        for(int j = index+2; j < previousExhibitOrder.size()-1; j++){
            futureExhibits.add(previousExhibitOrder.get(j));
        }
        String arr[] = new String[0];

        List<String> rePlanExhibits = getDirectionOrder(ImmutableSet.copyOf(futureExhibits), start, goal);
        for(int k = 0; k < rePlanExhibits.size(); k++) {
            exhibitOrder.add(rePlanExhibits.get(k));
        }
        return exhibitOrder;

    }



    public String getDetailedDirection(String start, String goal) {
        int step = 1; // step tracker

        Map<String, Exhibit> vertexList =  ZooData.getVertexList();
        Zoo graph = ZooData.getGraph();

        GraphPath<String, IdentifiedWeightedEdge> path = graph.zooShortestPath.getPath(start, goal);

        StringBuilder rote = new StringBuilder();

        List<String> visitOrder = path.getVertexList();
        for (int i = 0; i < visitOrder.size() - 1; i++) {
            String begin = visitOrder.get(i);
            String end = visitOrder.get(i + 1);

            rote.append(printDirection(path.getEdgeList().get(i), graph.zooGraph.getEdgeWeight(path.getEdgeList().get(i)), step, vertexList.get(begin).name, vertexList.get(end).name));
            summary += vertexList.get(end) + " - " + graph.zooShortestPath.getPathWeight(end, begin) + " ft \n";
            step++;
        }
        return rote.toString();
    }

//    public String getDetailedDirection(String start, String goal) {
//        int step = 1; // step tracker
//        String source = start;
//        String s = start;
//        String startName = getName(start);
//
//        //Getting directions
//        GraphPath<String, IdentifiedWeightedEdge> path;
//        Exhibit startVertex = getVertex(start);
//        Exhibit endVertex = getVertex(goal);
//
//        path = g.zooShortestPath.getPath(start, goal);
//
//        StringBuilder rote = new StringBuilder();
//
//
//
//        for (IdentifiedWeightedEdge p : path.getEdgeList()) {
//            String begin = g.zooGraph.getEdgeSource(p);
//            String end = g.zooGraph.getEdgeTarget(p);
//
//            String beginName = getName(begin);
//            String endName = getName(end);
//
//            if (begin.equals(s)) {
//                rote.append(printDirection(p, g.zooGraph.getEdgeWeight(p), step, beginName, endName));
//                summary += endName + " - " + g.zooShortestPath.getPathWeight(end, begin) + " ft \n";
//                //summary += "From" + begin + "to" + end + "\n";
//                //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
//                s = end;
//            } else {
//                rote.append(printDirection(p, g.zooGraph.getEdgeWeight(p), step, endName, beginName));
//                summary += beginName + " - " + g.zooShortestPath.getPathWeight(end, begin) + " ft \n";
//                //summary += "From" + end + "to" + begin + "\n";
//                //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
//                s = begin;
//
//            }
//            step++;
//        }
//
//        return rote.toString();
//    }

    public String getBriefDirection(String start, String goal) {
        Map<String, Exhibit> vertexList =  ZooData.getVertexList();
        Map<String, Trail> edgeMap = ZooData.getEdgeMap();
        Zoo g = ZooData.getGraph();
        int step = 0; // step tracker
        String source = start;
        String s = start;
        String startName = vertexList.get(start).name;
        String output = "";



        //Getting directions
        Exhibit startVertex = vertexList.get(start);
        Exhibit endVertex = vertexList.get(goal);



        GraphPath<String, IdentifiedWeightedEdge> path = g.zooShortestPath.getPath(start, goal);


        List<String> roteList = new LinkedList<>();
        String rote = "";
        String previousStreet = "";
        String previousVertex = "";
        double previousEdgeWeight = 0;

        for (IdentifiedWeightedEdge pathEdge : path.getEdgeList()) {
            String begin = g.zooGraph.getEdgeSource(pathEdge);
            String end = g.zooGraph.getEdgeTarget(pathEdge);

            String beginName = vertexList.get(begin).name;
            String endName = vertexList.get(end).name;
            String street = edgeMap.get(pathEdge.getId()).street;
            if (previousStreet.equals(street)) {
                roteList.remove(roteList.size()-1);
                previousEdgeWeight = previousEdgeWeight + g.zooGraph.getEdgeWeight(pathEdge) ;
                if (begin.equals(s)) {

                    rote = printDirection(pathEdge, previousEdgeWeight, step, previousVertex, endName);
//                    summary += endName + " - " + shortestPaths.getWeight(end, previousVertex) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                } else {
                    rote = printDirection(pathEdge, previousEdgeWeight, step, endName, previousVertex);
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
                previousEdgeWeight += g.zooGraph.getEdgeWeight(pathEdge);

                step++;
                if (begin.equals(s)) {
                    rote = printDirection(pathEdge, g.zooGraph.getEdgeWeight(pathEdge), step, beginName, endName);

                    summary += endName + " - " + g.zooShortestPath.getPathWeight(end, begin) + " ft \n";
                    //summary += "From" + begin + "to" + end + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = end;
                    previousVertex = beginName;
                } else {
                    rote = printDirection(pathEdge, g.zooGraph.getEdgeWeight(pathEdge), step, endName, beginName);
                    summary += beginName + " - " + g.zooShortestPath.getPathWeight(end, begin) + " ft \n";
                    //summary += "From" + end + "to" + begin + "\n";
                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
                    s = begin;
                    previousVertex = endName;

                }
                roteList.add(rote);

            }
        }

        for (int i = 0; i < roteList.size(); i++)
            output += roteList.get(i);

        return output;
    }

//    public List<String> getFullDirections(String[] visit, String start, String goal) {
//
//
//
//        //Calculating all the possible paths from each vertex
//        ShortestPathAlgorithm<String, IdentifiedWeightedEdge> shortestPaths = g.zooShortestPath;
//
//        //Making a new completed graph with the new shortest path
//        zooGraph = g.zooCompleteGraph;
//
//        //Creating sub graph os vertices we want to visit
//        Set<String> setOfVisit = new HashSet<>(Arrays.asList(visit));
//        zooSubGraph = g.getSubGraph(setOfVisit);
//
//        // Calculate TSP
//        tour = g.getTour(zooSubGraph, start);
//
//        int step = 1; // step tracker
//        String source = start;
//        String s = start;
//        String startName = vertexList.get(start).name;
//
//
//        List<String> output = new LinkedList<>();
//
//        summary += startName + "\n";
//        //Getting directions
//        for (IdentifiedWeightedEdge e : tour.getEdgeList()) {
//
//            GraphPath<String, IdentifiedWeightedEdge> path;
//            if (g.zooGraph.getEdgeSource(e).equals(source)) {
//                path = g.zooShortestPath.getPath(g.zooGraph.getEdgeSource(e), g.zooGraph.getEdgeTarget(e));
//                source = g.zooGraph.getEdgeTarget(e);
//            } else {
//                path = g.zooShortestPath.getPath(g.zooGraph.getEdgeTarget(e), g.zooGraph.getEdgeSource(e));
//                source = g.zooGraph.getEdgeSource(e);
//            }
//
//            StringBuilder rote = new StringBuilder();
//
//            for (IdentifiedWeightedEdge p : path.getEdgeList()) {
//                String begin = g.zooGraph.getEdgeSource(p);
//                String end = g.zooGraph.getEdgeTarget(p);
//
//                String beginName = vertexList.get(begin).name;
//                String endName = vertexList.get(end).name;
//
//                if (begin.equals(s)) {
//                    rote.append(printDirection(p, g.zooGraph.getEdgeWeight(p), step, beginName, endName));
//                    summary += endName + " - " + g.zooShortestPath.getPathWeight(end,begin) + " ft \n";
//                    //summary += "From" + begin + "to" + end + "\n";
//                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
//                    s = end;
//                } else {
//                    rote.append(printDirection(p, g.zooGraph.getEdgeWeight(p), step, endName, beginName));
//                    summary += beginName + " - " + g.zooShortestPath.getPathWeight(end, begin) + " ft \n";
//                    //summary += "From" + end + "to" + begin + "\n";
//                    //summary += "Distance is: " + shortestPaths.getWeight(end, begin) + "\n";
//                    s = begin;
//
//                }
//                step++;
//            }
//            output.add(rote.toString());
//        }
//
//        output.add(0, summary);
//        return output;
//    }

//    public String getName(String name) {
//        List<ZooData.VertexInfo> vertexList =  ZooDatabase.getVertexList();
//        return vertexList.get(name).name;
//        for(int num = 0; num < vertexList.size(); num++){
//            if(vertexList.get(num).id.equals(name)){
//                return vertexList.get(num).name;
//            }
//        }
//        return null;
//    }




    public String printDirection(IdentifiedWeightedEdge p, double weightEdge, int step, String beginName,
                                 String endName) {
        Map<String, Trail> edgeMap = ZooData.getEdgeMap();
        return String.format(Locale.getDefault(), "  %d. Walk %.0f ft along %s from '%s' to '%s'.\n"
                , step
                , weightEdge
                , edgeMap.get(p.getId()).street
                , beginName
                , endName);
    }

    public String getSummary(){
        return summary;
    }

//    public Exhibit getVertex(String name) {
//        List<ZooData.VertexInfo> vertexList = ZooDatabase.getVertexList();
//        Exhibit vertex = null;
//        return vertexList.get(name);
//        for(int i = 0; i < vertexList.size(); i++){
//            if(vertexList.get(i).name.equals(name)) {
//                vertex = vertexList.get(i);
//            }
//        }
//        return vertex;
//    }

    public Exhibit getVertexByID(String id) {
        Map<String, Exhibit> vertexList =  ZooData.getVertexList();
//        Exhibit vertex = null;
//        for(int i = 0; i < vertexList.size(); i++){
//            if(vertexList.get(i).id.equals(id)) {
//                vertex = vertexList.get(i);
//            }
//        }
        return vertexList.get(id);
//        return vertex;
    }

    public List<Coord> getExhibitCoord() {
        List<String> vertices = exhibitOrder;
        List<Coord> exhibitCoord = new ArrayList<>();
        for (String vertex: vertices) {


            Exhibit e = getVertexByID(vertex);
            exhibitCoord.add(new Coord(e.lat, e.lng));
        }
        return exhibitCoord;
    }



}