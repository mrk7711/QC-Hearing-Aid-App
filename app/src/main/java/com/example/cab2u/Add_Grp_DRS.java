package com.example.cab2u;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class Add_Grp_DRS  extends AppCompatActivity {
    private EditText title_input, author_input, pages_input12, pages_input13;
    private Button add_button;

    private TextView t1,t2;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_grp_drs);
        title_input = findViewById(R.id.title_input);
        author_input = findViewById(R.id.author_input);
        pages_input12 = findViewById(R.id.pages_input12);
        pages_input13 = findViewById(R.id.pages_input13);
        add_button = findViewById(R.id.add_button);

        add_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long start = Long.parseLong(title_input.getText().toString().trim());
                long end = Long.parseLong(author_input.getText().toString().trim());
                for (long i = start; i <= end; i++) {
                    sendNumbersToServer(
                            String.valueOf(i),
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            "",
                            pages_input12.getText().toString().trim(),
                            pages_input13.getText().toString().trim()
                    );
                }
            }
        });
    }
    private void sendNumbersToServer(String serial, String max_ospl90, String hfa_ospl90, String fog, String ein, String current,
                                     String thd500, String thd800, String thd1600, String f1, String f2, String temp,String humidity,
                                     String producer, String qc_operator)
    {
        String url = "https://mohammadreza-karimi.ir/api/insert_numbers_dr1s.php";
        RequestQueue queue = Volley.newRequestQueue(this);
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("serial", serial);
            jsonBody.put("max_ospl90", max_ospl90);
            jsonBody.put("hfa_ospl90", hfa_ospl90);
            jsonBody.put("fog", fog);
            jsonBody.put("ein", ein);
            jsonBody.put("current", current);
            jsonBody.put("thd500", thd500);
            jsonBody.put("thd800", thd800);
            jsonBody.put("thd1600", thd1600);
            jsonBody.put("f1", f1);
            jsonBody.put("f2", f2);
            jsonBody.put("temp", temp);
            jsonBody.put("humidity", humidity);
            jsonBody.put("producer", producer);
            jsonBody.put("qc_operator", qc_operator);
            Log.d("JSON_TEST", jsonBody.toString());
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    Log.d("SERVER", "Response: " + response.toString());
                    Toast.makeText(this, "داده ها ثبت شدند", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("VOLLEY", "Error = " + error);

                    if (error.networkResponse != null) {

                        Log.e("VOLLEY",
                                "Status = " + error.networkResponse.statusCode);

                        try {

                            String response =
                                    new String(error.networkResponse.data, "UTF-8");

                            Log.e("VOLLEY", "Body = " + response);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
        queue.add(request);
    }
    private void checkSerial()
    {
        String Serial= title_input.getText().toString().trim();
        String prefix = Serial.substring(1,3);
        String product = "";
        switch(prefix )
        {
            case "118":
                product="DB1";
                break;
            case "110":
                product="DB1-S";
                break;
            case "218":
                product="DR1";
                break;
            case "210":
                product="DR1-S";
                break;
            default:
                product="AB1";
                return;
        }
    }
}