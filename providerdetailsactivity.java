package com.example.helpmitra;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class ProviderDetailsActivity extends AppCompatActivity {

    EditText etProviderName, etProfession, etExperience, etPhoneNumber, etAvailability;
    Button btnSaveProvider;

    DatabaseReference databaseReference;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // We now use the detailed layout for this activity
        setContentView(R.layout.activity_provider_details);

        etProviderName = findViewById(R.id.etProviderName);
        etProfession = findViewById(R.id.etProfession);
        etExperience = findViewById(R.id.etExperience);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etAvailability = findViewById(R.id.etAvailability);
        btnSaveProvider = findViewById(R.id.btnSaveProvider);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            // No user is signed in, this activity should not be here
            finish();
            return;
        }

        databaseReference = FirebaseDatabase.getInstance().getReference("users").child(user.getUid());

        btnSaveProvider.setOnClickListener(v -> saveProviderDetails());
    }

    private void saveProviderDetails() {
        String name = etProviderName.getText().toString().trim();
        String profession = etProfession.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String availability = etAvailability.getText().toString().trim();

        if (name.isEmpty() || profession.isEmpty() || experience.isEmpty() || phone.isEmpty() || availability.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> details = new HashMap<>();
        details.put("name", name);
        details.put("profession", profession);
        details.put("experience", experience);
        details.put("phone", phone);
        details.put("availability", availability);

        // We use updateChildren() to save the new fields without overwriting existing ones like 'role'
        databaseReference.updateChildren(details)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, ProviderHomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
