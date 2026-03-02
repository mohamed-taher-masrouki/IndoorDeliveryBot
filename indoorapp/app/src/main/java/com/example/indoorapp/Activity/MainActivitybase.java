package com.example.indoorapp.Activity;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.indoorapp.R;
import com.hivemq.client.mqtt.mqtt3.Mqtt3Client;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
public class MainActivitybase extends AppCompatActivity {
    private Button buttn;
    private String msg;
    private EditText editTextUsuario;
    private static final String BROKER_URL = "ssl://afa8f56e4e124995bd12e5cc0605a191.s1.eu.hivemq.cloud:8883";
    private static final String CLIENT_ID = "android_client_001";
    private MqttHandler mqttHandler;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_activitybase);
       // buttn= findViewById(R.id.connectButton);
       // editTextUsuario=findViewById(R.id.statusText);
        buttn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String usuario = editTextUsuario.getText().toString();
                 msg = editTextUsuario.getText().toString();
                if (!usuario.isEmpty()) {
                    iniciarConexionMQTT(usuario);
                }
            }
        });
    }
    protected void onDestroy() {
        mqttHandler.disconnect();
        super.onDestroy();

    }
    private void publishMessage(String topic, String message){
        Toast.makeText(this, "Publishing message: " + message, Toast.LENGTH_SHORT).show();
        mqttHandler.publish(topic,message);
    }
    private void subscribeToTopic(String topic){
        Toast.makeText(this, "Subscribing to topic "+ topic, Toast.LENGTH_SHORT).show();
        mqttHandler.subscribe(topic);
    }


    private void iniciarConexionMQTT(String usuario) {
        String clusterUrl = "afa8f56e4e124995bd12e5cc0605a191.s1.eu.hivemq.cloud";
        int port = 8883;
        String username = "Oussama";
        String password = "Isimm2022";
        String clientId = usuario + System.currentTimeMillis();
        Log.e("Client ID: ", clientId);

        Mqtt3AsyncClient client = Mqtt3Client.builder()
                .serverHost(clusterUrl)
                .serverPort(port)
                .useSslWithDefaultConfig()
                .buildAsync();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            client.connectWith()
                    .simpleAuth()
                    .username(username)
                    .password(password.getBytes())
                    .applySimpleAuth()
                    .send()
                    .whenComplete((connAck, throwable) -> {
                        if (throwable != null) {
                            Log.v("MQTT", "ERROR CONECTUMARE");
                        } else {
                            // Configurar suscripciones o iniciar la publicación
                            suscribirATopicoUsuarios(usuario, client);
                            publicarMensajeATopico(usuario, client, msg.toString());
                        }
                    });
        }
    }

    private void suscribirATopicoUsuarios(String usuario, Mqtt3AsyncClient client) {
        String topicUsuarios = "robot/control";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            client.subscribeWith()
                    .topicFilter(topicUsuarios)
                    .callback(publish -> {
                        // Manejar los mensajes recibidos en el tópico de usuarios
                        byte[] payload = publish.getPayloadAsBytes();
                        String mensajeRecibido = new String(payload);
                        Log.e("Mensaje recibido", mensajeRecibido);
                    })
                    .send()
                    .whenComplete((subAck, throwable) -> {
                        if (throwable != null) {
                            // Manejar el fallo de suscripción MQTT
                        } else {
                            // Manejar la suscripción exitosa
                        }
                    });
        }
    }

    private void publicarMensajeATopico(String usuario, Mqtt3AsyncClient client, String mensaje) {
        String topicUsuario = "robot/control";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            client.publishWith()
                    .topic(topicUsuario)
                    .payload(mensaje.getBytes())
                    .send()
                    .whenComplete((publish, throwable) -> {
                        if (throwable != null) {
                            // Manejar el fallo de publicación MQTT

                            Log.e("Fallo de publicación", throwable.getMessage());
                        } else {
                            // Manejar la publicación exitosa, por ejemplo, registro o métricas
                            Log.e("Publicación exitosa", "He ingresado en el tópico! " + topicUsuario);
                        }
                    });
        }
    }
}
