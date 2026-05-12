// src/test/java/com/example/geom/GeometryUtilsTest.java
package com.example.geom;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class GeometryUtilsTest {

    private static final float EPS = 1e-5f;

    private final GeometryUtils g = new GeometryUtils();

    // -------------------------
    // pointLineDistanceToSegment tests
    // -------------------------

    @Test
    void pointLineDistance_perpendicularProjectionInsideSegment() {
        // Segment: (0,0) -> (4,0), Point: (2,3) => distance = 3
        float d = g.pointLineDistanceToSegment(0f, 0f, 4f, 0f, 2f, 3f);
        assertEquals(3f, d, EPS);
    }

    @Test
    void pointLineDistance_projectionOutsideSegment_clampsToEndpoint() {
        // Segment: (0,0) -> (4,0), Point: (6,2)
        // Closest point is (4,0) => sqrt((6-4)^2 + (2-0)^2) = sqrt(8)
        float expected = (float) Math.sqrt(8.0);
        float d = g.pointLineDistanceToSegment(0f, 0f, 4f, 0f, 6f, 2f);
        assertEquals(expected, d, EPS);
    }

    @Test
    void pointLineDistance_degenerateSegment_pointDistance() {
        // Segment is a single point (1,1); Point: (4,5) => sqrt(3^2+4^2)=5
        float d = g.pointLineDistanceToSegment(1f, 1f, 1f, 1f, 4f, 5f);
        assertEquals(5f, d, EPS);
    }

    @Test
    void pointLineDistance_negativeCoordinates() {
        // Segment: (-2,-2) -> (2,-2), Point: (0,1) => vertical distance 3
        float d = g.pointLineDistanceToSegment(-2f, -2f, 2f, -2f, 0f, 1f);
        assertEquals(3f, d, EPS);
    }

    // -------------------------
    // getMinDistanceToPolygon tests
    // -------------------------

    private static List<GeometryUtils.Pose> square(float x0, float y0, float x1, float y1) {
        // Axis-aligned rectangle corners:
        // (x0,y0) -> (x1,y0) -> (x1,y1) -> (x0,y1)
        List<GeometryUtils.Pose> p = new ArrayList<>();
        p.add(new GeometryUtils.Pose(x0, y0));
        p.add(new GeometryUtils.Pose(x1, y0));
        p.add(new GeometryUtils.Pose(x1, y1));
        p.add(new GeometryUtils.Pose(x0, y1));
        return p;
    }

    @Test
    void minDistance_square_pointInside() {
        // Square: (0,0)-(4,3), point (2,1) => min distance to boundary = 1
        List<GeometryUtils.Pose> poly = square(0f, 0f, 4f, 3f);
        float d = g.getMinDistanceToPolygon(2f, 1f, poly);
        assertEquals(1f, d, EPS);
    }

    @Test
    void minDistance_square_pointOutsideRight() {
        // Point (5,1) is 1 unit right of x=4 edge
        List<GeometryUtils.Pose> poly = square(0f, 0f, 4f, 3f);
        float d = g.getMinDistanceToPolygon(5f, 1f, poly);
        assertEquals(1f, d, EPS);
    }

    @Test
    void minDistance_square_pointOnEdge() {
        // On right edge x=4
        List<GeometryUtils.Pose> poly = square(0f, 0f, 4f, 3f);
        float d = g.getMinDistanceToPolygon(4f, 1f, poly);
        assertEquals(0f, d, EPS);
    }

    @Test
    void minDistance_square_pointOnVertex() {
        // Exactly at vertex (0,0)
        List<GeometryUtils.Pose> poly = square(0f, 0f, 4f, 3f);
        float d = g.getMinDistanceToPolygon(0f, 0f, poly);
        assertEquals(0f, d, EPS);
    }

    @Test
    void minDistance_square_outsideDiagonal_nearestVertex() {
        // Point (-1,-1), nearest point is vertex (0,0) => sqrt(2)
        List<GeometryUtils.Pose> poly = square(0f, 0f, 4f, 3f);
        float expected = (float) Math.sqrt(2.0);
        float d = g.getMinDistanceToPolygon(-1f, -1f, poly);
        assertEquals(expected, d, EPS);
    }

    @Test
    void minDistance_square_withDuplicateClosingVertex_stillWorks() {
        // Many polygons repeat the first point at the end; your code will add a zero-length segment.
        List<GeometryUtils.Pose> poly = square(0f, 0f, 4f, 3f);
        poly.add(new GeometryUtils.Pose(0f, 0f)); // duplicate closing vertex
        float d = g.getMinDistanceToPolygon(2f, 1f, poly);
        assertEquals(1f, d, EPS);
    }

    @Test
    void minDistance_singleVertexPolygon_throws() {
        // size<2 is now invalid input
        List<GeometryUtils.Pose> poly = List.of(new GeometryUtils.Pose(1f, 2f));
        assertThrows(IllegalArgumentException.class, () -> g.getMinDistanceToPolygon(4f, 6f, poly));
    }

    @Test
    void minDistance_emptyPolygon_throws() {
        List<GeometryUtils.Pose> poly = List.of();
        assertThrows(IllegalArgumentException.class, () -> g.getMinDistanceToPolygon(0f, 0f, poly));
    }

    @Test
    void minDistance_nullPolygon_throws() {
        assertThrows(IllegalArgumentException.class, () -> g.getMinDistanceToPolygon(0f, 0f, (List<GeometryUtils.Pose>) null));
    }

    @Test
    void minDistance_polygonWithNullVertex_throws() {
        List<GeometryUtils.Pose> poly = new ArrayList<>();
        poly.add(new GeometryUtils.Pose(0f, 0f));
        poly.add(null);
        poly.add(new GeometryUtils.Pose(1f, 1f));
        assertThrows(IllegalArgumentException.class, () -> g.getMinDistanceToPolygon(0f, 0f, poly));
    }

    @Test
    void precomputePolygonEdges_cachedDistanceMatchesListDistance() {
        List<GeometryUtils.Pose> noGo = List.of(
                new GeometryUtils.Pose(-9.754802f, -3.9048684f),
                new GeometryUtils.Pose(-9.275197f, -3.0360875f),
                new GeometryUtils.Pose(-10.054273f, -2.381559f),
                new GeometryUtils.Pose(-10.302812f, -3.3192432f)
        );
        GeometryUtils.PolygonEdges edges = g.precomputePolygonEdges(noGo);

        float px = -9.8f;
        float py = -3.2f;

        float fromList = g.getMinDistanceToPolygon(px, py, noGo);
        float fromEdges = g.getMinDistanceToPolygon(px, py, edges);
        assertEquals(fromList, fromEdges, EPS);
    }

    @Test
    void precomputePolygonEdges_exposesExpectedEdgeArrays() {
        List<GeometryUtils.Pose> poly = square(0f, 0f, 4f, 3f);
        GeometryUtils.PolygonEdges edges = g.precomputePolygonEdges(poly);

        assertEquals(4, edges.edgeCount);
        assertEquals(4, edges.x1.length);
        assertEquals(4, edges.y1.length);
        assertEquals(4, edges.x2.length);
        assertEquals(4, edges.y2.length);
        assertEquals(4, edges.dx.length);
        assertEquals(4, edges.dy.length);
        assertEquals(4, edges.len2.length);
    }

    @Test
    void minDistance_nullEdges_throws() {
        assertThrows(IllegalArgumentException.class, () -> g.getMinDistanceToPolygon(0f, 0f, (GeometryUtils.PolygonEdges) null));
    }
}
