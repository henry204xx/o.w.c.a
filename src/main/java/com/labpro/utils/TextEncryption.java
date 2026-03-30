package com.labpro.utils;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class TextEncryption {
    // Pakai mode CBC agar lebih aman
    private static final String AES_KEY = "kelompokxxiuhuyy"; // 16 karakter
    private static final String AES_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final int IV_LENGTH = 16;

    public static String aesEncrypt(String plainText) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            SecretKeySpec keySpec = new SecretKeySpec(AES_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // Gabungkan IV + ciphertext
            byte[] ivAndEncrypted = new byte[IV_LENGTH + encrypted.length];
            System.arraycopy(iv, 0, ivAndEncrypted, 0, IV_LENGTH);
            System.arraycopy(encrypted, 0, ivAndEncrypted, IV_LENGTH, encrypted.length);

            return Base64.getEncoder().encodeToString(ivAndEncrypted);
        } catch (Exception e) {
            throw new RuntimeException("AES encryption error", e);
        }
    }

    public static String aesDecrypt(String encryptedText) {
        try {
            byte[] ivAndEncrypted = Base64.getDecoder().decode(encryptedText);

            byte[] iv = Arrays.copyOfRange(ivAndEncrypted, 0, IV_LENGTH);
            byte[] encrypted = Arrays.copyOfRange(ivAndEncrypted, IV_LENGTH, ivAndEncrypted.length);

            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            SecretKeySpec keySpec = new SecretKeySpec(AES_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("AES decryption error", e);
        }
    }

    //testing
    public static void main(String[] args) {
        String originalText = "pass2";
        String encryptedText = aesEncrypt(originalText);
        String decryptedText = aesDecrypt(encryptedText);

        System.out.println("Original: " + originalText);
        System.out.println("Encrypted: " + encryptedText);
        System.out.println("Decrypted: " + decryptedText);
    }
}
