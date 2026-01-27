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

public class AvailableElectriciansActivity extends AppCompatActivity {

    private RecyclerView electriciansRecyclerView;
    private ElectricianAdapter electricianAdapter;
    private List<Electrician> electricianList;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_electricians);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        electriciansRecyclerView = findViewById(R.id.electriciansRecyclerView);
        electriciansRecyclerView.setHasFixedSize(true);
        electriciansRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        electricianList = new ArrayList<>();
        electricianAdapter = new ElectricianAdapter(this, electricianList);
        electriciansRecyclerView.setAdapter(electricianAdapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                electricianList.clear();

                if (!dataSnapshot.exists()) {
                    Toast.makeText(AvailableElectriciansActivity.this, "The \'users\' node in this project is empty.", Toast.LENGTH_LONG).show();
                    return;
                }

                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    String profession = postSnapshot.child("profession").getValue(String.class);
                    if (Objects.equals(profession, "Electrical Work")) {
                        String name = postSnapshot.child("name").getValue(String.class);
                        String experience = postSnapshot.child("experience").getValue(String.class);
                        String phone = postSnapshot.child("phone").getValue(String.class);
                        String availability = postSnapshot.child("availability").getValue(String.class);
                        if (availability == null) {
                            availability = "Availability not provided";
                        }

                        Electrician electrician = new Electrician(name, experience, phone, availability);
                        electricianList.add(electrician);
                    }
                }
                if (electricianList.isEmpty()) {
                    Toast.makeText(AvailableElectriciansActivity.this, "No electricians found.", Toast.LENGTH_SHORT).show();
                }
                electricianAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(AvailableElectriciansActivity.this, "Database Error: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
