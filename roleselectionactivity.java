package com.example.helpmitra;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RoleSelectionActivity extends AppCompatActivity {

    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        mDatabase = FirebaseDatabase.getInstance().getReference();

        Button btnProvider = findViewById(R.id.btnSelectProvider);
        Button btnCustomer = findViewById(R.id.btnSelectCustomer);

        btnProvider.setOnClickListener(v -> selectRole("provider"));
        btnCustomer.setOnClickListener(v -> selectRole("customer"));
    }

    private void selectRole(String role) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            mDatabase.child("users").child(user.getUid()).child("role").setValue(role)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Role selected: " + role, Toast.LENGTH_SHORT).show();
                    if ("provider".equals(role)) {
                        startActivity(new Intent(this, ProviderDetailsActivity.class));
                    } else {
                        startActivity(new Intent(this, CustomerDetailsActivity.class));
                    }
                    finish();
                })
                .addOnFailureListener(e -> 
                    Toast.makeText(this, "Failed to save role.", Toast.LENGTH_SHORT).show());
        }
    }
}
