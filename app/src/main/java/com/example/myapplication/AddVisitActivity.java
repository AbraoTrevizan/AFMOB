package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.myapplication.databinding.ActivityAddVisitBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AddVisitActivity extends AppCompatActivity {

    private ActivityAddVisitBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private DatabaseReference databaseReference;
    private WeatherService weatherService;
    
    private double currentLat, currentLon, currentTemp;
    private String currentCondition;
    private Visit editingVisit;
    private final String[] categories = {"Estudo", "Lazer", "Trabalho", "Alimentação", "Turismo", "Outro"};
    private static final String DATABASE_URL = "https://afmob-f99b3-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddVisitBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        // Usando a URL específica para garantir conexão
        databaseReference = FirebaseDatabase.getInstance(DATABASE_URL).getReference("visits");

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        weatherService = retrofit.create(WeatherService.class);

        setupSpinner();

        editingVisit = (Visit) getIntent().getSerializableExtra("visit");
        if (editingVisit != null) {
            setTitle("Editar Visita");
            fillData(editingVisit);
        } else {
            setTitle("Nova Visita");
            getLocationAndWeather();
        }

        binding.buttonSave.setOnClickListener(v -> saveVisit());
        binding.buttonUpdateLocation.setOnClickListener(v -> getLocationAndWeather());
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(adapter);
    }

    private void fillData(Visit visit) {
        binding.editTextTitle.setText(visit.title);
        binding.editTextDescription.setText(visit.description);
        binding.checkBoxFavorite.setChecked(visit.favorite);
        
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(visit.category)) {
                binding.spinnerCategory.setSelection(i);
                break;
            }
        }

        currentLat = visit.latitude;
        currentLon = visit.longitude;
        currentTemp = visit.temperature;
        currentCondition = visit.weatherCondition;
        updateWeatherUI();
    }

    private void getLocationAndWeather() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        binding.textViewWeatherPreview.setText("Obtendo localização...");
        
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        currentLat = location.getLatitude();
                        currentLon = location.getLongitude();
                        fetchWeather(currentLat, currentLon);
                    } else {
                        binding.textViewWeatherPreview.setText("Erro ao obter localização.");
                        Toast.makeText(this, "Não foi possível obter a localização", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchWeather(double lat, double lon) {
        binding.textViewWeatherPreview.setText("Buscando clima...");
        weatherService.getCurrentWeather(lat, lon, true).enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentTemp = response.body().currentWeather.temperature;
                    currentCondition = getWeatherDescription(response.body().currentWeather.weatherCode);
                    updateWeatherUI();
                } else {
                    binding.textViewWeatherPreview.setText("Erro na API de clima.");
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                binding.textViewWeatherPreview.setText("Erro de conexão com API.");
                Toast.makeText(AddVisitActivity.this, "Erro ao buscar clima", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateWeatherUI() {
        binding.textViewWeatherPreview.setText(String.format(Locale.getDefault(), 
            "Localização: %.4f, %.4f\nClima: %.1f°C - %s", 
            currentLat, currentLon, currentTemp, currentCondition));
    }

    private String getWeatherDescription(int code) {
        if (code == 0) return "Céu Limpo";
        if (code <= 3) return "Parcialmente Nublado";
        if (code <= 48) return "Nevoeiro";
        if (code <= 67) return "Chuva";
        if (code <= 77) return "Neve";
        if (code <= 82) return "Pancadas de Chuva";
        return "Tempestade";
    }

    private void saveVisit() {
        String title = binding.editTextTitle.getText().toString();
        String description = binding.editTextDescription.getText().toString();
        String category = binding.spinnerCategory.getSelectedItem().toString();
        boolean favorite = binding.checkBoxFavorite.isChecked();
        
        String date = (editingVisit != null) ? editingVisit.date : 
            new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        if (title.isEmpty()) {
            binding.editTextTitle.setError("Obrigatório");
            return;
        }

        if (currentCondition == null) {
            Toast.makeText(this, "Aguarde a obtenção do clima", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = (editingVisit != null) ? editingVisit.id : databaseReference.push().getKey();
        Visit visit = new Visit(id, title, description, date, category, currentLat, currentLon, currentTemp, currentCondition, favorite);

        if (id != null) {
            databaseReference.child(id).setValue(visit).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Visita salva com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Erro ao salvar no Firebase", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLocationAndWeather();
        } else {
            Toast.makeText(this, "Permissão de localização negada", Toast.LENGTH_SHORT).show();
        }
    }
}
