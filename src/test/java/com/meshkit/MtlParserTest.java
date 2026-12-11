package com.meshkit;

import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MtlParserTest {
    @Test
    public void testParse() {
        Map<String, Material> mats = MtlParser.parse("newmtl Red\nKd 1 0 0\nd 1\n\nnewmtl Blue Glass\nKd 0 0 1\nd 0.4\n");

        assertEquals(2, mats.size());
        assertEquals(0xFF0000, mats.get("Red").getRgb());
        assertEquals(0, mats.get("Red").getAlpha());
        assertEquals(0x0000FF, mats.get("Blue Glass").getRgb());
        assertEquals(153, mats.get("Blue Glass").getAlpha());
    }

    @Test
    public void testDefaults() {
        Map<String, Material> mats = MtlParser.parse("newmtl Glass\nKd 0 0 1\nd 0.5\nnewmtl Plain\n");

        assertEquals(0xCCCCCC, mats.get("Plain").getRgb());
        assertEquals(0, mats.get("Plain").getAlpha());
    }

    @Test
    public void testSrgb() {
        Map<String, Material> mats = MtlParser.parse("newmtl Grey\nKd 0.5 0.5 0.5\n");

        assertEquals(0xBCBCBC, mats.get("Grey").getRgb());
    }
}
