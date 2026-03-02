package com.example.indoorapp.ViewModel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.indoorapp.Model.ItemsModel;
import com.example.indoorapp.Repository.MainRepository;

import java.util.List;

public class MainViewModel extends ViewModel {
    private MainRepository repository;

    public MainViewModel() {
        repository = new MainRepository();
    }

    public LiveData<List<ItemsModel>> loadFiltered(int id) {
        return repository.loadFiltered(id);
    }

}
