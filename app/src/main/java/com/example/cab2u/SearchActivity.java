package com.example.cab2u;

import androidx.appcompat.app.AppCompatActivity;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class SearchActivity extends AppCompatActivity {

    EditText serial_input;
    Button search_button;

    TextView product_text;
    TextView producer_text;
    TextView qc_text;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        serial_input = findViewById(R.id.serial_input);
        search_button = findViewById(R.id.search_button);

        product_text = findViewById(R.id.product_text);
        producer_text = findViewById(R.id.producer_text);
        qc_text = findViewById(R.id.qc_text);

        search_button.setOnClickListener(v -> {

            String serial = serial_input.getText().toString().trim();

            if (serial.isEmpty()) {
                Toast.makeText(this,
                        "Serial Number را وارد کنید",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            searchSerial(serial);
        });
    }

    private void searchSerial(String serial) {

        // ✅ مهم: encode کردن سریال
        String url =
                "https://mohammadreza-karimi.ir/api/search_serial.php?serial="
                        + Uri.encode(serial);

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {

                    try {

                        Log.d("SEARCH_RESPONSE", response.toString());

                        String status = response.optString("status", "error");

                        if ("ok".equals(status)) {

                            String table = response.optString("table", "-");
                            String producer = response.optString("producer", "-");
                            String qc = response.optString("qc_operator", "-");
                            switch (table){
                                case "numbers_ab1":
                                    table="AB1";
                                    break;
                                case "numbers_db1":
                                    table="DB1";
                                    break;
                                case "numbers_db1s":
                                    table="DB1-S";
                                    break;
                                case "numbers_dr1":
                                    table="DR1";
                                    break;
                                case "numbers_dr1s":
                                    table="DR1-S";
                                    break;
                            }
                            product_text.setText("Product : " + table);
                            producer_text.setText("Producer : " + producer);
                            qc_text.setText("QC Operator : " + qc);

                        } else {

                            product_text.setText("Product : -");
                            producer_text.setText("Producer : -");
                            qc_text.setText("QC Operator : -");

                            Toast.makeText(
                                    SearchActivity.this,
                                    "Serial Not Found",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(
                                SearchActivity.this,
                                "Parse Error",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                },

                error -> {
                    Log.e("VOLLEY_ERROR", error.toString());

                    Toast.makeText(
                            SearchActivity.this,
                            "Network Error",
                            Toast.LENGTH_LONG
                    ).show();
                }
        );

        queue.add(request);
    }
}