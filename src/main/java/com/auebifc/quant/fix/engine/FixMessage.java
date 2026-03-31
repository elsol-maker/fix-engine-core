package com.auebifc.quant.fix.engine;

import java.nio.ByteBuffer;
import java.util.Arrays;

import com.auebifc.quant.fix.util.AsciiConverter;

public class FixMessage {
    public static final int MAX_TAGS = 100;

    public final int[] tagNumbers = new int[MAX_TAGS];
    public final int[] tagOffsets = new int[MAX_TAGS];
    public final int[] tagLengths = new int[MAX_TAGS];
    public int tagCount = 0;
    public ByteBuffer buffer;

    public void reset() {
        tagCount = 0;
    }

    public void sortTags() {
        for (int i = 1; i < tagCount; i++) {
            int key = tagNumbers[i];
            int offset = tagOffsets[i];
            int length = tagLengths[i];
            int j = i - 1;
            while (j >= 0 && tagNumbers[j] > key) {
                tagNumbers[j + 1] = tagNumbers[j];
                tagOffsets[j + 1] = tagOffsets[j];
                tagLengths[j + 1] = tagLengths[j];
                j--;
            }
            tagNumbers[j + 1] = key;
            tagOffsets[j + 1] = offset;
            tagLengths[j + 1] = length;
        }
    }

    public int getInt(int tag) {
        int index = Arrays.binarySearch(tagNumbers, 0, tagCount, tag);
        if (index >= 0) {
            return AsciiConverter.bytesToInt(buffer, tagOffsets[index], tagLengths[index]);
        }
        throw new IllegalArgumentException("Tag not found: " + tag);
    }
}