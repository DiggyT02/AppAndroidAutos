package com.example.appautos;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class Registro extends AppCompatActivity {

    EditText edtMarca, edtModelo, edtColor, edtPlaca;
    Button btnGuardar;

    private final String URL ="http://192.168.101.67:3000/vehiculos";//Constante

    RequestQueue requestqueue;//Cola pedido

    private void loadUI(){

        edtMarca = findViewById(R.id.edtMarca);
        edtModelo = findViewById(R.id.edtModelo);
        edtColor = findViewById(R.id.edtColor);
        edtPlaca = findViewById(R.id.edtPlaca);
        btnGuardar = findViewById(R.id.btnGuardar);

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        loadUI();

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //sendDataWS();
               if(formIsReady()){
                   showConfirmSave();
               }else{
                   Toast.makeText(getApplicationContext(), "Complete el formulario",Toast.LENGTH_SHORT).show();

               }
            }
        });
    }//OnCreate

    /**
     * Evalua si una cada de texto tiene datos, se requiere mensaje de error personalizado
     * @param editText
     * @param message
     * @return
     */
    private boolean editTextValidate(EditText   editText, String message){
        if(editText.getText().toString().trim().isEmpty()){
            editText.setError(message);
            editText.requestFocus();
            return false;
        }
        return true;
    }

    /**
     * Evalua si una caja de texto tiene datos.
     * @param editText
     * @return
     */
    private boolean editTextValidate(EditText   editText){
        if(editText.getText().toString().trim().isEmpty()){
            editText.setError("Obligatorio");
            editText.requestFocus();
            return false;
        }
        return true;
    }
    private boolean formIsReady(){
        //Validación de los campos que son obligatorios...
        //Se validó correctamente
        //if (edtMarca.getText().toString().trim().isEmpty()){edtMarca.setError("Obligatorio"); return false;}
        //if (edtModelo.getText().toString().trim().isEmpty()){return false;}
        //if (edtColor.getText().toString().trim().isEmpty()){return false;}
        //if (edtPlaca.getText().toString().trim().isEmpty()){return false;}
        if(         !editTextValidate(edtMarca) ||
                    !editTextValidate(edtModelo) ||
                    !editTextValidate(edtColor) ||
                    !editTextValidate(edtPlaca, "Requerido por el MTC")){
            return false;
        }
        return true;


    }

    private void showConfirmSave(){
        AlertDialog.Builder dialog = new AlertDialog.Builder(this);
        dialog.setTitle("Registro Vehicular");
        dialog.setMessage("¿Está seguro de registrar el vehículo?");
        dialog.setCancelable(false);
        dialog.setNegativeButton("Cancelar", null);
        dialog.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                sendDataWS();
            }
        });
        dialog.show();

    }

    private void sendDataWS(){
        //1. Habilitar el servicio
            requestqueue = Volley.newRequestQueue(this);

        //1.5 Para que este ENDPOINT / POST funcione, debemos preparar un JSON con los datos
        JSONObject jsonObject = new JSONObject();

        try {
            //El JSON recibe los datos de las cajas (EditText)
            jsonObject.put("marca", edtMarca.getText().toString());
            jsonObject.put("modelo", edtModelo.getText().toString());
            jsonObject.put("color", edtColor.getText().toString());
            jsonObject.put("placa", edtPlaca.getText().toString());

        }catch (Exception error){
            Log.e("Error JSON envío:", error.toString());
        }
        //2. Tipo de dato obtenido y parametro
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                URL,
                jsonObject,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        Log.d("ID obtenido:", jsonObject.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {

                    }
                }
        );
        //3. Envio
        requestqueue.add(jsonObjectRequest);
    }
}