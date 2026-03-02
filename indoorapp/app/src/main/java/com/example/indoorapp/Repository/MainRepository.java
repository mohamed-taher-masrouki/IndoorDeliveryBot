package com.example.indoorapp.Repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.indoorapp.Model.ItemsModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainRepository {

    private FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();

    public LiveData<List<ItemsModel>> loadFiltered(int id) {
        MutableLiveData<List<ItemsModel>> listData = new MutableLiveData<>();

        DatabaseReference ref = firebaseDatabase.getReference("Items");
        Query query = ref.orderByChild("categoryId").equalTo(String.valueOf(id));

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<ItemsModel> lists = new ArrayList<>();

                for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                    ItemsModel item = childSnapshot.getValue(ItemsModel.class);
                    if (item != null) {
                        lists.add(item);
                    }
                }

                listData.setValue(lists);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle error here if needed
            }
        });

        return listData;
    }
}