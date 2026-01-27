package com.example.helpmitra;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AvailableCarpentersActivity extends AppCompatActivity {

    private RecyclerView carpentersRecyclerView;
    private CarpenterAdapter carpenterAdapter;
    private List<Carpenter> carpenterList;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_carpenters);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        carpentersRecyclerView = findViewById(R.id.carpentersRecyclerView);
        carpentersRecyclerView.setHasFixedSize(true);
        carpentersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        carpenterList = new ArrayList<>();
        carpenterAdapter = new CarpenterAdapter(this, carpenterList);
        carpentersRecyclerView.setAdapter(carpenterAdapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                carpenterList.clear();

                if (!dataSnapshot.exists()) {
                    Toast.makeText(AvailableCarpentersActivity.this, "The \'users\' node in this project is empty.", Toast.LENGTH_LONG).show();
                    return;
                }

                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    String profession = postSnapshot.child("profession").getValue(String.class);
                    if (Objects.equals(profession, "Carpenter")) {
                        String name = postSnapshot.child("name").getValue(String.class);
                        String experience = postSnapshot.child("experience").getValue(String.class);
                        String phone = postSnapshot.child("phone").getValue(String.class);
                        String availability = postSnapshot.child("availability").getValue(String.class);
                        if (availability == null) {
                            availability = "Availability not provided";
                        }

                        Carpenter carpenter = new Carpenter(name, experience, phone, availability);
                        carpenterList.add(carpenter);
                    }
                }
                if (carpenterList.isEmpty()) {
                    Toast.makeText(AvailableCarpentersActivity.this, "No carpenters found.", Toast.LENGTH_SHORT).show();
                }
                carpenterAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(AvailableCarpentersActivity.this, "Database Error: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
