package com.app.des;


import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.content.Context;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

public class EncryptActivity extends AppCompatActivity {

    private static final int PICK_FILE = 1001;
    private Uri pickedUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_encrypt);

        // initialize UI components
        Button btnPick = findViewById(R.id.btnPickFile);
        Button btnDo = findViewById(R.id.btnDoEncrypt);
        EditText etKey = findViewById(R.id.etKey);
        EditText etInput = findViewById(R.id.etPlain);
        TextView tvOutput = findViewById(R.id.tvOutput);

        // make the decrypted text selectable and copyable
        tvOutput.setTextIsSelectable(true);

        // when clicking on the decrypted text, copy to clipboard
        tvOutput.setOnClickListener(v -> {
            String text = tvOutput.getText().toString();
            if (!text.isEmpty()) {
                android.content.ClipboardManager clipboard =
                        (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", text);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
            }
        });

        // choose file button
        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); //open document
            i.addCategory(Intent.CATEGORY_OPENABLE); //only allow openable files
            i.setType("*/*"); //accept ant file type
            startActivityForResult(i, PICK_FILE);
        });

        //encrypt button
        btnDo.setOnClickListener(v -> {
            String key = etKey.getText().toString(); //get input key
            if (key.isBlank()) {
                Toast.makeText(this, "Please enter a key (the key cannot be empty)", Toast.LENGTH_SHORT).show();
                return;
            }

            byte[] inputBytes = null;
            String inputText = etInput.getText().toString(); //get input text from EditText

            try {
                if (!inputText.isBlank()) {
                    //if user typed plaintext in EditText, convert to bytes
                    inputBytes = inputText.getBytes("UTF-8");
                } else if (pickedUri != null) {
                    //if a file is picked, read its bytes
                    inputBytes = FileUtils.readAllBytes(this, pickedUri);
                } else {
                    Toast.makeText(this, "No input", Toast.LENGTH_SHORT).show();
                    return;
                }

                //encrypt
                byte[] cipher = DesEngine.encrypt(inputBytes, key);
                String base64 = FileUtils.toBase64(cipher);
                tvOutput.setText(base64);

                // optionally save to internal file
                FileUtils.saveBytes(this, "encrypted_" + System.currentTimeMillis() + ".bin", cipher);
                Toast.makeText(this, "Encrypted successful!", Toast.LENGTH_LONG).show();
            } catch (IOException e) {
                Toast.makeText(this, "Encrypt failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                e.printStackTrace();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    //handle result from file picker
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                pickedUri = uri; //store picked file URI
                String name = queryName(uri); //get file name
                TextView tvPicked = findViewById(R.id.tvPicked);
                tvPicked.setText("Picked: " + name);
            }
        }
    }

    // helper method to get the file name from URI
    private String queryName(Uri uri) {
        String name = "unknown";
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            try {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (cursor.moveToFirst()) {
                    name = cursor.getString(nameIndex); //get file name
                }
            } finally {
                cursor.close();
            }
        }
        return name;
    }
}
