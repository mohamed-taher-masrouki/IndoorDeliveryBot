package com.example.indoorapp.Activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.indoorapp.Adapter.ListItemAdapter;
import com.example.indoorapp.Model.ItemsModel;
import com.example.indoorapp.R;
import com.example.indoorapp.ViewModel.MainViewModel;

import java.util.List;

public class ListActivity extends baseActivity {

    private Context context;
    private ImageView menuBtn;
    private TextView titleText, textprogBar;
    private ImageView catImg;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;

    private MainViewModel viewModel;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lisy);

        context = ListActivity.this;

        // Initialisation des vues
        menuBtn = findViewById(R.id.imageView3);
        titleText = findViewById(R.id.titletext);
        catImg = findViewById(R.id.catImg);
        progressBar = findViewById(R.id.progressBar);
        textprogBar = findViewById(R.id.emptyview);
        recyclerView = findViewById(R.id.view);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        menuBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ListActivity.this, chosecoffe.class);
            startActivity(intent);
        });

        String title = getIntent().getStringExtra("title");
        int i = getIntent().getIntExtra("id", 0);
        titleText.setText(title);

        setImageForCategory(i);

        progressBar.setVisibility(View.VISIBLE);
        loadFilteredData(i);
    }

    private void loadFilteredData(int categoryId) {
        progressBar.setVisibility(View.VISIBLE);
        viewModel.loadFiltered(categoryId).observe(this, new Observer<List<ItemsModel>>() {
            @Override
            public void onChanged(List<ItemsModel> items) {
                if (items == null || items.isEmpty()) {
                    textprogBar.setVisibility(View.VISIBLE);
                } else {
                    textprogBar.setVisibility(View.GONE);
                    recyclerView.setLayoutManager(
                            new LinearLayoutManager(ListActivity.this, LinearLayoutManager.VERTICAL, false)
                    );
                    recyclerView.setAdapter(new ListItemAdapter(items));
                }
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void setImageForCategory(int categoryId) {
        Drawable drawable = null;
        switch (categoryId) {
            case 1: drawable = ContextCompat.getDrawable(context, R.drawable.ic_1); break;
            case 2: drawable = ContextCompat.getDrawable(context, R.drawable.ic_2); break;
            case 3: drawable = ContextCompat.getDrawable(context, R.drawable.ic_3); break;
            case 4: drawable = ContextCompat.getDrawable(context, R.drawable.ic_4); break;
            case 5: drawable = ContextCompat.getDrawable(context, R.drawable.ic_5); break;
            case 6: drawable = ContextCompat.getDrawable(context, R.drawable.ic_6); break;
            case 7: drawable = ContextCompat.getDrawable(context, R.drawable.ic_7); break;
            case 8: drawable = ContextCompat.getDrawable(context, R.drawable.ic_8); break;
            case 9: drawable = ContextCompat.getDrawable(context, R.drawable.ic_9); break;
        }
        if (drawable != null) {
            catImg.setImageDrawable(drawable);
        }
    }
}
