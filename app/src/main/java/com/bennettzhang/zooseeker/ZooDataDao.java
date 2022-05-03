package com.bennettzhang.zooseeker;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ZooDataDao {
    @Insert
    void insert(ZooData.VertexInfo vertex_table);

    @Insert
    void insertAll(List<ZooData.VertexInfo> vertexInfoMap);

    //@Query("SELECT zooData.vertexInfo.name + 1 FROM vertex_table ORDER BY `name` DESC LIMIT 1")
    //int getOrderForAppend();

    @Query("SELECT * FROM vertex_table WHERE `id`=:id")
    ZooData.VertexInfo get(String id);

    @Query("SELECT * FROM vertex_table ORDER BY name")
    List<ZooData.VertexInfo> getAll();

    @Query("SELECT * FROM vertex_table ORDER BY name")
    LiveData<List<ZooData.VertexInfo>> getAllLive();

    @Update
    int update(ZooData.VertexInfo vertexInfo);

    @Delete
    int delete(ZooData.VertexInfo vertexInfo);
}
