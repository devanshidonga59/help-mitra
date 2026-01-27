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

public class AvailablePlumbersActivity extends AppCompatActivity {

    private RecyclerView plumbersRecyclerView;
    private PlumberAdapter plumberAdapter;
    private List<Plumber> plumberList;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_plumbers);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        plumbersRecyclerView = findViewById(R.id.plumbersRecyclerView);
        plumbersRecyclerView.setHasFixedSize(true);
        plumbersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        plumberList = new ArrayList<>();
        plumberAdapter = new PlumberAdapter(this, plumberList);
        plumbersRecyclerView.setAdapter(plumberAdapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("users");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                plumberList.clear();

                if (!dataSnapshot.exists()) {
                    Toast.makeText(AvailablePlumbersActivity.this, "The \'users\' node in this project is empty.", Toast.LENGTH_LONG).show();
                    return;
                }

                for (DataSnapshot postSnapshot : dataSnapshot.getChildren()) {
                    String profession = postSnapshot.child("profession").getValue(String.class);
                    if (Objects.equals(profession, "plumber")) {
                        String name = postSnapshot.child("name").getValue(String.class);
                        String experience = postSnapshot.child("experience").getValue(String.class);
                        String phone = postSnapshot.child("phone").getValue(String.class);
                        String availability = postSnapshot.child("availability").getValue(String.class);
                        if (availability == null) {
                            availability = "Availability not provided";
                        }

                        Plumber plumber = new Plumber(name, experience, phone, availability);
                        plumberList.add(plumber);
                    }
                }
                plumberAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(AvailablePlumbersActivity.this, "Database Error: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
