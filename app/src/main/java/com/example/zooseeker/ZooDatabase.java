package com.example.zooseeker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

@Database(entities = {ZooData.VertexInfo.class}, version = 1)
public abstract class ZooDatabase extends RoomDatabase {
    public abstract ZooDataDao zooDataDao();
    private static ZooDatabase singleton = null;


    public synchronized static ZooDatabase getSingleton(Context context) {
        if (singleton == null) {
            singleton = ZooDatabase.makeDatabase(context);
        }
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
                            List<ZooData.VertexInfo> vertexInfoMap = ZooData
                                    .loadVertexInfoJSON(context, "node_info.json");
                            List<Long> id = getSingleton(context).zooDataDao().insertAll(vertexInfoMap);
                        });
                    }
                })
                .build();
    }

    @VisibleForTesting
    public static void injectTestDatabase(ZooDatabase testDatabase) {
        if (singleton != null) {
            singleton.close();
        }
        singleton = testDatabase;
    }
}
