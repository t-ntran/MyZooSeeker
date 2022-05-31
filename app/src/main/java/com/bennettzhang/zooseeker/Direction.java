package com.bennettzhang.zooseeker;

import com.google.common.collect.ImmutableSet;

import org.jgrapht.GraphPath;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Direction {

    String summary = "Summary of Route: \n";

    List<String> exhibitOrder = new ArrayList<>();

    public List<String> getDirectionOrder(Set<String> exhibitsToVisit, String start, String goal) {
        exhibitOrder = ZooData.getGraph().getExhibitVisitOrder(exhibitsToVisit, start);
        return exhibitOrder;
    }


    public List<String> getReplan(int index, String start, String goal) {

        List<String> previousExhibitOrder = exhibitOrder;
        List<String> newExhibitOrder = new ArrayList<>();
        for (int i = 0; i <= index; i++) {
            newExhibitOrder.add(previousExhibitOrder.get(i));
        }
        List<String> futureExhibits = new ArrayList<>();
        for (int j = index + 1; j < previousExhibitOrder.size() - 1; j++) {
            futureExhibits.add(previousExhibitOrder.get(j));
        }

        List<String> rePlanExhibits = getDirectionOrder(
                ImmutableSet.copyOf(futureExhibits),
                start,
                goal);
        for (int k = 0; k < rePlanExhibits.size(); k++) {
            newExhibitOrder.add(rePlanExhibits.get(k));
        }
        return newExhibitOrder;

    }

    public List<String> getReplanSkip(int index, String start, String goal) {
        List<String> previousExhibitOrder = exhibitOrder;
        List<String> exhibitOrder = new ArrayList<>();
        for (int i = 0; i <= index; i++){
            exhibitOrder.add(previousExhibitOrder.get(i));
        }
        List<String> futureExhibits = new ArrayList<>();
        for(int j = index + 2; j < previousExhibitOrder.size() - 1; j++){
            futureExhibits.add(previousExhibitOrder.get(j));
        }
        String arr[] = new String[0];

        List<String> rePlanExhibits = getDirectionOrder(ImmutableSet.copyOf(futureExhibits), start, goal);
        for(int k = 0; k < rePlanExhibits.size(); k++) {
            exhibitOrder.add(rePlanExhibits.get(k));
        }
        return exhibitOrder;

    }

    /**
     *
     * @param source
     * @param sink
     * @return
     */
    public String getDetailedDirection(String source, String sink) {
        int step = 1; // step tracker

        Map<String, Exhibit> vertexList = ZooData.getVertexList();
        Zoo graph = ZooData.getGraph();

        GraphPath<String, IdentifiedWeightedEdge> path = graph.zooShortestPath.getPath(source, sink);

        StringBuilder rote = new StringBuilder();


        List<String> visitOrder = path.getVertexList();
        for (int i = 0; i < path.getLength(); i++) {
            String begin = visitOrder.get(i);
            String end = visitOrder.get(i + 1);

            rote.append(printDirection(path.getEdgeList().get(i), graph.zooGraph.getEdgeWeight(path.getEdgeList().get(i)), step, vertexList.get(begin).name, vertexList.get(end).name));
            summary += vertexList.get(end) + " - " + graph.zooShortestPath.getPathWeight(end, begin) + " ft \n";
            step++;
        }
        return rote.toString();
    }


    public String getBriefDirection(String source, String sink) {
        Map<String, Exhibit> exhibitMap = ZooData.getVertexList();
        Map<String, Trail> trailMap = ZooData.getEdgeMap();
        Zoo zooGraph = ZooData.getGraph();

        int step = 1; // step tracker

        GraphPath<String, IdentifiedWeightedEdge> path = zooGraph.zooShortestPath.getPath(source, sink);

        StringBuilder rote = new StringBuilder();

        List<String> visitOrder = path.getVertexList();

        for (int i = 0; i < path.getLength(); i++) {
            String begin = visitOrder.get(i);
            String end = visitOrder.get(i + 1);

            while (i < path.getLength()- 1) {
                if (!trailMap.get(path.getEdgeList().get(i).getId()).street
                        .equals(trailMap.get(path.getEdgeList().get(i + 1).getId()).street)) {
                    break;
                }
                end = visitOrder.get(i + 2);
                i++;
            }

            rote.append(printDirection(path.getEdgeList().get(i), zooGraph.zooShortestPath.getPathWeight(begin, end), step, exhibitMap.get(begin).name, exhibitMap.get(end).name));
            summary += exhibitMap.get(end) + " - " + zooGraph.zooShortestPath.getPathWeight(begin, end) + " ft \n";
            step++;
        }
        return rote.toString();
    }

    public String printDirection(IdentifiedWeightedEdge p, double weightEdge, int step, String beginName,
                                 String endName) {
        Map<String, Trail> trailMap = ZooData.getEdgeMap();
        return String.format(Locale.getDefault(), "  %d. Walk %.0f ft along %s from '%s' to '%s'.\n"
                , step
                , weightEdge
                , trailMap.get(p.getId()).street
                , beginName
                , endName);
    }

    public String getSummary(){
        return summary;
    }

    public List<Coord> getExhibitCoord() {
        List<String> vertices = exhibitOrder;
        List<Coord> exhibitCoord = new ArrayList<>();
        for (String vertex: vertices) {


            Exhibit e = ZooData.getVertexList().get(vertex);
            exhibitCoord.add(new Coord(e.lat, e.lng));
        }
        return exhibitCoord;
    }
}
