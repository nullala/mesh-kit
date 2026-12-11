package com.meshkit;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Vector3Test {
    @Test
    public void testCross() {
        Vector3 x = new Vector3(1, 0, 0);
        Vector3 y = new Vector3(0, 1, 0);
        Vector3 z = new Vector3(0, 0, 1);

        check(x.cross(y), 0, 0, 1);
        check(y.cross(z), 1, 0, 0);
        check(z.cross(x), 0, 1, 0);
        check(y.cross(x), 0, 0, -1);
    }

    @Test
    public void testLength() {
        assertEquals(5f, new Vector3(3, 4, 0).length(), 0.001f);
    }

    private static void check(Vector3 v, float x, float y, float z) {
        assertEquals(x, v.getX(), 0.001f);
        assertEquals(y, v.getY(), 0.001f);
        assertEquals(z, v.getZ(), 0.001f);
    }
}
