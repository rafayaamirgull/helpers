// src/main/java/com/example/geom/GeometryUtils.java
package com.example.geom;

import java.util.List;

public class GeometryUtils {

    float getMinDistanceToPolygon(float px, float py, List<Pose> polygon) {
        return getMinDistanceToPolygon(px, py, precomputePolygonEdges(polygon));
    }

    float getMinDistanceToPolygon(float px, float py, PolygonEdges edges) {
        if (edges == null) {
            throw new IllegalArgumentException("edges must not be null");
        }
        float minDistSq = Float.MAX_VALUE;
        for (int i = 0; i < edges.edgeCount; i++) {
            float distSq = pointLineDistanceToSegmentSquared(
                    edges.x1[i], edges.y1[i],
                    edges.dx[i], edges.dy[i], edges.len2[i],
                    px, py
            );
            if (distSq < minDistSq) {
                minDistSq = distSq;
            }
        }
        return (float) Math.sqrt(minDistSq);
    }

    PolygonEdges precomputePolygonEdges(List<Pose> polygon) {
        int n = validatePolygon(polygon);
        float[] x1 = new float[n];
        float[] y1 = new float[n];
        float[] x2 = new float[n];
        float[] y2 = new float[n];
        float[] dx = new float[n];
        float[] dy = new float[n];
        float[] len2 = new float[n];

        for (int i = 0, j = n - 1; i < n; j = i++) {
            Pose a = polygon.get(j);
            Pose b = polygon.get(i);
            float ax = a.getX();
            float ay = a.getY();
            float bx = b.getX();
            float by = b.getY();
            float edx = bx - ax;
            float edy = by - ay;

            x1[i] = ax;
            y1[i] = ay;
            x2[i] = bx;
            y2[i] = by;
            dx[i] = edx;
            dy[i] = edy;
            len2[i] = edx * edx + edy * edy;
        }
        return new PolygonEdges(x1, y1, x2, y2, dx, dy, len2);
    }

    private int validatePolygon(List<Pose> polygon) {
        if (polygon == null) {
            throw new IllegalArgumentException("polygon must not be null");
        }
        int n = polygon.size();
        if (n < 2) {
            throw new IllegalArgumentException("polygon must have at least 2 points");
        }
        for (int i = 0; i < n; i++) {
            if (polygon.get(i) == null) {
                throw new IllegalArgumentException("polygon contains null point at index " + i);
            }
        }
        return n;
    }

    float pointLineDistanceToSegment(float x1, float y1, float x2, float y2, float px, float py) {
        float dx = x2 - x1, dy = y2 - y1;
        float distSq = pointLineDistanceToSegmentSquared(x1, y1, dx, dy, dx * dx + dy * dy, px, py);
        return (float) Math.sqrt(distSq);
    }

    private float pointLineDistanceToSegmentSquared(float x1, float y1, float dx, float dy, float len2, float px, float py) {
        if (len2 == 0f) {
            float vx = px - x1, vy = py - y1;
            return vx * vx + vy * vy;
        }
        float vx = px - x1, vy = py - y1;
        float t = (vx * dx + vy * dy) / len2;
        t = Math.max(0f, Math.min(1f, t));
        float projX = x1 + t * dx;
        float projY = y1 + t * dy;
        float rx = px - projX, ry = py - projY;
        return rx * rx + ry * ry;
    }

    static final class PolygonEdges {
        final int edgeCount;
        final float[] x1, y1, x2, y2, dx, dy, len2;

        PolygonEdges(float[] x1, float[] y1, float[] x2, float[] y2, float[] dx, float[] dy, float[] len2) {
            this.edgeCount = x1.length;
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.dx = dx;
            this.dy = dy;
            this.len2 = len2;
        }
    }

    public static class Pose {
        private final float x, y;

        public Pose(float x, float y) { this.x = x; this.y = y; }

        public float getX() { return x; }

        public float getY() { return y; }
    }
}
