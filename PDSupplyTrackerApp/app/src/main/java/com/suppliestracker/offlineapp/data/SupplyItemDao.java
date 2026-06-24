package com.suppliestracker.offlineapp.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SupplyItemDao {

    @Insert
    void insert(SupplyItem item);

    @Query("SELECT * FROM supply_items")
    LiveData<List<SupplyItem>> getAll();

    @Query("SELECT * FROM supply_items WHERE type = :type")
    LiveData<List<SupplyItem>> getByType(String type);

    @Query("SELECT * FROM supply_items WHERE subType = :subType")
    LiveData<List<SupplyItem>> getBySubType(String subType);

    @Query("SELECT * FROM supply_items WHERE type = :type AND subType = :subType")
    LiveData<List<SupplyItem>> getByTypeAndSubType(String type, String subType);
}
