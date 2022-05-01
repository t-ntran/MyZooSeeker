package com.example.zooseeker;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
import java.util.Map;

@Dao
public interface ZooDataDao {
    @Insert
    long insert(ZooData.VertexInfo vertexInfo);

    @Insert
    List<Long> insertAll(List<ZooData.VertexInfo> vertexInfoMap);

    //@Query("SELECT zooData.vertexInfo.name + 1 FROM zoo_data ORDER BY `name` DESC LIMIT 1")
    //int getOrderForAppend();

    @Query("SELECT * FROM vertex_info WHERE `id`=:id")
    ZooData.VertexInfo get(long id);

    @Query("SELECT * FROM vertex_info ORDER BY name")
    List<ZooData.VertexInfo> getAll();

    @Query("SELECT * FROM vertex_info ORDER BY name")
    LiveData<List<ZooData.VertexInfo>> getAllLive();

    @Update
    int update(ZooData.VertexInfo vertexInfo);

    @Delete
    int delete(ZooData.VertexInfo vertexInfo);
}
