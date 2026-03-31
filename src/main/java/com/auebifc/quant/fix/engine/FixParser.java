package com.auebifc.quant.fix.engine;

import java.nio.ByteBuffer;

import com.auebifc.quant.fix.util.AsciiConverter;

public class FixParser {
    private static final byte SOH = 0x01;

    public static void parse(ByteBuffer in, FixMessage out) {
        out.buffer = in;
        out.reset();
        int pos = 0;
        
        while (pos < in.limit() && out.tagCount < FixMessage.MAX_TAGS) {
            int eqPos = -1;
            for (int i = pos; i < in.limit(); i++) {
                if (in.get(i) == '=') {
                    eqPos = i;
                    break;
                }
            }
            if (eqPos == -1) break;
            
            int tagLength = eqPos - pos;
            int tag = AsciiConverter.bytesToInt(in, pos, tagLength);
            
            int valueStart = eqPos + 1;
            int sohPos = -1;
            for (int i = valueStart; i < in.limit(); i++) {
                if (in.get(i) == SOH) {
                    sohPos = i;
                    break;
                }
            }
            if (sohPos == -1) sohPos = in.limit();
            int valueLength = sohPos - valueStart;
            
            out.tagNumbers[out.tagCount] = tag;
            out.tagOffsets[out.tagCount] = valueStart;
            out.tagLengths[out.tagCount] = valueLength;
            out.tagCount++;
            
            pos = sohPos + 1;
        }
        out.sortTags();
    }
}