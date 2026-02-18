package in.tgd.cardpayutil.emv;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

public class BerTlvEngine {
// --- DECODING LOGIC (Hex String Input) ---

    /**
     * Decodes a Hex String and prints the hierarchy
     */
    public static void decodeHexString(String hexData) {
        byte[] data = HexFormat.of().parseHex(hexData.replace(" ", ""));
        System.out.println("--- Starting Decode ---");
        decode(data, "");
    }

    private static void decode(byte[] data, String indent) {
        ByteBuffer buffer = ByteBuffer.wrap(data);
        while (buffer.hasRemaining()) {
            // Skip padding
            buffer.mark();
            byte b = buffer.get();
            if (b == (byte) 0x00 || b == (byte) 0xFF) continue;
            buffer.reset();

            String tag = readTag(buffer);
            int length = readLength(buffer);

            byte[] value = new byte[length];
            buffer.get(value);

            String hexValue = HexFormat.of().formatHex(value).toUpperCase();
            System.out.printf("%sTag: %s, Length: %d, Value: %s%n", indent, tag, length, hexValue);

            // If Bit 6 is 1, it's constructed (a Parent)
            if ((HexFormat.of().parseHex(tag)[0] & 0x20) != 0) {
                decode(value, indent + "  ↳ ");
            }
        }
    }

    // --- ENCODING LOGIC (Map<String, String> Input) ---

    /**
     * Encodes a Map where both Key and Value are Hex Strings
     */
    public static String encodeMap(Map<String, String> tlvMap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        for (Map.Entry<String, String> entry : tlvMap.entrySet()) {
            String tag = entry.getKey();
            String hexValue = entry.getValue().replace(" ", "");
            byte[] valueBytes = HexFormat.of().parseHex(hexValue);

            // 1. Write Tag
            baos.writeBytes(HexFormat.of().parseHex(tag));

            // 2. Write Length (Handles Short and Long form)
            int len = valueBytes.length;
            if (len <= 127) {
                baos.write(len);
            } else if (len <= 255) {
                baos.write(0x81);
                baos.write(len);
            } else {
                baos.write(0x82);
                baos.write(len >> 8);
                baos.write(len & 0xFF);
            }

            // 3. Write Value
            baos.writeBytes(valueBytes);
        }

        return HexFormat.of().formatHex(baos.toByteArray()).toUpperCase();
    }

    // --- HELPER METHODS ---

    private static String readTag(ByteBuffer buffer) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte b = buffer.get();
        baos.write(b);
        if ((b & 0x1F) == 0x1F) { // Multi-byte tag
            while (true) {
                b = buffer.get();
                baos.write(b);
                if ((b & 0x80) == 0) break;
            }
        }
        return HexFormat.of().formatHex(baos.toByteArray()).toUpperCase();
    }

    private static int readLength(ByteBuffer buffer) {
        int b = buffer.get() & 0xFF;
        if ((b & 0x80) == 0) return b;
        int count = b & 0x7F;
        int len = 0;
        for (int i = 0; i < count; i++) {
            len = (len << 8) | (buffer.get() & 0xFF);
        }
        return len;
    }

    public static void main(String[] args) {
        // --- TEST ENCODING ---
        // Creating a nested structure: 6F (Parent) -> 84 (Child)
        Map<String, String> innerMap = new LinkedHashMap<>();
        innerMap.put("84", "A0000000031010");
        String encodedInner = encodeMap(innerMap);

        Map<String, String> rootMap = new LinkedHashMap<>();
        rootMap.put("6F", encodedInner);
        String finalHex = encodeMap(rootMap);

        System.out.println("Encoded Hex: " + finalHex);

        // --- TEST DECODING ---
        decodeHexString("6F1A8407A0000000031010A50F500A564953412044454249548701019000");
    }
}
