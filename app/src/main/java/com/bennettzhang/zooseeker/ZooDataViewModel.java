package com.bennettzhang.zooseeker;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class ZooDataViewModel extends AndroidViewModel {
    private LiveData<List<Exhibit>> zooData;
    private final ZooDataDao zooDataDao;

    public ZooDataViewModel(@NonNull Application application) {
        super(application);
        Context context = getApplication().getApplicationContext();
        ZooDatabase db = ZooDatabase.getSingleton(context);
        zooDataDao = db.zooDataDao();
        new ZooData(context);
//        zd.storeJsonData(context);
//        db.storeJsonData(context);
    }

    public LiveData<List<Exhibit>> getZooData() {
        if (zooData == null)
            loadUsers();

        return zooData;
    }

    private void loadUsers() {
        zooData = zooDataDao.getAllLive();
    }

    public void togglePlanned(Exhibit zooData) {
        zooData.planned = !zooData.planned;
        zooDataDao.update(zooData);
    }

    public void addPlanned(Exhibit zooData){
        zooData.planned = true;
        zooDataDao.update(zooData);
    }

    public void removePlanned(Exhibit zooData){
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