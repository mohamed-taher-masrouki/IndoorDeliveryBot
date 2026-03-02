package com.example.indoorapp.Activity;

import static android.content.Intent.getIntent;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.example.indoorapp.Model.ItemsModel;
import com.example.indoorapp.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.Locale;

public class DetailActivity extends baseActivity {

    private Context context;
    private ItemsModel item;

    // UI Elements
    private TextView titleTxt, subtitleTxt, descriptionTxt, priceTxt;
    private ImageView img, backBtn;
    private Button sizeBtn1, sizeBtn2, sizeBtn3,buy;
    private String selectedSize = "M"; // default

    // TTS
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        context = this;

        // Initialisation TTS
        tts = new TextToSpeech(this, status -> {
            if(status != TextToSpeech.ERROR){
                tts.setLanguage(Locale.ENGLISH); // ou Locale.FRENCH
            }
        });

        initViews();
        loadItemFromIntent();
    }

    private void initViews() {
        titleTxt = findViewById(R.id.titletext1);
        subtitleTxt = findViewById(R.id.subtitle2);
        descriptionTxt = findViewById(R.id.desctext);
        priceTxt = findViewById(R.id.pricetext1);

        img = findViewById(R.id.img1);
        backBtn = findViewById(R.id.backbtn);
        buy=findViewById(R.id.buybtn);
        sizeBtn1 = findViewById(R.id.sbtn);
        sizeBtn2 = findViewById(R.id.mbtn);
        sizeBtn3 = findViewById(R.id.lbtn);
    }

    private void loadItemFromIntent() {
        Intent intent = getIntent();
        item = intent.getParcelableExtra("object");

        if (item == null) return;

        // Texte
        titleTxt.setText(item.getTitle());
        subtitleTxt.setText(item.getExtra());
        descriptionTxt.setText(item.getDescription());
        priceTxt.setText("$" + item.getPrice());

        // Image
        Glide.with(context)
                .load(item.getPicUrl().get(0))
                .apply(RequestOptions.bitmapTransform(new RoundedCorners(100)))
                .into(img);

        // Retour
        backBtn.setOnClickListener(v -> finish());

        // Boutons taille
        sizeBtn1.setOnClickListener(v -> selectSize("S"));
        sizeBtn2.setOnClickListener(v -> selectSize("M"));
        sizeBtn3.setOnClickListener(v -> selectSize("L"));

        // Animation et changement de couleur bouton buy
        buy.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    buy.setBackground(ContextCompat.getDrawable(context, R.drawable.orange_strock_bg));
                    buy.setTextColor(ContextCompat.getColor(context, R.color.orange));
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    buy.setBackground(ContextCompat.getDrawable(context, R.drawable.orange_bg));
                    buy.setTextColor(ContextCompat.getColor(context, R.color.white));
                    break;
            }
            return false; // false pour que le clic soit toujours détecté
        });

        // Scanner QR
        buy.setOnClickListener(v -> {
            tts.speak("Hello! Please scan the table number on your table", TextToSpeech.QUEUE_FLUSH, null, null);

            ScanOptions options = new ScanOptions();
            options.setPrompt("Scan the table number on your table");
            options.setBeepEnabled(true);
            options.setOrientationLocked(true);
            options.setCaptureActivity(PortraitCaptureActivity.class); // activité portrait
            qrLauncher.launch(options);
        });
    }

    private void selectSize(String size){
        selectedSize = size;
        // Mettre à jour les backgrounds et couleurs
        sizeBtn1.setBackground(ContextCompat.getDrawable(context, size.equals("S") ? R.drawable.orange_strock_bg : R.drawable.dark_grey_bg1));
        sizeBtn2.setBackground(ContextCompat.getDrawable(context, size.equals("M") ? R.drawable.orange_strock_bg : R.drawable.dark_grey_bg1));
        sizeBtn3.setBackground(ContextCompat.getDrawable(context, size.equals("L") ? R.drawable.orange_strock_bg : R.drawable.dark_grey_bg1));

        sizeBtn1.setTextColor(size.equals("S") ? getResources().getColor(R.color.orange) : getResources().getColor(R.color.white));
        sizeBtn2.setTextColor(size.equals("M") ? getResources().getColor(R.color.orange) : getResources().getColor(R.color.white));
        sizeBtn3.setTextColor(size.equals("L") ? getResources().getColor(R.color.orange) : getResources().getColor(R.color.white));
    }

    private void sendOrderToFirebase(int tableNumber) {
        Order order = new Order(
                item.getTitle(),
                item.getExtra(),
                selectedSize,
                item.getPrice(),
                tableNumber
        );

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("message");
        String orderId = ref.push().getKey();
        ref.child(orderId).setValue(order)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Order sent successfully!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private final ActivityResultLauncher<ScanOptions> qrLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if(result.getContents() != null) {
                    try {
                        int tableNumber = Integer.parseInt(result.getContents().replace("TABLE_", ""));

                        // Lire à voix haute
                        String message = "Thank you! You have scanned table number " + tableNumber;
                        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, null);

                        sendOrderToFirebase(tableNumber);
                    } catch (NumberFormatException e) {
                        Toast.makeText(context, "Invalid QR Code!", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onDestroy() {
        if(tts != null){
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
