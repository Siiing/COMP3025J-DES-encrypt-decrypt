package com.app.des;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnEncrypt = findViewById(R.id.btnEncrypt);
        Button btnDecrypt = findViewById(R.id.btnDecrypt);
        Button btnPerformance = findViewById(R.id.btnPerformance);

        btnEncrypt.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EncryptActivity.class);
            startActivity(intent);
        });

        btnDecrypt.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DecryptActivity.class);
            startActivity(intent);
        });

        btnPerformance.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PerformanceActivity.class);
            startActivity(intent);
        });
    }
}
