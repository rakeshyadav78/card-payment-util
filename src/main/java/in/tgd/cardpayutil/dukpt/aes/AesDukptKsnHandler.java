package in.tgd.cardpayutil.dukpt.aes;

import in.tgd.cardpayutil.dukpt.util.HexUtil;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;

public class AesDukptKsnHandler {

    /**
     * Requirement: Get Full KSN from byte array
     */
    public static String getFullKsn(byte[] ksn) {
        return toHex(ksn);
    }

    /**
     * Requirement: Separate method to derive IPEK from BDK
     */
    public static byte[] deriveIpek(byte[] bdk, byte[] ksn, KeyType type) throws Exception {
        byte[] initialKeyId = new byte[8];
        System.arraycopy(ksn, 0, initialKeyId, 0, 8);
        return performDerivation(bdk, true, KeyUsage._KeyDerivationInitialKey, type, initialKeyId, 0);
    }

    /**
     * Requirement: Separate method to derive working key from IPEK
     */
    public static byte[] deriveKeyFromIpek(byte[] ipek, byte[] ksn, KeyUsage usage, KeyType type) throws Exception {
        byte[] initialKeyId = new byte[8];
        System.arraycopy(ksn, 0, initialKeyId, 0, 8);
        int counter = ByteBuffer.wrap(ksn, 8, 4).getInt();

        byte[] currentKey = ipek;
        int workingCounter = 0;

        // 1. Binary Tree Derivation for the counter state
        for (int bit = 31; bit >= 0; bit--) {
            int mask = 1 << bit;
            if ((counter & mask) != 0) {
                workingCounter |= mask;
                currentKey = performDerivation(currentKey, false, KeyUsage._KeyDerivation, type, initialKeyId, workingCounter);
            }
        }

        // 2. Final Transaction Key derivation
        return performDerivation(currentKey, false, usage, type, initialKeyId, counter);
    }

    /**
     * Handles Multi-cycle derivation (needed for AES-192 and AES-256)
     */
    private static byte[] performDerivation(byte[] baseKey, boolean isInitial, KeyUsage usage, KeyType type, byte[] id, int counter) throws Exception {
        int bytesNeeded = type.bitLength / 8;
        byte[] resultKey = new byte[bytesNeeded];

        // Cycle 1 (Sequence 0x01)
        byte[] data1 = createDerivationData(isInitial, (byte) 0x01, usage, type, id, counter);
        byte[] block1 = encryptAesEcb(baseKey, data1);
        System.arraycopy(block1, 0, resultKey, 0, Math.min(16, bytesNeeded));

        // Cycle 2 (Sequence 0x02) - Only if key length > 128 bits
        if (bytesNeeded > 16) {
            byte[] data2 = createDerivationData(isInitial, (byte) 0x02, usage, type, id, counter);
            byte[] block2 = encryptAesEcb(baseKey, data2);
            System.arraycopy(block2, 0, resultKey, 16, bytesNeeded - 16);
        }

        return resultKey;
    }

    private static byte[] createDerivationData(boolean isInitial, byte seq, KeyUsage usage, KeyType type, byte[] id, int counter) {
        byte[] data = new byte[16];
        data[0] = 0x01; // Algorithm ID (AES)
        data[1] = seq;  // Sequence Number
        data[2] = (byte) ((usage.value >> 8) & 0xFF);
        data[3] = (byte) (usage.value & 0xFF);
        data[5] = (byte) type.typeCode;
        data[7] = (byte) type.bitLength;

        if (isInitial) {
            System.arraycopy(id, 0, data, 8, 8);
        } else {
            System.arraycopy(id, 4, data, 8, 4);
            byte[] cb = ByteBuffer.allocate(4).putInt(counter).array();
            System.arraycopy(cb, 0, data, 12, 4);
        }
        return data;
    }

    private static byte[] encryptAesEcb(byte[] key, byte[] data) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    public static byte[] incrementKsn(byte[] ksn) {
        byte[] next = ksn.clone();
        for (int i = 11; i >= 8; i--) {
            if (++next[i] != 0) break;
        }
        return next;
    }

    public static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        String ksnHex = "123456789012345600000000";
        String bdkHex = "FEDCBA9876543210F1F1F1F1F1F1F1F1";
        // Use HexUtil for conversion
        byte[] ksn = HexUtil.hexToBytes(ksnHex);
        byte[] bdk = HexUtil.hexToBytes(bdkHex);

