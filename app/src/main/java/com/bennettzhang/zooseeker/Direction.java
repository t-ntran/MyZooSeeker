package com.bennettzhang.zooseeker;

import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.alg.interfaces.ManyToManyShortestPathsAlgorithm;
import org.jgrapht.alg.shortestpath.DijkstraManyToManyShortestPaths;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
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
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Direction {

    Map<String, ZooData.EdgeInfo> edgeMap = ZooData.loadEdgeInfoJSON("edge_info.json");

    public List<String> getDirection(String[] visit, String start, String goal) {


        Set<String> edgeMapKey = edgeMap.keySet();
        String[] edgeMapKeyArray = edgeMapKey.toArray(new String[edgeMapKey.size()]);
        for (int i = 0; i < edgeMapKeyArray.length; i++) {
            String temp = edgeMapKeyArray[i];
            ZooData.EdgeInfo e = new ZooData.EdgeInfo();
            e.id = "R-"+edgeMap.get(temp).id;
            e.street = edgeMap.get(temp).street;
            edgeMap.put(e.id, e);
//            edgeMap.get("R-"+temp).id = "R-"+edgeMap.get("R-"+temp).id;
        }



        // "source" and "sink" are graph terms for the start and end
//        String start = "entrance_exit_gate";
//        String goal = "elephant_odyssey";

        // 1. Load the graph...
        // Create an empty graph to populate.
        Graph<String, IdentifiedWeightedEdge> g = new DefaultDirectedWeightedGraph<>(IdentifiedWeightedEdge.class);

        // Create an importer that can be used to populate our empty graph.
        JSONImporter<String, IdentifiedWeightedEdge> importer = new JSONImporter<>();

        // We don't need to convert the vertices in the graph, so we return them as is.
        importer.setVertexFactory(v -> v);

        // We need to make sure we set the IDs on our edges from the 'id' attribute.
        // While this is automatic for vertices, it isn't for edges. We keep the
        // definition of this in the IdentifiedWeightedEdge class for convenience.
        importer.addEdgeAttributeConsumer(IdentifiedWeightedEdge::attributeConsumer);

        // On Android, you would use context.getAssets().open(path) here like in Lab 5.
        // load path
        InputStream graphInputStream = getClass().getClassLoader().getResourceAsStream("zoo_graph.json");
        Reader graphReader = new InputStreamReader(graphInputStream);

        // And now we just import it!
        importer.importGraph(g, graphReader);

        Set<IdentifiedWeightedEdge> s = g.edgeSet();
        List<IdentifiedWeightedEdge> list = new ArrayList<>(s);

        for (IdentifiedWeightedEdge edge : list) {
//            System.out.println(g.getEdgeSource(edge) + " " + g.getEdgeWeight(edge) + " " + g.getEdgeTarget(edge));
            IdentifiedWeightedEdge e = g.addEdge(g.getEdgeTarget(edge), g.getEdgeSource(edge));
            e.setId("R-"+edge.getId());
            g.setEdgeWeight(e, g.getEdgeWeight(edge));


        }

        String[] arr = {"arctic_foxes",
                "elephant_odyssey",
                "entrance_exit_gate",
                "entrance_plaza",
                "gators",
                "gorillas",
                "lions"};
        Set<String> a = new HashSet<>();
        Collections.addAll(a, arr);

//        String[] arrs = {"entrance_exit_gate"};
//        Set<String> b = new HashSet<>();
//        Collections.addAll(b, arrs);

        DijkstraManyToManyShortestPaths<String, IdentifiedWeightedEdge> manyShortestPaths = new DijkstraManyToManyShortestPaths<>(g);
        ManyToManyShortestPathsAlgorithm.ManyToManyShortestPaths<String, IdentifiedWeightedEdge> shortestPaths
                = manyShortestPaths.getManyToManyPaths(a, a);

//        System.out.println(shortestPaths.getPath("gorillas", "lions").getWeight());


//        String[] arrs = {"arctic_foxes",
//                "elephant_odyssey",
//
//                "entrance_plaza",
//                "gators",
//                "gorillas",
//                "lions"};
//        List<String> b = new ArrayList<>();
//        Collections.addAll(b, arrs);


//        String source = "entrance_exit_gate";
//        String temp = "";



//        String[] arrs = {"arctic_foxes",
//                "elephant_odyssey",
//
//                "entrance_plaza",
//                "gators",
//                "gorillas",
//                "lions"};
        List<String> b = new ArrayList<>();
        Collections.addAll(b, visit);

        String source = start;
        String temp = "";

        double distance = Double.MAX_VALUE;
        int i = 1;

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);

        PrintStream old = System.out;

        List<String> output = new ArrayList<>();
        String res = "";



        while (b.size() != 0) {

            temp = "";
            distance = Double.MAX_VALUE;
            for (String destination : b) {
                double newDistance = shortestPaths.getPath(source, destination).getWeight();
                if (newDistance < distance) {
                    temp = destination;
                    distance = newDistance;
                }

            }

//            shortestPaths.getPath(source, temp).toString();
            GraphPath<String, IdentifiedWeightedEdge> path = shortestPaths.getPath(source, temp);


            baos = new ByteArrayOutputStream();
            ps = new PrintStream(baos);
             old = System.out;
            System.setOut(ps);
//            output.add(shortestPaths.getPath(source, temp).toString());
//            System.out.println(shortestPaths.getPath(source, temp));
            for (IdentifiedWeightedEdge e : path.getEdgeList()) {
                System.out.printf("  %d. Walk %.0f meters along %s from '%s' to '%s'.\n",
                        i,
                        g.getEdgeWeight(e),
                        edgeMap.get(e.getId()).street,
                        g.getEdgeSource(e).toString(),
                        g.getEdgeTarget(e).toString());
                i++;
            }
            System.out.flush();
            System.setOut(old);
            output.add(baos.toString());

            source = temp;
            b.remove(temp);
        }

        temp = start;
        GraphPath<String, IdentifiedWeightedEdge> path = shortestPaths.getPath(source, temp);

//        output.add(shortestPaths.getPath(source, temp).toString());
//            System.out.println(shortestPaths.getPath(source, temp));

        baos = new ByteArrayOutputStream();
        ps = new PrintStream(baos);
        old = System.out;
        System.setOut(ps);
        for (IdentifiedWeightedEdge e : path.getEdgeList()) {
            System.out.printf("  %d. Walk %.0f meters along %s from '%s' to '%s'.\n",
                    i,
                    g.getEdgeWeight(e),
                    edgeMap.get(e.getId()).street,
                    g.getEdgeSource(e).toString(),
                    g.getEdgeTarget(e).toString());
            i++;
        }

        System.out.flush();
        System.setOut(old);
        output.add(baos.toString());



//        return baos.toString();

        return output;

    }

}
