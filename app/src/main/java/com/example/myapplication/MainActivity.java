package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.databinding.ActivityMainBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements VisitAdapter.OnVisitClickListener {

    private ActivityMainBinding binding;
    private DatabaseReference databaseReference;
    private VisitAdapter adapter;
    private List<Visit> visitList;
    private static final String DATABASE_URL = "https://afmob-f99b3-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Configura a Toolbar
        setSupportActionBar(binding.toolbar);

        // Conecta usando a URL específica do seu banco
        databaseReference = FirebaseDatabase.getInstance(DATABASE_URL).getReference("visits");
        
        visitList = new ArrayList<>();
        adapter = new VisitAdapter(visitList, this);

        binding.recyclerViewVisits.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewVisits.setAdapter(adapter);

        binding.fabAddVisit.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddVisitActivity.class);
            startActivity(intent);
        });

        loadVisits();
    }

    private void loadVisits() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                visitList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Visit visit = postSnapshot.getValue(Visit.class);
                    if (visit != null) {
                        visitList.add(visit);
                    }
                }
                
                // Atualiza a visibilidade da mensagem de lista vazia
                if (visitList.isEmpty()) {
                    binding.textViewEmpty.setVisibility(View.VISIBLE);
                    binding.recyclerViewVisits.setVisibility(View.GONE);
                } else {
                    binding.textViewEmpty.setVisibility(View.GONE);
                    binding.recyclerViewVisits.setVisibility(View.VISIBLE);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Erro ao carregar: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onVisitClick(Visit visit) {
        Intent intent = new Intent(MainActivity.this, AddVisitActivity.class);
        intent.putExtra("visit", visit);
        startActivity(intent);
    }

    @Override
    public void onVisitLongClick(Visit visit) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir Visita")
                .setMessage("Deseja realmente excluir esta visita?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    databaseReference.child(visit.id).removeValue().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(MainActivity.this, "Visita excluída", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Não", null)
                .show();
    }
}
