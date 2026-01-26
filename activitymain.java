package com.example.helpmitra;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                checkUserRole(user);
            } else {
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
                finish();
            }
        }, SPLASH_DELAY);
    }

    private void checkUserRole(FirebaseUser user) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(user.getUid());
        userRef.child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String role = dataSnapshot.getValue(String.class);
                if (role != null) {
                    if ("provider".equals(role)) {
                        startActivity(new Intent(MainActivity.this, ProviderHomeActivity.class));
                    } else {
                        startActivity(new Intent(MainActivity.this, CustomerHomeActivity.class));
                    }
                } else {
                    // If role is somehow null, go to role selection
                    startActivity(new Intent(MainActivity.this, RoleSelectionActivity.class));
                }
                finish();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // On error, default to registration screen for safety
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
                finish();
            }
        });
    }
}
