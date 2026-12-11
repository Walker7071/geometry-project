package org.example.geometryproject.core;

import javafx.geometry.Point2D;
import org.example.geometryproject.utilities.HullLine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ConvexHullTest {

    private static final double DELTA = 1e-9;

    private static List<Point2D> squareWithInteriorPoints() {
        return new ArrayList<>(List.of(
                new Point2D(0, 0),
                new Point2D(10, 0),
                new Point2D(10, 10),
                new Point2D(0, 10),
                new Point2D(5, 5),
                new Point2D(3, 7),
                new Point2D(8, 2)
        ));
    }

    private static Set<Point2D> verticesOf(ConvexHull hull) {
        Set<Point2D> vertices = new HashSet<>();
        for (HullLine side : hull.getSides()) {
            vertices.add(side.p1);
            vertices.add(side.p2);
        }
        return vertices;
    }

    @Test
    @DisplayName("Otoczka kwadratu z punktami wewnątrz ma dokładnie 4 boki w rogach kwadratu")
    void hullOfSquareIgnoresInteriorPoints() {
        ConvexHull hull = new ConvexHull(squareWithInteriorPoints());

        assertEquals(4, hull.getSides().size());
        assertEquals(Set.of(
                new Point2D(0, 0), new Point2D(10, 0),
                new Point2D(10, 10), new Point2D(0, 10)), verticesOf(hull));
    }

    @Test
    @DisplayName("Boki otoczki tworzą zamknięty łańcuch: koniec jednego boku jest początkiem następnego")
    void sidesFormAClosedChain() {
        ConvexHull hull = new ConvexHull(squareWithInteriorPoints());
        List<HullLine> sides = hull.getSides();

        for (int i = 0; i < sides.size(); i++) {
            HullLine current = sides.get(i);
            HullLine next = sides.get((i + 1) % sides.size());
            assertEquals(current.p2, next.p1);
        }
    }

    @Test
    @DisplayName("Otoczka trójkąta z punktem w środku ma 3 boki")
    void hullOfTriangleWithInteriorPoint() {
        ConvexHull hull = new ConvexHull(new ArrayList<>(List.of(
                new Point2D(0, 0), new Point2D(12, 0), new Point2D(6, 9), new Point2D(6, 3))));

        assertEquals(3, hull.getSides().size());
        assertFalse(verticesOf(hull).contains(new Point2D(6, 3)));
    }

    @Test
    @DisplayName("Dla mniej niż 3 punktów otoczka nie ma boków")
    void hullOfTooFewPointsHasNoSides() {
        ConvexHull hull = new ConvexHull(new ArrayList<>(List.of(new Point2D(0, 0), new Point2D(4, 4))));

        assertTrue(hull.getSides().isEmpty());
    }

    @Test
    @DisplayName("Środek figury leży w środku jej prostokąta ograniczającego")
    void centerIsTheMiddleOfTheBoundingBox() {
        ConvexHull hull = new ConvexHull(squareWithInteriorPoints());

        assertEquals(5.0, hull.getCenter().getX(), DELTA);
        assertEquals(5.0, hull.getCenter().getY(), DELTA);
    }

    @Test
    @DisplayName("Wymiary figury to szerokość i wysokość prostokąta ograniczającego")
    void hullDimensionsMatchTheBoundingBox() {
        ConvexHull hull = new ConvexHull(new ArrayList<>(List.of(
                new Point2D(2, 1), new Point2D(14, 1), new Point2D(14, 6), new Point2D(2, 6))));

        double[] dimensions = hull.getHullDimensions();

        assertEquals(12.0, dimensions[0], DELTA);
        assertEquals(5.0, dimensions[1], DELTA);
    }

    @Test
    @DisplayName("contains() odróżnia punkty wewnątrz figury od punktów na zewnątrz")
    void containsDistinguishesInsideFromOutside() {
        ConvexHull hull = new ConvexHull(new ArrayList<>(List.of(
                new Point2D(0, 0), new Point2D(10, 0), new Point2D(10, 10), new Point2D(0, 10))));

        assertTrue(hull.contains(5, 5));
        assertTrue(hull.contains(0.5, 9.5));
        assertFalse(hull.contains(-1, 5));
        assertFalse(hull.contains(5, 11));
        assertFalse(hull.contains(20, 20));
    }

    @Test
    @DisplayName("Obrót o 90° wokół środka zamienia szerokość z wysokością")
    void rotatingByNinetyDegreesSwapsWidthAndHeight() {
        ConvexHull hull = new ConvexHull(new ArrayList<>(List.of(
                new Point2D(0, 0), new Point2D(20, 0), new Point2D(20, 6), new Point2D(0, 6))));

        hull.rotate(Math.PI / 2, hull.getCenter());
        double[] dimensions = hull.getHullDimensions();

        assertEquals(6.0, dimensions[0], 1e-6);
        assertEquals(20.0, dimensions[1], 1e-6);
        assertEquals(4, hull.getSides().size());
    }

    @Test
    @DisplayName("updatePosition() przesuwa wszystkie punkty o podany wektor")
    void updatePositionTranslatesEveryPoint() {
        ConvexHull hull = new ConvexHull(new ArrayList<>(List.of(
                new Point2D(0, 0), new Point2D(10, 0), new Point2D(10, 10), new Point2D(0, 10))));

        hull.updatePosition(3, -2);

        assertEquals(Set.of(
                new Point2D(3, -2), new Point2D(13, -2),
                new Point2D(13, 8), new Point2D(3, 8)), new HashSet<>(hull.getHull()));
        assertEquals(3.0, hull.getLeftmostPoint().getX(), DELTA);
        assertEquals(13.0, hull.getRightmostPoint().getX(), DELTA);
    }
}
