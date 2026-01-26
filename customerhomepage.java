package com.example.helpmitra;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CustomerHomeActivity extends AppCompatActivity {

    private TextView tvWelcomeMessage;
    private ImageView ivProfile;
    private User customer;
    private CardView cardDoctor;
    private CardView cardPlumber;
    private CardView cardElectricalWork;
    private CardView cardCarpenter;
    private CardView cardSecurityGuard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        tvWelcomeMessage = findViewById(R.id.tvWelcomeMessage);
        ivProfile = findViewById(R.id.ivProfile);
        cardDoctor = findViewById(R.id.cardDoctor);
        cardPlumber = findViewById(R.id.cardPlumber);
        cardElectricalWork = findViewById(R.id.cardElectricalWork);
        cardCarpenter = findViewById(R.id.cardCarpenter);
        cardSecurityGuard = findViewById(R.id.cardSecurityGuard);

        fetchCustomerName();

        ivProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerHomeActivity.this, CustomerProfileActivity.class);
                if (customer != null) {
                    intent.putExtra("customerName", customer.getName());
                    intent.putExtra("customerPhone", customer.getPhone());
                    intent.putExtra("customerAddress", customer.getAddress());
                }
                startActivity(intent);
            }
        });

        cardDoctor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerHomeActivity.this, AvailableDoctorsActivity.class);
                startActivity(intent);
            }
        });

        cardPlumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerHomeActivity.this, AvailablePlumbersActivity.class);
                startActivity(intent);
            }
        });

        cardElectricalWork.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerHomeActivity.this, AvailableElectriciansActivity.class);
                startActivity(intent);
            }
        });

        cardCarpenter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerHomeActivity.this, AvailableCarpentersActivity.class);
                startActivity(intent);
            }
        });

        cardSecurityGuard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CustomerHomeActivity.this, AvailableSecurityGuardsActivity.class);
                startActivity(intent);
            }
        });
    }

    private void fetchCustomerName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    customer = dataSnapshot.getValue(User.class);
                    if (customer != null) {
                        tvWelcomeMessage.setText("Welcome, " + customer.getName());
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Toast.makeText(CustomerHomeActivity.this, "Failed to load user data.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
