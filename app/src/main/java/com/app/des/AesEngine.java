package com.app.des;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import android.util.Base64;
import java.security.SecureRandom;

public class AesEngine {

    /**
     * Generate AES key (16 bytes = 128 bits)
     * Can also support 24 bytes (192 bits) or 32 bytes (256 bits)
     */
    public static byte[] generateKey() {
        byte[] key = new byte[16]; // AES-128
        new SecureRandom().nextBytes(key);
        return key;
    }

    /**
     * Generates an AES key from a string
     * If the string is shorter than 16 bytes, pads with zeros
     * If the string is longer than 16 bytes, takes the first 16 bytes
     */
    private static byte[] getKeyBytes(String key) throws Exception {
        byte[] keyBytes = new byte[16];
        byte[] inputBytes = key.getBytes("UTF-8");
        for (int i = 0; i < 16; i++) {
            if (i < inputBytes.length) {
                keyBytes[i] = inputBytes[i];
            } else {
                keyBytes[i] = 0;
            }
        }
        return keyBytes;
    }

    //encrypt
    public static byte[] encrypt(byte[] data, String key) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(getKeyBytes(key), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    //decrypt
    public static byte[] decrypt(byte[] data, String key) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(getKeyBytes(key), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    //encrypt string and return Base 64
    public static String encryptToBase64(String plain, String key) throws Exception {
        byte[] enc = encrypt(plain.getBytes("UTF-8"), key);
        return Base64.encodeToString(enc, Base64.NO_WRAP);
    }

    // decrypt string Base64
    public static String decryptFromBase64(String cipherBase64, String key) throws Exception {
        byte[] dec = Base64.decode(cipherBase64, Base64.DEFAULT);
        return new String(decrypt(dec, key), "UTF-8");
    }

}