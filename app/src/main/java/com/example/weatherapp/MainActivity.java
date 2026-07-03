package com.example.weatherapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private EditText etCity;
    private Button btnSearch;
    private TextView tempOutput;
    private TextView minTempOutput;
    private TextView maxTempOutput;
    private TextView humidityOutput;
    private TextView conditionOutput; // Corrected spelling

    private final String API_KEY = "5f81ccb67da647b088f2f8de6309a80b";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCity = findViewById(R.id.etCity);
        btnSearch = findViewById(R.id.btnSearch);
        tempOutput = findViewById(R.id.tempOutput);
        minTempOutput = findViewById(R.id.minTempOutput);
        maxTempOutput = findViewById(R.id.maxTempOutput);
        humidityOutput = findViewById(R.id.humidityOutput);
        conditionOutput = findViewById(R.id.conditionOutput);

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = etCity.getText().toString().trim();
                if (!city.isEmpty()) {
                    getWeatherData(city);
                } else {
                    Toast.makeText(MainActivity.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void getWeatherData(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric";

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONObject mainObject = response.getJSONObject("main");
                            double temp = mainObject.getDouble("temp");
                            double minTemp = mainObject.getDouble("temp_min");
                            double maxTemp = mainObject.getDouble("temp_max");
                            int humidity = mainObject.getInt("humidity");

                            JSONArray weatherArray = response.getJSONArray("weather");
                            JSONObject weatherObject = weatherArray.getJSONObject(0);
                            String description = weatherObject.getString("description");

                            String resultTemp = temp + "°C";
                            String resultMinTemp = "Min:\n" + minTemp + "°C";
                            String resultMaxTemp = "Max:\n" + maxTemp + "°C";
                            String resultHum = "Humidity: " + humidity + "%";
                            String resultCond = "Condition: " + description;

                            tempOutput.setText(resultTemp);
                            minTempOutput.setText(resultMinTemp);
                            maxTempOutput.setText(resultMaxTemp);
                            humidityOutput.setText(resultHum);
                            conditionOutput.setText(resultCond);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            tempOutput.setText("Error parsing data.");
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                tempOutput.setText("City not found or network error.");
                Toast.makeText(MainActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
            }
        });

        queue.add(jsonObjectRequest);
    }
}