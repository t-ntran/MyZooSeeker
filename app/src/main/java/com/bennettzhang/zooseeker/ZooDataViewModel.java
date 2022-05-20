package com.bennettzhang.zooseeker;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class ZooDataViewModel extends AndroidViewModel {
    private LiveData<List<ZooData.VertexInfo>> zooData;
    private final ZooDataDao zooDataDao;

    public ZooDataViewModel(@NonNull Application application) {
        super(application);
        Context context = getApplication().getApplicationContext();
        ZooDatabase db = ZooDatabase.getSingleton(context);
        zooDataDao = db.zooDataDao();
        db.storeJsonData(context);
    }

    public LiveData<List<ZooData.VertexInfo>> getZooData() {
        if (zooData == null)
            loadUsers();

        return zooData;
    }

    private void loadUsers() {
        zooData = zooDataDao.getAllLive();
    }

    public void togglePlanned(ZooData.VertexInfo zooData) {
        zooData.planned = !zooData.planned;
        zooDataDao.update(zooData);
    }

    public void addPlanned(ZooData.VertexInfo zooData){
        zooData.planned = true;
        zooDataDao.update(zooData);
    }

    public void removePlanned(ZooData.VertexInfo zooData){
        zooData.planned = false;
        zooDataDao.update(zooData);
    }

    /*
    public void updateText(TodoListItem todoListItem, String newText){
        todoListItem.text = newText;
        todoListItemDao.update(todoListItem);
    }

    public void createTodo(String text){
        int endOfListOrder = todoListItemDao.getOrderForAppend();
        TodoListItem newItem = new TodoListItem(text, false, endOfListOrder);
        todoListItemDao.insert(newItem);
    }

    public void deleteCompleted(TodoListItem todoListItem){
        todoListItemDao.delete(todoListItem);
    }
    */
}