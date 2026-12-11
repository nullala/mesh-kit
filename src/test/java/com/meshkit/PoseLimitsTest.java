package com.meshkit;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PoseLimitsTest {
    @Test
    public void testNegativeOnly() {
        Mesh mesh = new Mesh();
        mesh.addVertex(-3, -2, -1);
        mesh.addVertex(-1, -5, -4);

        PoseLimits limits = PoseLimits.getPoseLimitsAroundMesh(mesh, 10);

        assertEquals(-13f, limits.getLowestX(), 0.001f);
        assertEquals(9f, limits.getHighestX(), 0.001f);
        assertEquals(-15f, limits.getLowestY(), 0.001f);
        assertEquals(8f, limits.getHighestY(), 0.001f);
    }
}
