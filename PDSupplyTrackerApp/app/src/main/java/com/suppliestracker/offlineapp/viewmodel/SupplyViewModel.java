package com.suppliestracker.offlineapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.suppliestracker.offlineapp.data.AppDatabase;
import com.suppliestracker.offlineapp.data.SupplyItem;
import com.suppliestracker.offlineapp.data.SupplyItemDao;
import com.suppliestracker.offlineapp.model.SupplyItemFilter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SupplyViewModel extends AndroidViewModel {

    private final SupplyItemDao dao;
    private final LiveData<List<SupplyItem>> allSupplies;
    private final MediatorLiveData<List<SupplyItem>> filteredSupplies = new MediatorLiveData<>();
    private final MutableLiveData<SupplyItemFilter> filterLiveData = new MutableLiveData<>(new SupplyItemFilter());
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public SupplyViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        dao = db.supplyItemDao();
        allSupplies = dao.getAll();

        filteredSupplies.addSource(allSupplies, items -> applyFilter(items, filterLiveData.getValue()));
        filteredSupplies.addSource(filterLiveData, filter -> applyFilter(allSupplies.getValue(), filter));
    }

    public LiveData<List<SupplyItem>> getAllSupplies() {
        return allSupplies;
    }

    public LiveData<List<SupplyItem>> getFilteredSupplies() {
        return filteredSupplies;
    }

    public void insert(SupplyItem item) {
        executorService.execute(() -> dao.insert(item));
    }

    public LiveData<List<SupplyItem>> getByType(String type) {
        return dao.getByType(type);
    }

    public LiveData<List<SupplyItem>> getBySubType(String subType) {
        return dao.getBySubType(subType);
    }

    public LiveData<List<SupplyItem>> getByTypeAndSubType(String type, String subType) {
        return dao.getByTypeAndSubType(type, subType);
    }

    public void updateFilter(String type, String subType) {
        SupplyItemFilter currentFilter = filterLiveData.getValue();
        if (currentFilter == null) {
            currentFilter = new SupplyItemFilter();
        }
        currentFilter.setType(type);
        currentFilter.setSubType(subType);
        filterLiveData.setValue(currentFilter);
    }

    public void clearFilter() {
        filterLiveData.setValue(new SupplyItemFilter());
    }

    private void applyFilter(List<SupplyItem> items, SupplyItemFilter filter) {
        if (items == null) {
            filteredSupplies.postValue(Collections.emptyList());
            return;
        }
        if (filter == null || filter.isEmpty()) {
            filteredSupplies.postValue(items);
            return;
        }
        List<SupplyItem> filtered = new ArrayList<>();
        for (SupplyItem item : items) {
            if (filter.matches(item)) {
                filtered.add(item);
            }
        }
        filteredSupplies.postValue(filtered);
    }
}
