package com.cloudpos.serialsocket.plugin;

public final class ByteUtil {

    private ByteUtil() {
    }

    public static byte[] int2Bytes(int value) {
        byte[] src = new byte[4];
        src[0] = (byte) ((value >> 24) & 0xFF);
        src[1] = (byte) ((value >> 16) & 0xFF);
        src[2] = (byte) ((value >> 8) & 0xFF);
        src[3] = (byte) (value & 0xFF);
        return src;
    }

    public static String toHexString(byte[] data, int beginIndex, int endIndex, boolean spaceFlag) {
        if (data == null) {
            return null;
        }
        if (data.length == 0) {
            return "";
        }
        StringBuilder sbuf = new StringBuilder();
        appendHex(sbuf, data[beginIndex]);
        for (int i = beginIndex + 1; i < endIndex; i++) {
            if (spaceFlag) {
                sbuf.append(' ');
            }
            appendHex(sbuf, data[i]);
        }
        return sbuf.toString();
    }

    public static byte[] hexStringToBytes(String hex) {
        if (hex == null) {
            return new byte[0];
        }
        String normalized = hex.replace(" ", "").trim();
        if (normalized.length() % 2 != 0) {
            throw new IllegalArgumentException("Invalid hex string length");
        }
        byte[] result = new byte[normalized.length() / 2];
        for (int i = 0; i < result.length; i++) {
            int index = i * 2;
            result[i] = (byte) Integer.parseInt(normalized.substring(index, index + 2), 16);
        }
        return result;
    }

    private static final char[] HEX_DIGIT = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'
    };

    private static void appendHex(StringBuilder buffer, byte value) {
        buffer.append(toHexChar(value >> 4));
        buffer.append(toHexChar(value));
    }

    private static char toHexChar(int nibble) {
        return HEX_DIGIT[nibble & 0xF];
    }
}
