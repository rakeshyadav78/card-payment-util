package in.tgd.cardpayutil.dukpt.tdes;

import in.tgd.cardpayutil.dukpt.util.AesUtil;
import in.tgd.cardpayutil.dukpt.util.HexUtil;
import in.tgd.cardpayutil.dukpt.util.TDesUtil;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.util.Arrays;

public class DukptTdes {
    // Standard DUKPT Constants
    private static final byte[] KEY_MASK = hex("C0C0C0C000000000C0C0C0C000000000");
    private static final byte[] PIN_VARIANT = hex("00000000000000FF00000000000000FF");
    private static final byte[] DATA_VARIANT_ENC = hex("0000000000FF00000000000000FF0000");
    private static final byte[] DATA_VARIANT_DEC = hex("000000FF00000000000000FF00000000");


    public static byte[] toDataKey(final byte[] derivedKey) throws Exception {
        if (derivedKey == null || derivedKey.length != 16) {
            throw new IllegalArgumentException("Invalid key length");
        }

        // Split the Base Key
        byte[] left = Arrays.copyOfRange(derivedKey, 0, 8);
        byte[] right = Arrays.copyOfRange(derivedKey, 8, 16);

        // Encrypt each half using the full 16-byte Base Key
        // Note: encryptTripleDes must handle the 16->24 byte expansion internally
        byte[] leftEncrypted = TDesUtil.encryptECB(left, derivedKey);
        byte[] rightEncrypted = TDesUtil.encryptECB(right, derivedKey);

        // Concatenate results: [Enc(Left), Enc(Right)]
        byte[] dataKey = new byte[16];
        System.arraycopy(leftEncrypted, 0, dataKey, 0, 8);
        System.arraycopy(rightEncrypted, 0, dataKey, 8, 8);

        return dataKey;
    }

