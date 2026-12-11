# Geometry Project: Asteroid Shooter

[![CI](https://github.com/Walker7071/Geometry-Project/actions/workflows/ci.yml/badge.svg)](https://github.com/Walker7071/Geometry-Project/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-blue)

A 2D space shooter written in **Java 21 and JavaFX** in which **all collision detection is built on computational geometry**
instead of ready-made bounding boxes: the ship and every asteroid are described by their **convex hull**,
and a hit is detected by checking whether the sides of two hulls intersect.

## How to play

Defend yourself against randomly generated asteroids.

| Action | Control |
|---|---|
| Aim the ship | move the mouse |
| Shoot | left mouse button |
| Move | `W` `A` `S` `D` (configurable in the settings menu) |
| Pause menu | `Esc` |

A bullet that hits an asteroid destroys it (+1 point). If an asteroid touches the ship, the game is over.

## Algorithms

| Problem | Solution | Where |
|---|---|---|
| Convex hull of a set of points | **Jarvis march (gift wrapping)**, O(n·h) for n points and h hull vertices. Orientation of three points is decided with the sign of a cross product. | `ConvexHull.calculateJarvis()` |
| Ship collides with an asteroid | The sides of the ship hull are tested against the sides of every asteroid hull with a **segment intersection test**. | `Game.checkCollisions()` |
| Bullet hits an asteroid | **Segment-circle intersection**: distance from the bullet centre to every hull side compared with the bullet radius. | `Game.lineIntersectsCircle()` |
| Is a point inside a shape? | **Ray casting** (even-odd rule). | `ConvexHull.contains()` |
| Rotating and moving shapes | Rotation of every point around the centre of the shape plus translation, with the hull recomputed afterwards. | `ConvexHull.rotate()`, `updatePosition()` |
| Asteroids | Random points placed around a circle with random offsets, so each asteroid has a different shape. | `Asteroid` |

The ship shape is loaded from a plain text file (`terran_wraith.txt`, one `x y` point per line), so any shape can be added
without touching the code.

## Project structure

```
GeometryProject/src/main/java/org/example/geometryproject
├── MainApplication      JavaFX entry point
├── controller           main menu, pause menu and settings controllers (FXML)
├── core                 ConvexHull, Asteroid, Bullet, Explosion
├── main                 Game loop, Settings
└── utilities            Point, HullLine
```

## Run

Requirements: **JDK 21** and **Maven**. Run from the `GeometryProject` directory, because the ship shape file is read from there.

```bash
cd GeometryProject
mvn javafx:run
```

## Tests

The geometry code is covered with **JUnit 5** unit tests (hull of a square and of a triangle with interior points,
bounding box, point-in-polygon, rotation and translation):

```bash
cd GeometryProject
mvn test
```

The tests also run on every push through GitHub Actions.

## Tech stack

Java 21, JavaFX 21 (controls, FXML, media), Maven, JUnit 5.
