package in.tgd.cardpayutil.dukpt.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class KeyManager {
    // --- Singleton instance ---
    private static final KeyManager INSTANCE = new KeyManager();

    // --- Type Suffix Constants ---
    public static final String AES = "AES";
    public static final String IPEK = "IPEK";
    public static final String BDK = "BDK";
    public static final String KSN = "KSN";
    public static final String TDES = "TDES";

    // --- Single Storage Map ---
    private final Map<String, String> keyStore = new ConcurrentHashMap<>();

    private KeyManager() {}

    public static KeyManager getInstance() {
        return INSTANCE;
    }

    /**
     * Creates a key in the format: "name_TYPE"
     * Example: "Terminal01_BDK"
     */
    private String formatKey(String name, String type) {
        return name + "_" + type;
    }

    // --- Put Method ---
    public void put(String name, String type, String hexValue) {
        if (name != null && type != null && hexValue != null) {
            keyStore.put(formatKey(name, type), hexValue);
        }
    }

    // --- Get Method ---
    public String get(String name, String type) {
        return keyStore.get(formatKey(name, type));
    }

    // --- Remove Method ---
    public void remove(String name, String type) {
        keyStore.remove(formatKey(name, type));
    }

    /**
     * Helper to store all TDES related components at once
     */
    public void putTDESSet(String name, String bdk, String ipek, String ksn) {
        put(name, BDK, bdk);
        put(name, IPEK, ipek);
        put(name, KSN, ksn);
    }
}