    public static String deriveIPEK(byte[] bdk, byte[] ksn) {
        try {
            System.out.println("\n========= IPEK DERIVATION =========");

            // Prepare KSN (8 bytes, counter cleared)
            byte[] ksn8 = new byte[8];
            System.arraycopy(ksn, 0, ksn8, 0, 8);
            ksn8[7] &= 0xE0; // Clear 21-bit counter

            // Encrypt
            byte[] left  = TDesUtil.encryptECB(ksn8, bdk);
            byte[] right = TDesUtil.encryptECB(ksn8, xor(bdk, KEY_MASK));

            byte[] ipek = concat(left, right);

            // Print details
            System.out.println("BDK                : " + toHex(bdk));
            System.out.println("KSN (Original)     : " + toHex(ksn));
//            System.out.println("KSN (Counter=0)    : " + toHex(ksn8));
            System.out.println("----------------------------------");
            System.out.println("IPEK LEFT (L)      : " + toHex(left));
            System.out.println("IPEK RIGHT (R)     : " + toHex(right));
            System.out.println("----------------------------------");
            System.out.println("IPEK               : " + toHex(ipek));
            System.out.println("==================================");

            return toHex(ipek);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static byte[] deriveBaseTransactionKey(byte[] ipek, byte[] ksn) throws Exception {
        byte[] curKey = Arrays.copyOf(ipek, 16);

        // Extract 21-bit counter
        int counter = ((ksn[7] & 0x1F) << 16) | ((ksn[8] & 0xFF) << 8) | (ksn[9] & 0xFF);

        // Initial KSN Register (10 bytes, counter cleared)
        byte[] ksnReg = Arrays.copyOf(ksn, 10);
        ksnReg[7] &= 0xE0;
        ksnReg[8] = 0x00;
        ksnReg[9] = 0x00;

        int runningCounter = 0;
        // Process each bit of the counter (from MSB to LSB)
        for (int bit = 20; bit >= 0; bit--) {
            int mask = 1 << bit;
            if ((counter & mask) != 0) {
                runningCounter |= mask;

                // Update KSN Reg with the current bit state
                ksnReg[7] = (byte) ((ksnReg[7] & 0xE0) | ((runningCounter >> 16) & 0x1F));
                ksnReg[8] = (byte) (runningCounter >> 8);
                ksnReg[9] = (byte) runningCounter;

                // NRKGP uses the last 8 bytes of the KSN
                byte[] reg8 = new byte[8];
                System.arraycopy(ksnReg, 2, reg8, 0, 8);

                curKey = nrkgp(curKey, reg8);
            }
        }
        return curKey;
    }

    private static byte[] nrkgp(byte[] key, byte[] reg8) throws Exception {
        byte[] leftKey = Arrays.copyOfRange(key, 0, 8);
        byte[] rightKey = Arrays.copyOfRange(key, 8, 16);

        // Step 1: Encrypt Right Half
        byte[] temp = xor(reg8, rightKey);
        byte[] resRight = TDesUtil.encryptECB(temp,leftKey);
        resRight = xor(resRight, rightKey);

        // Step 2: Encrypt Left Half (with Mask)
        byte[] keyModified = xor(key, KEY_MASK);
        byte[] leftKeyMod = Arrays.copyOfRange(keyModified, 0, 8);
        byte[] rightKeyMod = Arrays.copyOfRange(keyModified, 8, 16);

        temp = xor(reg8, rightKeyMod);
        byte[] resLeft = TDesUtil.encryptECB(temp,leftKeyMod);
        resLeft = xor(resLeft, rightKeyMod);

        return concat(resLeft, resRight);
    }

    private static byte[] xor(byte[] a, byte[] b) {
        byte[] res = new byte[a.length];
        for (int i = 0; i < a.length; i++) res[i] = (byte) (a[i] ^ b[i]);
        return res;
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] res = new byte[a.length + b.length];
        System.arraycopy(a, 0, res, 0, a.length);
        System.arraycopy(b, 0, res, a.length, b.length);
        return res;
    }

    private static byte[] hex(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
    public static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    public static byte[] getDataVariantKey(byte[] ipek,byte[] ksn){
        try {
            byte[] baseTxnKey = deriveBaseTransactionKey(ipek, ksn);
            byte[] variantKey = xor(baseTxnKey,DATA_VARIANT_ENC);
            return toDataKey(variantKey);
        } catch (Exception e) {
           e.printStackTrace();
        }
        return null;
    }

    public static byte[] getPinVariantKey(byte[] ipek,byte[] ksn){
        try {
            byte[] baseTxnKey = deriveBaseTransactionKey(ipek, ksn);
            return xor(baseTxnKey,PIN_VARIANT);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public static String incrementKsn(String ksnHex) {
        if (ksnHex == null || ksnHex.length() != 20) {
            throw new IllegalArgumentException("KSN must be 20 hex characters");
        }
        BigInteger ksn = new BigInteger(ksnHex, 16);
        BigInteger counterMask = BigInteger.ONE.shiftLeft(21).subtract(BigInteger.ONE);
        BigInteger counter = ksn.and(counterMask);
        counter = counter.add(BigInteger.ONE);
        ksn = ksn.and(counterMask.not()).or(counter);
        return String.format("%020X", ksn);
    }

    public static void generateBdk2Key(String ipekHex, String ksnHex, int count) {
        try {
            System.out.println("\n========= DUKPT BDK-2 GENERATION =========");

            byte[] ipek = hex(ipekHex);
            String currentKsnHex = ksnHex;

            for (int i = 1; i <= count; i++) {

                // Increment KSN once per transaction
                currentKsnHex = incrementKsn(currentKsnHex);
                byte[] ksn = hex(currentKsnHex);

                // Base Transaction Key
                byte[] baseTxnKey = deriveBaseTransactionKey(ipek, ksn);

                // Variants
                byte[] dataEncVariant = xor(baseTxnKey, DATA_VARIANT_ENC);
                byte[] dataDecVariant = xor(baseTxnKey, DATA_VARIANT_DEC);
                byte[] pinVariant     = xor(baseTxnKey, PIN_VARIANT);

                // Final Keys
                byte[] dataEncKey = toDataKey(dataEncVariant);
                byte[] dataDecKey = toDataKey(dataDecVariant);
                byte[] pinKey     = pinVariant;

                // Print
                System.out.println("-----------------------------------------");
                System.out.println("Transaction No  : " + i);
                System.out.println("KSN             : " + currentKsnHex);
                System.out.println("DATA ENC KEY    : " + toHex(dataEncKey));
                System.out.println("DATA DEC KEY    : " + toHex(dataDecKey));
                System.out.println("PIN KEY         : " + toHex(pinKey));
            }

            System.out.println("=========================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void generateBdk1Key(String ipekHex, String ksnHex, int count) {
        try {
            System.out.println("\n========= DUKPT BDK-1 GENERATION =========");

            byte[] ipek = hex(ipekHex);
            String currentKsnHex = ksnHex;

            for (int i = 1; i <= count; i++) {

                // Increment KSN once per transaction
                currentKsnHex = incrementKsn(currentKsnHex);
                byte[] ksn = hex(currentKsnHex);

                // Base Transaction Key
                byte[] baseTxnKey = deriveBaseTransactionKey(ipek, ksn);

                // Variants
                byte[] dataEncVariant = xor(baseTxnKey, DATA_VARIANT_ENC);
                byte[] pinVariant     = xor(baseTxnKey, PIN_VARIANT);

                // Final Keys
                byte[] dataEncKey = toDataKey(dataEncVariant);
                byte[] pinKey     = pinVariant;

                // Print
                System.out.println("-----------------------------------------");
                System.out.println("Transaction No  : " + i);
                System.out.println("KSN             : " + currentKsnHex);
                System.out.println("DATA ENC KEY    : " + toHex(dataEncKey));
                System.out.println("PIN KEY         : " + toHex(pinKey));
            }

            System.out.println("=========================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void main(String[] args) throws Exception {
        String ksnHex="000008522241A6500000";
        String bdkHex="6B6DB02C9213BF19DAC1EF51A423E5AD";

        byte[] bdk = hex(bdkHex);
        byte[] ksn = hex(ksnHex);

        String ipek = deriveIPEK(bdk, ksn);
//        System.out.println("IPEK : " + ipek);
        generateBdk2Key(ipek,ksnHex,5);
        generateBdk1Key(ipek,ksnHex,5);
//        System.out.println("Key " + toHex(getDataVariantKey(ipek,ksn)));
//       byte dat[]= TDesUtil.decryptECB(HexUtil.hexToBytes("F5B220FA9EEB23B0"),HexUtil.hexToBytes("C938F4626326955F714C8570EB694D30"));
//        System.out.println(HexUtil.bytesToHex(dat));
//
//
//        for (int a=0;a<20;a++){
//            ksnHex = incrementKsn(ksnHex);
//            System.out.println(ksnHex);
//        }

    }
}
