package com.example.appautos;

import android.os.Bundle;
import android.util.Log;
import android.view.PixelCopy;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class Listar extends AppCompatActivity {

    ListView lstVehiculos;//Contenedor donde será renderizado los datos
    private final String URL ="http://192.168.101.67:3000/vehiculos";//Constante

    RequestQueue requestqueue;//Cola pedido


    private void loadUI(){

        lstVehiculos = findViewById(R.id.lstVehiculos);

    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        loadUI();
        getData();// Acceder a los datos del servicio - "GET"
    }

    private void getData() {
        //1. Habilitar canal de comunicación
        requestqueue = Volley.newRequestQueue(this);

        //2.¿Qué tipo de dato espero obtener?
        //Opciones => Objeto JSON,->'Arreglo'<-, Text, Binario(JPG)
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                URL,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray jsonArray) {
                        Log.d("Datos Recibidos:", jsonArray.toString());
                        renderData(jsonArray);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("Error WS:", volleyError.toString());

                    }
                }
        );

        //3. Enviar la solicitud
        requestqueue.add(jsonArrayRequest);

    }

    /**
     * Este metodo renderiza los datos obtenidos por el Web Service en ListView
     */

    private void renderData(JSONArray vehiculos){
        try {
            ArrayAdapter arrayAdapter;
            ArrayList<String> listaVehiculos = new ArrayList<>();

            for(int i = 0; i < vehiculos.length(); i++){
                JSONObject jsonObject = vehiculos.getJSONObject(i);
                listaVehiculos.add(jsonObject.getString("marca") + " " + jsonObject.getString("modelo") + " (" + jsonObject.getString("placa") + ")" );
            }

            //El adaptador recibe la lista y coloca cada elemento uno debajo de otro
            arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, listaVehiculos);
            lstVehiculos.setAdapter(arrayAdapter);

        }catch(Exception error){
            Log.e("Error en el JSON recibido:", error.toString());
        }
    }
}