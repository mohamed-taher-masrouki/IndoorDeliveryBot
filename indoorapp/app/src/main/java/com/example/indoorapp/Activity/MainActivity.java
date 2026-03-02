package com.example.indoorapp.Activity;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.indoorapp.R;

public class MainActivity extends baseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        TextView textView = findViewById(R.id.arma);

        textView.post(() -> {
            final float textWidth = textView.getPaint().measureText(textView.getText().toString());

            final int[] colors = {
                    Color.parseColor("#A8C0FF"),
                    Color.parseColor("#EDE7F6"),
                    Color.parseColor("#D1C4E9"),
                    Color.parseColor("#B3E5FC"),
                    Color.parseColor("#C8E6C9"),
                    Color.parseColor("#FFF9C4"),
                    Color.parseColor("#FFE0B2"),
                    Color.parseColor("#F8BBD0"),
                    Color.parseColor("#E1BEE7"),
                    Color.parseColor("#A8C0FF")
            };

            final float[] shift = {0};

            Handler handler = new Handler();
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    Shader shader = new LinearGradient(
                            shift[0], 0, shift[0] + textWidth, 0,
                            colors,
                            null,
                            Shader.TileMode.MIRROR
                    );

                    textView.getPaint().setShader(shader);
                    textView.invalidate();

                    shift[0] += 10; // déplacement plus rapide
                    if (shift[0] > textWidth) shift[0] = 0;

                    handler.postDelayed(this, 50); // rafraîchissement rapide
                }
            };

            handler.post(runnable);
        });
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(MainActivity.this, chosecoffe.class);
            startActivity(intent);
            finish(); // Pour ne pas revenir à cette activité quand on appuie sur "Retour"
        }, 3000); // délai en millisecondes
    }

}