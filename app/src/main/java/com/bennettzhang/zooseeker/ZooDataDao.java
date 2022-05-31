package com.bennettzhang.zooseeker;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * A Data Access Object (DAO) interface that provides access to the underlying database.
 */
@Dao
interface ZooDataDao {
    @Insert
    void insert(Exhibit vertex_table);

    @Insert
    void insertAll(List<Exhibit> vertexInfoMap);

//    @Query("SELECT zooData.vertexInfo.name + 1 FROM vertex_table ORDER BY `name` DESC LIMIT 1")
//    int getOrderForAppend();

    @Query("SELECT * FROM vertex_table WHERE `id`=:id")
    Exhibit get(String id);

    @Query("SELECT * FROM vertex_table ORDER BY name")
    List<Exhibit> getAll();

    @Query("SELECT * FROM vertex_table ORDER BY name")
    LiveData<List<Exhibit>> getAllLive();

    @Update
    int update(Exhibit vertexInfo);

    @Delete
    int delete(Exhibit vertexInfo);
}