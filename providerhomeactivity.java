package com.example.helpmitra;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProviderHomeActivity extends AppCompatActivity {

    private ImageView ivProfile;
    private RecyclerView rvBookings;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookingList;

    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_home);

        ivProfile = findViewById(R.id.ivProfile);
        rvBookings = findViewById(R.id.rvBookings);

        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference();

        ivProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProviderHomeActivity.this, ProviderProfileActivity.class));
            }
        });

        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        bookingList = new ArrayList<>();
        bookingAdapter = new BookingAdapter(this, bookingList);
        rvBookings.setAdapter(bookingAdapter);

        fetchBookings();
    }

    private void fetchBookings() {
        String providerId = mAuth.getCurrentUser().getUid();
        databaseReference.child("users").child(providerId).child("name").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String providerName = snapshot.getValue(String.class);
                if (providerName != null) {
                    databaseReference.child("bookings").orderByChild("providerName").equalTo(providerName).addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            bookingList.clear();
                            for (DataSnapshot bookingSnapshot : snapshot.getChildren()) {
                                Booking booking = bookingSnapshot.getValue(Booking.class);
                                if (booking != null && booking.getStatus().equals("pending")) {
                                    bookingList.add(booking);
                                }
                            }
                            bookingAdapter.notifyDataSetChanged();
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(ProviderHomeActivity.this, "Failed to fetch bookings: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProviderHomeActivity.this, "Failed to get provider name: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
