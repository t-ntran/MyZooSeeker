package com.example.zooseeker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(AndroidJUnit4.class)
public class ZooDatabaseTest {
    private ZooDataDao dao;
    private ZooDatabase db;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, ZooDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = db.zooDataDao();
    }

    @After
    public void closeDb() throws IOException {
        db.close();
    }

    @Test
    public void testInsert() {
        ZooData.VertexInfo item1 = new ZooData.VertexInfo("Polar_id", ZooData.VertexInfo.Kind.EXHIBIT, "Polar bear");
        ZooData.VertexInfo item2 = new ZooData.VertexInfo("elephant_odyssey", ZooData.VertexInfo.Kind.EXHIBIT, "Elephant Odyssey");

        long id1 = dao.insert(item1);
        long id2 = dao.insert(item2);

        // Check that these have all been inserted with unique IDs.
        assertNotEquals(id1, id2);
    }

    @Test
    public void testGet() {
        ZooData.VertexInfo insertedItem = new ZooData.VertexInfo("elephant_odyssey", ZooData.VertexInfo.Kind.EXHIBIT, "Elephant Odyssey");
        long lid = dao.insert(insertedItem);

        ZooData.VertexInfo item = dao.get(lid);
        assertEquals(lid, item.lid);
        assertEquals(insertedItem.id, item.id);
        assertEquals(insertedItem.kind, item.kind);
        assertEquals(insertedItem.name, item.name);
    }

}
