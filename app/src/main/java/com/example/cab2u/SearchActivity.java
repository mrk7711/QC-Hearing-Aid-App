package com.example.cab2u;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import java.util.Calendar;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.OutputStream;


import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;

public class SearchActivity extends AppCompatActivity {

    EditText serial_input;
    EditText buyer_input;
    EditText date_input;

    Button search_button;
    Button save_button;
    Button export_button;

    TextView product_text;
    TextView producer_text;
    TextView qc_text;

    String currentTable = "";
    String showTable = "";
    String currentProducer = "";
    String currentQC = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        serial_input = findViewById(R.id.serial_input);
        buyer_input = findViewById(R.id.buyer_input);
        date_input = findViewById(R.id.date_input);

        search_button = findViewById(R.id.search_button);
        save_button = findViewById(R.id.save_button);
        export_button = findViewById(R.id.export_button);

        product_text = findViewById(R.id.product_text);
        producer_text = findViewById(R.id.producer_text);
        qc_text = findViewById(R.id.qc_text);
        search_button.setOnClickListener(v -> {

            String serial =
                    serial_input.getText().toString().trim();

            if(serial.isEmpty()){

                Toast.makeText(
                        this,
                        "Enter Serial Number",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            searchSerial(serial);
        });

        save_button.setOnClickListener(v -> {

            saveSale();
        });

        export_button.setOnClickListener(v -> {

            exportCSV();
        });

        date_input.setOnClickListener(v -> {

            Calendar calendar =
                    Calendar.getInstance();

            int year =
                    calendar.get(Calendar.YEAR);

            int month =
                    calendar.get(Calendar.MONTH);

            int day =
                    calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            SearchActivity.this,

                            (view, selectedYear,
                             selectedMonth,
                             selectedDay) -> {

                                String date =
                                        selectedYear + "-" +
                                                (selectedMonth + 1) + "-" +
                                                selectedDay;
                                date_input.setText(date);

                            },
                            year,
                            month,
                            day
                    );
            datePickerDialog.show();
        });
    }

    private void searchSerial(String serial) {

        String url =
                "https://mohammadreza-karimi.ir/api/search_serial.php?serial="
                        + Uri.encode(serial);

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        url,
                        null,

                        response -> {

                            try {

                                String status =
                                        response.optString("status");

                                if(status.equals("ok")){

                                    currentTable =
                                            response.optString("table");

                                    currentProducer =
                                            response.optString("producer");

                                    currentQC =
                                            response.optString("qc_operator");

                                    showTable =
                                            currentTable;

                                    switch (currentTable){

                                        case "numbers_ab1":
                                            showTable = "AB1";
                                            break;

                                        case "numbers_db1":
                                            showTable = "DB1";
                                            break;

                                        case "numbers_db1s":
                                            showTable = "DB1-S";
                                            break;

                                        case "numbers_dr1":
                                            showTable = "DR1";
                                            break;

                                        case "numbers_dr1s":
                                            showTable = "DR1-S";
                                            break;
                                    }

                                    product_text.setText(
                                            "Product : " + showTable);

                                    producer_text.setText(
                                            "Producer : " + currentProducer);

                                    qc_text.setText(
                                            "QC Operator : " + currentQC);

                                } else {

                                    Toast.makeText(
                                            this,
                                            "Serial Not Found",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }

                            }
                            catch (Exception e){

                                e.printStackTrace();
                            }

                        },

                        error -> Toast.makeText(
                                this,
                                error.toString(),
                                Toast.LENGTH_LONG
                        ).show()
                );

        queue.add(request);
    }

    private void saveSale(){

        try {

            String serial =
                    serial_input.getText().toString().trim();

            String buyer =
                    buyer_input.getText().toString().trim();

            String date =
                    date_input.getText().toString().trim();

            JSONObject jsonBody =
                    new JSONObject();

            jsonBody.put("serial", serial);
            jsonBody.put("product", showTable);
            jsonBody.put("producer", currentProducer);
            jsonBody.put("qc_operator", currentQC);
            jsonBody.put("buyer_name", buyer);
            jsonBody.put("exit_date", date);

            String url =
                    "https://mohammadreza-karimi.ir/api/insert_sale.php";

            RequestQueue queue =
                    Volley.newRequestQueue(this);

            JsonObjectRequest request =
                    new JsonObjectRequest(
                            Request.Method.POST,
                            url,
                            jsonBody,

                            response -> Toast.makeText(
                                    this,
                                    "Saved",
                                    Toast.LENGTH_SHORT
                            ).show(),

                            error -> Toast.makeText(
                                    this,
                                    error.toString(),
                                    Toast.LENGTH_LONG
                            ).show()
                    );

            queue.add(request);

        }
        catch (Exception e){

            e.printStackTrace();
        }
    }


    private void exportCSV() {

        String url =
                "https://mohammadreza-karimi.ir/api/read_sale.php";

        RequestQueue queue =
                Volley.newRequestQueue(this);

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        url,
                        null,

                        response -> {

                            try {

                                JSONArray data =
                                        response.getJSONArray("data");

                                StringBuilder csvText =
                                        new StringBuilder();

                                csvText.append(
                                        "Serial,Product,Producer,QC Operator,Buyer,Exit Date\n"
                                );

                                for (int i = 0; i < data.length(); i++) {

                                    JSONObject obj =
                                            data.getJSONObject(i);

                                    csvText.append(
                                            obj.optString("serial")
                                    ).append(",");

                                    csvText.append(
                                            obj.optString("product")
                                    ).append(",");

                                    csvText.append(
                                            obj.optString("producer")
                                    ).append(",");

                                    csvText.append(
                                            obj.optString("qc_operator")
                                    ).append(",");

                                    csvText.append(
                                            obj.optString("buyer_name")
                                    ).append(",");

                                    csvText.append(
                                            obj.optString("exit_date")
                                    ).append("\n");
                                }

                                ContentValues values =
                                        new ContentValues();

                                values.put(
                                        MediaStore.Downloads.DISPLAY_NAME,
                                        "sales_report.csv"
                                );

                                values.put(
                                        MediaStore.Downloads.MIME_TYPE,
                                        "text/csv"
                                );

                                values.put(
                                        MediaStore.Downloads.RELATIVE_PATH,
                                        Environment.DIRECTORY_DOWNLOADS
                                );

                                Uri uri =
                                        null;
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                                    uri = getContentResolver().insert(
                                            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                            values
                                    );
                                }

                                if (uri == null) {

                                    Toast.makeText(
                                            SearchActivity.this,
                                            "File Create Error",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }

                                OutputStream outputStream =
                                        getContentResolver()
                                                .openOutputStream(uri);

                                outputStream.write(
                                        csvText.toString().getBytes()
                                );

                                outputStream.flush();
                                outputStream.close();

                                Toast.makeText(
                                        SearchActivity.this,
                                        "CSV Saved In Downloads",
                                        Toast.LENGTH_LONG
                                ).show();

                            } catch (Exception e) {

                                e.printStackTrace();

                                Toast.makeText(
                                        SearchActivity.this,
                                        e.toString(),
                                        Toast.LENGTH_LONG
                                ).show();
                            }

                        },

                        error -> {

                            error.printStackTrace();

                            Toast.makeText(
                                    SearchActivity.this,
                                    error.toString(),
                                    Toast.LENGTH_LONG
                            ).show();
                        });

        queue.add(request);
    }
}

