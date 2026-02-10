package in.tgd.cardpayutil.dukpt.util;

import java.math.BigInteger;
import java.nio.ByteBuffer;

public class KsnUtil {

    // AES KSN is 12 bytes.
    // Layout: [KSI (5 bytes)] [Device ID (4 bytes)] [Counter (3 bytes)]
    private static final int KSN_BYTE_LENGTH = 12;

    private static final long MAX_KSI = 0xFFFFFFFFFFL;       // 5 bytes (1,099,511,627,775)
    private static final long MAX_DEVICE_ID = 0xFFFFFFFFL;   // 4 bytes (4,294,967,295)
    private static final int MAX_COUNTER = 0xFFFFFF;        // 3 bytes (16,777,215)

    /**
     * Generates and validates a 12-byte AES DUKPT KSN.
     * * @param ksi      Key Set Identifier (up to 5 bytes)
     *
     * @param deviceId Unique Device Identifier (up to 4 bytes)
     * @param counter  Transaction Counter (up to 3 bytes)
     * @return A 24-character Hex string
     */
    public static String generateKsn(long ksi, long deviceId, int counter) {

        // --- 1. Validation Logic ---
        if (ksi < 0 || ksi > MAX_KSI) {
            throw new IllegalArgumentException(
                    String.format("KSI value %d is out of range. Max allowed: %d (5 bytes)", ksi, MAX_KSI));
        }
        if (deviceId < 0 || deviceId > MAX_DEVICE_ID) {
            throw new IllegalArgumentException(
                    String.format("Device ID %d is out of range. Max allowed: %d (4 bytes)", deviceId, MAX_DEVICE_ID));
        }
        if (counter < 0 || counter > MAX_COUNTER) {
            throw new IllegalArgumentException(
                    String.format("Counter %d is out of range. Max allowed: %d (3 bytes)", counter, MAX_COUNTER));
        }

        // --- 2. Construction ---
        ByteBuffer buffer = ByteBuffer.allocate(KSN_BYTE_LENGTH);

        // Append KSI: 5 bytes
        // We take the high byte of the long, then the remaining 4 bytes as an int
        buffer.put((byte) ((ksi >> 32) & 0xFF));
        buffer.putInt((int) (ksi & 0xFFFFFFFFL));

        // Append Device ID: 4 bytes
        buffer.putInt((int) deviceId);

        // Append Counter: 3 bytes
        buffer.put((byte) ((counter >> 16) & 0xFF));
        buffer.put((byte) ((counter >> 8) & 0xFF));
        buffer.put((byte) (counter & 0xFF));

        String hexResult = bytesToHex(buffer.array());

        // --- 3. Final Integrity Check ---
        if (hexResult.length() != 24) {
            throw new IllegalStateException("Internal Error: Generated KSN is not 24 hex characters.");
        }

        return hexResult;
    }

    /**
     * Helper to convert byte array to Hex String
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        try {
            // Case 1: Standard usage
            String ksn1 =  generateKsn(655365456, 415600054, 0);
            System.out.println("Success 1: " + ksn1);

            // Case 2: Maxed out values
            String ksn2 = generateKsn(MAX_KSI, MAX_DEVICE_ID, MAX_COUNTER);
            System.out.println("Success 2: " + ksn2);

            // Case 3: Triggering the Counter Validation Error
//            System.out.println("\nTesting overflow protection...");
//            generateKsn(656565565, 4156, 1); // This is MAX_COUNTER + 1

        } catch (Exception e) {
            System.err.println("Validation Error: " + e.getMessage());
        }
    }
}