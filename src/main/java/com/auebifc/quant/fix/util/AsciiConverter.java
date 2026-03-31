package com.auebifc.quant.fix.util;

import java.nio.ByteBuffer;

public class AsciiConverter {
    public static int bytesToInt(ByteBuffer buffer, int offset, int length) {
        int value = 0;
        for (int i = 0; i < length; i++) {
            byte b = buffer.get(offset + i);
            value = value * 10 + (b - '0');
        }
        return value;
    }

    public static long bytesToFixedPoint(ByteBuffer buffer, int offset, int length, int impliedDecimals) {
        long value = 0;
        boolean decimalFound = false;
        int decimalPos = -1;
        int digitCount = 0;
        for (int i = 0; i < length; i++) {
            byte b = buffer.get(offset + i);
            if (b == '.') {
                decimalFound = true;
                decimalPos = digitCount;
            } else {
                value = value * 10 + (b - '0');
                digitCount++;
            }
        }
        int padding = impliedDecimals - (decimalFound ? digitCount - decimalPos : 0);
        for (int i = 0; i < padding; i++) value *= 10;
        return value;
    }
}
