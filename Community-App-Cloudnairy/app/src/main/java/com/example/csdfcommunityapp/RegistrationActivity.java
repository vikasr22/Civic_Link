package com.example.csdfcommunityapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegistrationActivity extends AppCompatActivity {

    private EditText editTextName, editTextPhone, editTextEmail, editTextDate, editTextTime, editTextArea, editTextCrimeDetails;
    private Button buttonSubmit;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        editTextName = findViewById(R.id.editTextName);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextDate = findViewById(R.id.editTextDate);
        editTextTime = findViewById(R.id.editTextTime);
        editTextArea = findViewById(R.id.editTextArea);
        editTextCrimeDetails = findViewById(R.id.editTextCrimeDetails);
        buttonSubmit = findViewById(R.id.buttonSubmit);

        databaseReference = FirebaseDatabase.getInstance().getReference("Complaints");

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = editTextName.getText().toString().trim();
                String phone = editTextPhone.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();
                String date = editTextDate.getText().toString().trim();
                String time = editTextTime.getText().toString().trim();
                String area = editTextArea.getText().toString().trim();
                String crimeDetails = editTextCrimeDetails.getText().toString().trim();
                String status = "Complaint Registered";

                if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || date.isEmpty() || area.isEmpty() || crimeDetails.isEmpty()) {
                    Toast.makeText(RegistrationActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Firebase does not allow "." or "@" in keys, replace them
                String sanitizedEmail = email.replace(".", ",");

                ComplaintData complaintData = new ComplaintData(name, phone, email, date, time, area, crimeDetails, status);

                databaseReference.child(sanitizedEmail).setValue(complaintData)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(RegistrationActivity.this, "Complaint Registered Successfully", Toast.LENGTH_SHORT).show();

                            // Navigate to MapActivity after success
                            Intent intent = new Intent(RegistrationActivity.this, MapsActivity.class);
                            startActivity(intent);
                            finish(); // Close current activity
                        })
                        .addOnFailureListener(e -> Toast.makeText(RegistrationActivity.this, "Registration Failed", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