        // 1. Derive IPEK (Initial Key)
        byte[] ipek = deriveIpek(bdk, ksn, KeyType._AES128);
        deriveBdk1Keys(HexUtil.bytesToHex(ipek),ksnHex,10);

//        System.out.println("BDK:  " + bdkHex);
//        System.out.println("IPEK: " + HexUtil.bytesToHex(ipek));
//        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");
//        System.out.printf("%-26s | %-32s | %-32s | %-32s%n", "KSN", "Data Encrypt", "Data Decrypt", "PIN Key");
//        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");
//
//        // 2. Loop through transactions and print keys
//        for (int a = 0; a < 10; a++) {
//            // Increment KSN (moving from 000...00 to 000...01 etc.)
//            ksn = incrementKsn(ksn);
//
//            // Derive unique keys based on KeyUsage
//            byte[] dataEnc = deriveKeyFromIpek(ipek, ksn, KeyUsage._DataEncryptionEncrypt, KeyType._AES128);
//            byte[] dataDec = deriveKeyFromIpek(ipek, ksn, KeyUsage._DataEncryptionDecrypt, KeyType._AES128);
//            byte[] pin     = deriveKeyFromIpek(ipek, ksn, KeyUsage._PINEncryption,         KeyType._AES128);
//
//            // Print full KSN and derived keys
//            System.out.printf("%-26s | %-32s | %-32s | %-32s%n",
//                    HexUtil.bytesToHex(ksn),
//                    HexUtil.bytesToHex(dataEnc),
//                    HexUtil.bytesToHex(dataDec),
//                    HexUtil.bytesToHex(pin));
//        }
    }

    // --- Key Usage Constants ---
    public enum KeyUsage {
        _KeyEncryptionKey(0x0002),
        _PINEncryption(0x1000),
        _MessageAuthenticationGeneration(0x2000),
        _MessageAuthenticationVerification(0x2001),
        _MessageAuthenticationBothWays(0x2002),
        _DataEncryptionEncrypt(0x3000),
        _DataEncryptionDecrypt(0x3001),
        _DataEncryptionBothWays(0x3002),
        _KeyDerivation(0x8000),
        _KeyDerivationInitialKey(0x8001);

        final int value;

        KeyUsage(int value) {
            this.value = value;
        }
    }

    public enum KeyType {
        _AES128(128, 0x02),
        _AES192(192, 0x03),
        _AES256(256, 0x04);

        final int bitLength;
        final int typeCode;

        KeyType(int bitLength, int typeCode) {
            this.bitLength = bitLength;
            this.typeCode = typeCode;
        }
    }


    public static String deriveIpek(String bdk,String iksn){

        byte[] bdkByte = HexUtil.hexToBytes(bdk);
        byte[] initialKeyId = HexUtil.hexToBytes(iksn);
        try {
            byte[] initialKey = deriveIpek(bdkByte, initialKeyId, KeyType._AES128);
            String ipek= HexUtil.bytesToHex(initialKey);
            System.out.println("\n=== IPEK DERIVATION ===");
            System.out.println("BDK  : " + bdk);
            System.out.println("IKSN : " + iksn);
            System.out.println("IPEK : " + ipek);
            return ipek;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void deriveBdk2Keys(String ipek,String iksn,int count){

        byte[] ipekByte = HexUtil.hexToBytes(ipek);
        byte[] ksn = HexUtil.hexToBytes(iksn);
        try {
            System.out.println("----------------------------------------------------------------------------------------------------------------------------------");
            System.out.printf("%-26s | %-32s | %-32s | %-32s%n", "KSN", "Data Encrypt", "Data Decrypt", "PIN Key");
            System.out.println("----------------------------------------------------------------------------------------------------------------------------------");


            for (int i = 0; i < count; i++) {

                byte[] dataEncKey = deriveKeyFromIpek(ipekByte, ksn, KeyUsage._DataEncryptionEncrypt, KeyType._AES128);
                byte[] dataDecKey = deriveKeyFromIpek(ipekByte, ksn, KeyUsage._DataEncryptionDecrypt, KeyType._AES128);
                byte[] pinEncKey = deriveKeyFromIpek(ipekByte, ksn, KeyUsage._PINEncryption, KeyType._AES128);

                System.out.printf("%-26s | %-32s | %-32s | %-32s%n",
                        HexUtil.bytesToHex(ksn),
                        HexUtil.bytesToHex(dataEncKey),
                        HexUtil.bytesToHex(dataDecKey),
                        HexUtil.bytesToHex(pinEncKey));
                ksn = incrementKsn(ksn);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void deriveBdk1Keys(String ipek, String iksn, int count) {
        byte[] ipekByte = HexUtil.hexToBytes(ipek);
        byte[] ksn = HexUtil.hexToBytes(iksn);

        try {

            System.out.println("---------------------------------------------------------------------------------------");
            System.out.printf("%-30s | %-32s | %-32s%n", "KSN (12-Byte)", "DATA KEY (0x3002)", "PIN KEY (0x1000)");
            System.out.println("---------------------------------------------------------------------------------------");

            for (int i = 0; i < count; i++) {
                // Derive keys using the 12-byte KSN
                byte[] dataKey = deriveKeyFromIpek(ipekByte, ksn, KeyUsage._DataEncryptionBothWays, KeyType._AES128);
                byte[] pinKey  = deriveKeyFromIpek(ipekByte, ksn, KeyUsage._PINEncryption,         KeyType._AES128);

                // Print formatted row
                System.out.printf("%-30s | %-32s | %-32s%n",
                        HexUtil.bytesToHex(ksn),
                        HexUtil.bytesToHex(dataKey),
                        HexUtil.bytesToHex(pinKey));

                // Increment KSN for the next transaction
                ksn = incrementKsn(ksn);
            }
            System.out.println("---------------------------------------------------------------------------------------");

        } catch (Exception e) {
            System.err.println("Derivation Error: " + e.getMessage());
            e.printStackTrace();
        }
    }





}