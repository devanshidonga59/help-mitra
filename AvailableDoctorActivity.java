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

public class AvailableDoctorsActivity extends AppCompatActivity {

    private RecyclerView doctorsRecyclerView;
    private DoctorAdapter doctorAdapter;
    private List<Doctor> doctorList;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_doctors);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        doctorsRecyclerView = findViewById(R.id.doctorsRecyclerView);
        doctorsRecyclerView.setHasFixedSize(true);
        doctorsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        doctorList = new ArrayList<>();
        doctorAdapter = new DoctorAdapter(this, doctorList);
        doctorsRecyclerView.setAdapter(doctorAdapter);

        // --- Start of Diagnostic Code ---
        // Show the Project ID the app is connected to.
        String projectId = FirebaseApp.getInstance().getOptions().getProjectId();
        if (projectId != null) {
            Toast.makeText(this, "Connecting to Project ID: " + projectId, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Could not determine Firebase Project ID.", Toast.LENGTH_LONG).show();
        }
        // --- End of Diagnostic Code ---

        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                doctorList.clear();

                if (!dataSnapshot.exists()) {
                    Toast.makeText(AvailableDoctorsActivity.this, "The \'users\' node in this project is empty.", Toast.LENGTH_LONG).show();
                    return;
                }

                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    String profession = postSnapshot.child("profession").getValue(String.class);
                    if (Objects.equals(profession, "doctor")) {
                        String name = postSnapshot.child("name").getValue(String.class);
                        String experience = postSnapshot.child("experience").getValue(String.class);
                        String phone = postSnapshot.child("phone").getValue(String.class);
                        String availability = postSnapshot.child("availability").getValue(String.class);
                        if (availability == null) {
                            availability = "Availability not provided";
                        }

                        Doctor doctor = new Doctor(name, experience, phone, availability);
                        doctorList.add(doctor);
                    }
                }
                doctorAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(AvailableDoctorsActivity.this, "Database Error: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
