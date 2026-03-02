package com.example.indoorapp.Activity;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.indoorapp.R;

import eightbitlab.com.blurview.BlurView;
import eightbitlab.com.blurview.RenderScriptBlur;

public class chosecoffe extends baseActivity {
    private BlurView blurView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chosecoffe);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        blurView = findViewById(R.id.blurView);
        applyBlur();
        setVariable();
    }
    private void setVariable() {
        findViewById(R.id.btn1).setOnClickListener(v -> startListActivity(1, "Ice Drink"));
        findViewById(R.id.btn2).setOnClickListener(v -> startListActivity(2, "Hot Drink"));
        findViewById(R.id.btn3).setOnClickListener(v -> startListActivity(3, "Hot Coffee"));
        findViewById(R.id.btn4).setOnClickListener(v -> startListActivity(4, "Ice Coffee"));
        findViewById(R.id.btn5).setOnClickListener(v -> startListActivity(5, "Brewing Coffee"));
        findViewById(R.id.btn6).setOnClickListener(v -> startListActivity(6, "Shake"));
        findViewById(R.id.btn7).setOnClickListener(v -> startListActivity(7, "Restaurant"));
        findViewById(R.id.btn8).setOnClickListener(v -> startListActivity(8, "Breakfast"));
        findViewById(R.id.btn9).setOnClickListener(v -> startListActivity(9, "Cake"));
    }

    private void startListActivity(int id, String title) {
        Intent intent = new Intent(this, ListActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("title", title);
        startActivity(intent);
    }
    private void applyBlur() {
        float radius = 2f;

        View decorView = getWindow().getDecorView();
        ViewGroup rootView = (ViewGroup) decorView.findViewById(android.R.id.content);
        Drawable windowBackground = decorView.getBackground();

        blurView.setupWith(rootView, new RenderScriptBlur(this)) // contexte : this
                .setFrameClearDrawable(windowBackground)
                .setBlurRadius(radius);
    }

}