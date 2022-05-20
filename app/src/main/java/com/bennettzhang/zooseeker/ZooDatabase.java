package com.bennettzhang.zooseeker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import org.jgrapht.Graph;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

@Database(entities = {ZooData.VertexInfo.class}, version = 1, exportSchema = false)
public abstract class ZooDatabase extends RoomDatabase {
    public abstract ZooDataDao zooDataDao();
    private static ZooDatabase singleton = null;
    private static List<ZooData.VertexInfo> vertexList;
    private static Map<String, ZooData.EdgeInfo> edgeMap;
    private static Graph<String, IdentifiedWeightedEdge> graph;

    public synchronized static ZooDatabase getSingleton(Context context) {
        if (singleton == null)
            singleton = ZooDatabase.makeDatabase(context);

        return singleton;
    }

    private static ZooDatabase makeDatabase(Context context) {
        return Room.databaseBuilder(context, ZooDatabase.class, "zoo.db")
                .allowMainThreadQueries()
                .addCallback(new Callback() {
                    @Override
                    public void onCreate(@NonNull SupportSQLiteDatabase db) {
                        super.onCreate(db);
                        Executors.newSingleThreadScheduledExecutor().execute(() -> {
                            List<ZooData.VertexInfo> vertexInfoList = ZooData
                                    .loadVertexInfoJSON(context, "node_info.json");
                            getSingleton(context).zooDataDao().insertAll(vertexInfoList);
                        });
                    }
                })
                .build();
    }
    public void storeJsonData(Context context){
        vertexList = ZooData.loadVertexInfoJSON(context, "node_info.json");
        edgeMap = ZooData.loadEdgeInfoJSON(context, "edge_info.json");
        graph = ZooData.loadZooGraphJSON(context, "zoo_graph.json");
    }
    public static List<ZooData.VertexInfo> getVertexList(){
        return vertexList;
    }
    public static Map<String, ZooData.EdgeInfo> getEdgeMap(){
        return edgeMap;
    }
    public static Graph<String, IdentifiedWeightedEdge> getGraph(){
        return graph;
    }

    @VisibleForTesting
    public static void injectTestDatabase(ZooDatabase testDatabase) {
        if (singleton != null) {
            singleton.close();
        }
        singleton = testDatabase;
    }
}
