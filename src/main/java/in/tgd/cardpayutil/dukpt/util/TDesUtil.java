package in.tgd.cardpayutil.dukpt.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;


public class TDesUtil {

    private static final String ALGORITHM = "DESede";
    private static final String ECB_TRANSFORMATION = "DESede/ECB/NoPadding";
    private static final String CBC_TRANSFORMATION = "DESede/CBC/NoPadding";

    private TDesUtil(){}

    /**
     * Ensures the key is 24 bytes for the DESede provider.
     * 8 bytes  -> K1,K1,K1 (Single DES compatibility)
     * 16 bytes -> K1,K2,K1 (2-Key TDES)
     * 24 bytes -> K1,K2,K3 (3-Key TDES)
     */
    public static byte[] formatKey(byte[] key) {
        if (key == null) return null;

        if (key.length == 24) {
            return key; // Already 3-key TDES
        }

        byte[] extendedKey = new byte[24];
        if (key.length == 8) {
            System.arraycopy(key, 0, extendedKey, 0, 8);
            System.arraycopy(key, 0, extendedKey, 8, 8);
            System.arraycopy(key, 0, extendedKey, 16, 8);
        } else if (key.length == 16) {
            System.arraycopy(key, 0, extendedKey, 0, 16);
            System.arraycopy(key, 0, extendedKey, 16, 8);
        } else {
            throw new IllegalArgumentException("Invalid key length: " + key.length + ". Must be 8, 16, or 24 bytes.");
        }
        return extendedKey;
    }

    // --- ECB Methods ---

    public static byte[] encryptECB(byte[] data, byte[] key) throws Exception {
        SecretKey secretKey = new SecretKeySpec(formatKey(key), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ECB_TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    public static byte[] decryptECB(byte[] encryptedData, byte[] key) throws Exception {
        SecretKey secretKey = new SecretKeySpec(formatKey(key), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ECB_TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        return cipher.doFinal(encryptedData);
    }

    // --- CBC Methods ---

    public static byte[] encryptCBC(byte[] data, byte[] key, byte[] iv) throws Exception {
        // Normalize key to 24 bytes
        SecretKey secretKey = new SecretKeySpec(formatKey(key), ALGORITHM);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance(CBC_TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
        return cipher.doFinal(data);
    }

    public static byte[] decryptCBC(byte[] encryptedData, byte[] key, byte[] iv) throws Exception {
        // Normalize key to 24 bytes
        SecretKey secretKey = new SecretKeySpec(formatKey(key), ALGORITHM);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance(CBC_TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        return cipher.doFinal(encryptedData);
    }
}
