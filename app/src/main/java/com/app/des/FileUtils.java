package com.app.des;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class FileUtils {

    private FileUtils() {
        // private constructor to prevent instantiation
    }

    //read all bytes from a file specified by a URI
    public static byte[] readAllBytes(Context context, Uri uri) throws IOException {
        ContentResolver cr = context.getContentResolver();
        try (InputStream input = cr.openInputStream(uri)) {
            if (input == null) {
                throw new IOException("Unable to open InputStream for URI: " + uri.toString());
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] temp = new byte[4096];
            int read;
            while ((read = input.read(temp)) != -1) {
                buffer.write(temp, 0, read);
            }
            return buffer.toByteArray();
        }
    }

    // save byte array to internal app storage
    public static Uri saveBytes(Context context, String filename, byte[] data) throws IOException {
        try (FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE)) {
            fos.write(data);
        }
        return Uri.parse("file://" + context.getFilesDir() + "/" + filename);
    }

    // convert byte array to Base64 string
    public static String toBase64(byte[] data) {
        return Base64.encodeToString(data, Base64.NO_WRAP);
    }

    //convert Base64 string back to byte array
    public static byte[] fromBase64(String s) {
        return Base64.decode(s, Base64.DEFAULT);
    }
}

