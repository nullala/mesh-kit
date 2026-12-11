package com.meshkit;

import java.util.Arrays;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ObjParserTest {
    private static final String MTL = "newmtl Red\nKd 1 0 0\nnewmtl Glass\nd 0.4\n";
    private static final String TRI = "v 0 0 0\nv 0 0 1\nv 1 0 0\n";

    @Test
    public void testParse() {
        Mesh mesh = ObjParser.parse(TRI + "f 1/1/1 2/2/1 3/3/1\n", MTL, 1f);

        assertEquals(3, mesh.getVertices().size());
        assertEquals(1, mesh.getFaces().size());

        Face face = mesh.getFaces().get(0);
        assertEquals(0, face.getCornerA());
        assertEquals(1, face.getCornerB());
        assertEquals(2, face.getCornerC());
    }

    @Test
    public void testScale() {
        Mesh mesh = ObjParser.parse("v 1 2 3\n", MTL, 10f);

        Vector3 v = mesh.getVertices().get(0);
        assertEquals(-10f, v.getX(), 0.001f);
        assertEquals(20f, v.getY(), 0.001f);
        assertEquals(30f, v.getZ(), 0.001f);
    }

    @Test
    public void testMaterials() {
        Mesh mesh = ObjParser.parse(TRI + "usemtl Red\nf 1 2 3\nusemtl Glass\nf 1 2 3\nusemtl Red\nf 1 2 3\n", MTL, 1f);

        assertEquals(0xFF0000, mesh.getFaces().get(0).getRgb());
        assertEquals(153, mesh.getFaces().get(1).getAlpha());
        assertEquals(true, mesh.hasSeeThroughFace());
        assertEquals(Arrays.asList(0, 2), mesh.facesWithTag("Red"));
        assertEquals(Arrays.asList(1), mesh.facesWithTag("Glass"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnknownMaterial() {
        ObjParser.parse("usemtl Blue\n", MTL, 1f);
    }

    @Test
    public void testGroups() {
        Mesh mesh = ObjParser.parse("o Lid\nv 0 0 0\nv 1 0 0\no Barrel\nv 0 1 0\n", MTL, 1f);

        assertEquals(Arrays.asList(0, 1), mesh.getGroup("Lid"));
        assertEquals(Arrays.asList(2), mesh.getGroup("Barrel"));
    }

    @Test
    public void testShade() {
        Mesh up = ObjParser.parse(TRI + "f 1 2 3\n", MTL, 128f);
        Mesh down = ObjParser.parse(TRI + "f 1 3 2\n", MTL, 128f);

        assertEquals(0.9352f, up.getFaces().get(0).getShade(), 0.001f);
        assertEquals(0.3448f, down.getFaces().get(0).getShade(), 0.001f);
    }
}
