package com.app.des;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;

public class DecryptActivity extends AppCompatActivity {

    private static final int PICK_FILE = 1002;
    private Uri pickedUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_decrypt);

        // initialize UI components
        Button btnPick = findViewById(R.id.btnPickFileD);
        Button btnDo = findViewById(R.id.btnDoDecrypt);
        EditText etKey = findViewById(R.id.etKeyD);
        EditText etInput = findViewById(R.id.etCipher);
        TextView tvOutput = findViewById(R.id.tvOutputD);

        // make the decrypted text selectable and copyable
        tvOutput.setTextIsSelectable(true);
        tvOutput.setClickable(true);
        tvOutput.setFocusable(true);

        // when clicking on the decrypted text, copy to clipboard
        tvOutput.setOnClickListener(v -> {
            String text = tvOutput.getText().toString();
            if (!text.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
            }
        });

        // choose file button
        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, PICK_FILE);
        });

        // decrypt button
        btnDo.setOnClickListener(v -> {
            String key = etKey.getText().toString().trim();
            if (key.isEmpty()) {
                Toast.makeText(this, "Please enter a key (the key cannot be empty)", Toast.LENGTH_SHORT).show();
                return;
            }

            byte[] cipherBytes;
            String inputText = etInput.getText().toString().trim();

            try {
                if (!inputText.isEmpty()) {
                    // if user typed Base64 ciphertext, decode it
                    cipherBytes = FileUtils.fromBase64(inputText);
                } else if (pickedUri != null) {
                    // read content from the file
                    byte[] fileBytes = FileUtils.readAllBytes(this, pickedUri);

                    // determine if the file content is Base64 string
                    String fileContent = new String(fileBytes, StandardCharsets.UTF_8).trim();

                    if (fileContent.matches("^[A-Za-z0-9+/=\\r\\n]+$")) {
                        //if it looks like Base 64, decode
                        cipherBytes = FileUtils.fromBase64(fileContent);
                    } else {
                        //if not, decrypt as raw binary ciphertext
                        cipherBytes = fileBytes;
                    }
                } else {
                    Toast.makeText(this, "No input", Toast.LENGTH_SHORT).show();
                    return;
                }

                // decrypt
                byte[] plain = DesEngine.decrypt(cipherBytes, key);
                String outText = new String(plain, StandardCharsets.UTF_8);
                tvOutput.setText(outText);
                Toast.makeText(this, "Decryption successful!", Toast.LENGTH_LONG).show();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Decrypt failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // get the filename
    private String queryName(Uri uri) {
        String name = "unknown";
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            try {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (cursor.moveToFirst()) {
                    name = cursor.getString(nameIndex);
                }
            } finally {
                cursor.close();
            }
        }
        return name;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                pickedUri = uri;
                String name = queryName(uri);
                TextView tvPicked = findViewById(R.id.tvPickedD);
                tvPicked.setText("Picked: " + name);
            }
        }
    }
}
