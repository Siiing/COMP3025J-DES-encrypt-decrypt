package com.app.des;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import android.util.Base64;

public class DesEngine {

    /**
     * Convert any-length key string into 8-byte DES key
     * If input key is less than 8 bytes, pad with zeros
     * @param key the input key string
     * @return 8-byte DES key
     * @throws Exception if encoding fails
     */
    private static byte[] getKeyBytes(String key) throws Exception {
        byte[] keyBytes = new byte[8]; //DES key must be 8 bytes
        byte[] inputBytes = key.getBytes("UTF-8");
        for (int i = 0; i < 8; i++) {
            if (i < inputBytes.length) {
                keyBytes[i] = inputBytes[i];
            } else {
                keyBytes[i] = 0;
            }
        }
        return keyBytes;
    }

    // encrypt
    public static byte[] encrypt(byte[] data, String key) throws Exception {
        DESKeySpec desKeySpec = new DESKeySpec(getKeyBytes(key));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        SecretKey secretKey = keyFactory.generateSecret(desKeySpec);

        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    // decrypt
    public static byte[] decrypt(byte[] data, String key) throws Exception {
        DESKeySpec desKeySpec = new DESKeySpec(getKeyBytes(key));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        SecretKey secretKey = keyFactory.generateSecret(desKeySpec);

        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey); // initialize cipher in decryption mode
        return cipher.doFinal(data); // decrypt data
    }

    //encrypt string and return Base64 encoded string
    public static String encryptToBase64(String plain, String key) throws Exception {
        byte[] enc = encrypt(plain.getBytes("UTF-8"), key);
        return Base64.encodeToString(enc, Base64.NO_WRAP); // encode to Base64 without line breaks
    }

    //decrypt Base64 encoded ciphertext to string
    public static String decryptFromBase64(String cipherBase64, String key) throws Exception {
        byte[] dec = Base64.decode(cipherBase64, Base64.DEFAULT); // decode Base64
        return new String(decrypt(dec, key), "UTF-8"); // decrypt and convert to UTF-8 string
    }

}
