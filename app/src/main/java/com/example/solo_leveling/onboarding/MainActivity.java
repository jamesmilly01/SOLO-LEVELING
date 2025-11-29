package com.example.solo_leveling.onboarding;

import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.solo_leveling.DashboardActivity;
import com.example.solo_leveling.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    FirebaseAuth auth;

    LinearLayout loginLayout, registerLayout;

    EditText loginEmail, loginPassword;
    Button btnLogin;

    EditText regFirstName, regLastName, regAge, regEmail, regPassword;
    Button btnRegister;

    TextView goToRegister, goToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();

        // 🔵 Already logged in? → Go to Dashboard
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            startActivity(new Intent(MainActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        // --- Layouts ---
        loginLayout = findViewById(R.id.loginLayout);
        registerLayout = findViewById(R.id.registerLayout);

        // --- Login UI ---
        loginEmail = findViewById(R.id.loginEmail);
        loginPassword = findViewById(R.id.loginPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // --- Register UI ---
        regFirstName = findViewById(R.id.regFirstName);
        regLastName = findViewById(R.id.regLastName);
        regAge = findViewById(R.id.regAge);
        regEmail = findViewById(R.id.regEmail);
        regPassword = findViewById(R.id.regPassword);
        btnRegister = findViewById(R.id.btnRegister);

        goToRegister = findViewById(R.id.goToRegister);
        goToLogin = findViewById(R.id.goToLogin);

        // Switch screens
        goToRegister.setOnClickListener(v -> {
            loginLayout.setVisibility(View.GONE);
            registerLayout.setVisibility(View.VISIBLE);
        });

        goToLogin.setOnClickListener(v -> {
            registerLayout.setVisibility(View.GONE);
            loginLayout.setVisibility(View.VISIBLE);
        });

        // LOGIN
        btnLogin.setOnClickListener(v -> {
            String email = loginEmail.getText().toString().trim();
            String pass = loginPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(MainActivity.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(MainActivity.this, "Logged in", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(MainActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        // REGISTER
        btnRegister.setOnClickListener(v -> {
            String fn = regFirstName.getText().toString().trim();
            String ln = regLastName.getText().toString().trim();
            String age = regAge.getText().toString().trim();
            String email = regEmail.getText().toString().trim();
            String pass = regPassword.getText().toString().trim();

            if (fn.isEmpty() || ln.isEmpty() || age.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(MainActivity.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            auth.createUserWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(MainActivity.this, "Account Created", Toast.LENGTH_SHORT).show();
                        } else {

                            Exception e = task.getException();
                            if (e != null) {
                                Log.e("FIREBASE_REG", "Registration failed: ", e);
                                Toast.makeText(MainActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(MainActivity.this, "Unknown Error", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

        });
    }
}
