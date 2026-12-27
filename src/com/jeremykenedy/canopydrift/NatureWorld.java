package com.jeremykenedy.canopydrift;

import java.util.Arrays;
import java.util.Random;

/** Seeded scene geometry. Animation is evaluated by the native vertex shader. */
final class NatureWorld {
    static final int STRIDE = 12;
    private float[] data = new float[65536];
    private int used;
    private final Random random = new Random(379184);
    private final boolean waterfall;
    private final int environment, season, species, fallStyle;

    NatureWorld(
            boolean waterfall,
            int environment,
            int season,
            int species,
            int leaves,
            int fallStyle) {
        this.waterfall = waterfall;
        this.environment = environment;
        this.season = season;
        this.species = species;
        this.fallStyle = fallStyle;
        terrain();
        if (waterfall) cascade();
        forest();
        for (int i = 0; i < leaves; i++) {
            float x = range(-12, 12), y = range(0, 14), z = range(-22, 7);
            particle(x, y, z, range(.07f, .18f), range(0, 6.28f), 6, leafColor());
        }
        for (int i = 0; i < (waterfall ? 100 : 65); i++) {
            particle(
                    range(-12, 12),
                    range(.3f, 10),
                    range(-30, 5),
                    range(.01f, .035f),
                    range(0, 6.28f),
                    8,
                    new float[] {.9f, .91f, .64f});
        }
    }

    float[] vertices() {
        return Arrays.copyOf(data, used);
    }

    private float range(float a, float b) {
        return a + random.nextFloat() * (b - a);
    }

    private static float ground(float x, float z) {
        return (float) (Math.sin(x * .27) * .17 + Math.cos(z * .21 + x * .12) * .13);
    }

    private void terrain() {
        for (int z = -42; z < 12; z++)
            for (int x = -22; x < 22; x++) {
                float[] color = {.12f, .19f, .085f};
                quad(
                        new float[] {x, ground(x, z), z},
                        new float[] {x + 1, ground(x + 1, z), z},
                        new float[] {x + 1, ground(x + 1, z + 1), z + 1},
                        new float[] {x, ground(x, z + 1), z + 1},
                        color,
                        0);
            }
        for (int i = 0; i < 95; i++) {
            float x = range(-19, 19), z = range(-36, 5);
            if (Math.abs(x) < 2.5f && z > -12) continue;
            rock(
                    x,
                    ground(x, z),
                    z,
                    range(.15f, .8f),
                    range(.12f, .45f),
                    range(.2f, .9f),
                    new float[] {.19f, .24f, .17f});
        }
        if (waterfall || environment == 1) {
            float extent = waterfall ? 7 : 2;
            for (int z = -34; z < 11; z++)
                for (int x = -12; x < 12; x++) {
                    float a = x * extent / 12, b = (x + 1) * extent / 12;
                    quad(
                            new float[] {a, .22f, z},
                            new float[] {b, .22f, z},
                            new float[] {b, .22f, z + 1},
                            new float[] {a, .22f, z + 1},
                            new float[] {.11f, .31f, .29f},
                            3);
                }
        }
    }

    private void forest() {
        for (int i = 0; i < (waterfall ? 44 : 82); i++) {
            float x = range(-23, 23), z = range(-40, 3);
            if (Math.abs(x) < (waterfall ? 7 : environment == 2 ? 6 : 3)) continue;
            float y = ground(x, z), height = range(6.5f, 13), radius = range(.19f, .47f);
            float lean = range(-1.1f, 1.1f);
            float[] bark =
                    species == 2 ? new float[] {.66f, .65f, .53f} : new float[] {.20f, .15f, .095f};
            cylinder(x, y, z, x + lean, y + height, z + .15f, radius, radius * .33f, bark);
            for (int j = 0; j < 6; j++) {
                float angle = j * 2.39996f + range(-.3f, .3f),
                        py = y + height * (.52f + j * .065f),
                        reach = range(1.6f, 3.6f);
                float bx = x + lean * .7f + (float) Math.cos(angle) * reach;
                float bz = z + (float) Math.sin(angle) * reach;
                float by = py + range(.4f, 1.6f);
                cylinder(x + lean * .6f, py, z, bx, by, bz, radius * .28f, .018f, bark);
                for (int k = 0; k < 80; k++) {
                    float lx = bx + range(-1.55f, 1.55f),
                            ly = by + range(-.7f, 1.0f),
                            lz = bz + range(-1.55f, 1.55f);
                    leaf(lx, ly, lz, range(.12f, .27f), range(0, 6.28f), leafColor());
                }
            }
            for (int r = 0; r < 4; r++) {
                float a = r * 1.57f;
                cylinder(
                        x,
                        y + .4f,
                        z,
                        x + (float) Math.cos(a) * radius * 3,
                        y - .04f,
                        z + (float) Math.sin(a) * radius * 3,
                        radius * .48f,
                        .015f,
                        bark);
            }
        }
        for (int i = 0; i < 150; i++) {
            float x = range(-16, 16), z = range(-30, 5), y = ground(x, z) + .06f;
            if (Math.abs(x) < (waterfall ? 7 : environment == 1 ? 2.3f : 1.8f)) continue;
            for (int j = 0; j < 7; j++) {
                float a = j * .8976f,
                        reach = range(.28f, .65f),
                        px = x + (float) Math.cos(a) * reach,
                        pz = z + (float) Math.sin(a) * reach;
                cylinder(
                        x,
                        y,
                        z,
                        px,
                        y + reach * .65f,
                        pz,
                        .009f,
                        .003f,
                        new float[] {.15f, .28f, .07f});
                for (int k = 1; k < 6; k++) {
                    float f = k / 6f;
                    leaf(
                            x + (px - x) * f,
                            y + reach * .65f * f,
                            z + (pz - z) * f,
                            reach * (1 - f) * .34f,
                            a,
                            new float[] {.11f, .27f, .075f});
                }
            }
        }
    }

    private void cascade() {
        for (int y = 0; y < 17; y++)
            for (int x = -24; x < 24; x++) {
                float a = x * .5f, b = (x + 1) * .5f, lo = y * .48f, hi = (y + 1) * .48f;
                float za = -12.4f + .28f * (float) Math.sin(a * 2.9f + lo * 3.5f);
                float zb = -12.4f + .28f * (float) Math.sin(b * 2.9f + lo * 3.5f);
                float zc = -12.4f + .28f * (float) Math.sin(b * 2.9f + hi * 3.5f);
                float zd = -12.4f + .28f * (float) Math.sin(a * 2.9f + hi * 3.5f);
                quad(
                        new float[] {a, lo, za},
                        new float[] {b, lo, zb},
                        new float[] {b, hi, zc},
                        new float[] {a, hi, zd},
                        environment == 2
                                ? new float[] {.38f, .24f, .15f}
                                : new float[] {.19f, .24f, .16f},
                        9);
            }
        for (int i = 0; i < 105; i++) {
            float x = range(-12, 12), y = range(-.4f, 8), z = -12 + range(-2, 1);
            if (Math.abs(x) < 2.5f) continue;
            float[] c =
                    environment == 2
                            ? new float[] {.38f, .24f, .15f}
                            : environment == 1
                                    ? new float[] {.27f, .31f, .26f}
                                    : new float[] {.16f, .24f, .12f};
            rock(x, y, z, range(.6f, 2.1f), range(.5f, 1.5f), range(.6f, 1.3f), c);
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 20; i++)
                rock(
                        side * range(2.4f, 5.5f),
                        range(0, 8),
                        range(-11.5f, -10.2f),
                        range(.5f, 1.0f),
                        range(.4f, 1.0f),
                        range(.5f, 1.2f),
                        new float[] {.21f, .28f, .17f});
        }
        int across = 32, down = 48;
        for (int j = 0; j < down; j++)
            for (int i = 0; i < across; i++) {
                float x = -2.4f + 4.8f * i / across, xx = -2.4f + 4.8f * (i + 1) / across;
                float y = .3f + 7.9f * j / down, yy = .3f + 7.9f * (j + 1) / down;
                if (fallStyle == 1 && Math.abs(x) < .25f) continue;
                float z = fallStyle == 2 ? -9.0f - (float) Math.floor(y / 2) * .7f : -9.8f;
                float zz = fallStyle == 2 ? -9.0f - (float) Math.floor(yy / 2) * .7f : -9.8f;
                quad(
                        new float[] {x, y, z},
                        new float[] {xx, y, z},
                        new float[] {xx, yy, zz},
                        new float[] {x, yy, zz},
                        new float[] {.67f, .82f, .80f},
                        4);
            }
        for (int i = 0; i < 260; i++) {
            particle(
                    range(-3, 3),
                    range(0, 5),
                    range(-10.2f, -7),
                    range(.1f, .4f),
                    range(0, 6.28f),
                    7,
                    new float[] {.75f, .85f, .82f});
        }
    }

    private float[] leafColor() {
        float[][] colors = {
            {.27f, .43f, .12f}, {.105f, .27f, .065f}, {.64f, .29f, .055f}, {.32f, .24f, .12f}
        };
        float[] c = colors[season % 4];
        float n = range(.72f, 1.3f);
        return new float[] {c[0] * n, c[1] * n, c[2] * n};
    }

    private void leaf(float x, float y, float z, float size, float angle, float[] color) {
        float dx = (float) Math.cos(angle) * size, dz = (float) Math.sin(angle) * size;
        float fx = -(float) Math.sin(angle) * size * 1.4f,
                fz = (float) Math.cos(angle) * size * 1.4f;
        float tilt = .22f + (float) Math.sin(x * 7 + z * 3) * .38f;
        quad(
                new float[] {x - dx - fx, y - tilt, z - dz - fz},
                new float[] {x + dx - fx, y - tilt, z + dz - fz},
                new float[] {x + dx + fx, y + tilt, z + dz + fz},
                new float[] {x - dx + fx, y + tilt, z - dz + fz},
                color,
                2);
    }

    private void particle(
            float x, float y, float z, float size, float angle, int material, float[] color) {
        float[] p = {x, y, z};
        float[] normal = {size, angle, 0};
        vertex(p, normal, color, -1, -1, material);
        vertex(p, normal, color, 1, -1, material);
        vertex(p, normal, color, 1, 1, material);
        vertex(p, normal, color, -1, -1, material);
        vertex(p, normal, color, 1, 1, material);
        vertex(p, normal, color, -1, 1, material);
    }

    private void rock(float x, float y, float z, float rx, float ry, float rz, float[] color) {
        for (int j = 0; j < 6; j++)
            for (int i = 0; i < 10; i++) {
                float a = i * 6.283185f / 10, b = (i + 1) * 6.283185f / 10;
                float p = -1.570796f + j * 3.141593f / 6, q = -1.570796f + (j + 1) * 3.141593f / 6;
                quad(
                        rockPoint(x, y, z, rx, ry, rz, a, p),
                        rockPoint(x, y, z, rx, ry, rz, b, p),
                        rockPoint(x, y, z, rx, ry, rz, b, q),
                        rockPoint(x, y, z, rx, ry, rz, a, q),
                        color,
                        9);
            }
    }

    private static float[] rockPoint(
            float x, float y, float z, float rx, float ry, float rz, float a, float p) {
        float rough = 1 + .12f * (float) Math.sin(a * 7 + p * 4);
        return new float[] {
            x + rx * (float) (Math.cos(a) * Math.cos(p)) * rough,
            y + ry * (float) Math.sin(p) * rough,
            z + rz * (float) (Math.sin(a) * Math.cos(p)) * rough
        };
    }

    private void cylinder(
            float ax,
            float ay,
            float az,
            float bx,
            float by,
            float bz,
            float ra,
            float rb,
            float[] c) {
        float dx = bx - ax,
                dy = by - ay,
                dz = bz - az,
                l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < .0001f) return;
        dx /= l;
        dy /= l;
        dz /= l;
        float ux = dy, uy = -dx, uz = 0, u = (float) Math.sqrt(ux * ux + uy * uy);
        if (u < .01f) {
            ux = 1;
            uy = 0;
            u = 1;
        }
        ux /= u;
        uy /= u;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
        for (int i = 0; i < 7; i++) {
            float a = i * 6.283185f / 7, b = (i + 1) * 6.283185f / 7;
            float[] n = {
                (float) Math.cos(a) * ux + (float) Math.sin(a) * vx,
                (float) Math.cos(a) * uy + (float) Math.sin(a) * vy,
                (float) Math.sin(a) * vz
            };
            float[] nn = {
                (float) Math.cos(b) * ux + (float) Math.sin(b) * vx,
                (float) Math.cos(b) * uy + (float) Math.sin(b) * vy,
                (float) Math.sin(b) * vz
            };
            quad(
                    new float[] {ax + n[0] * ra, ay + n[1] * ra, az + n[2] * ra},
                    new float[] {ax + nn[0] * ra, ay + nn[1] * ra, az + nn[2] * ra},
                    new float[] {bx + nn[0] * rb, by + nn[1] * rb, bz + nn[2] * rb},
                    new float[] {bx + n[0] * rb, by + n[1] * rb, bz + n[2] * rb},
                    c,
                    1);
        }
    }

    private void quad(float[] a, float[] b, float[] c, float[] d, float[] color, int material) {
        float ax = b[0] - a[0],
                ay = b[1] - a[1],
                az = b[2] - a[2],
                bx = c[0] - a[0],
                by = c[1] - a[1],
                bz = c[2] - a[2];
        float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < .000001f) return;
        float[] n = {nx / l, ny / l, nz / l};
        vertex(a, n, color, -1, -1, material);
        vertex(b, n, color, 1, -1, material);
        vertex(c, n, color, 1, 1, material);
        vertex(a, n, color, -1, -1, material);
        vertex(c, n, color, 1, 1, material);
        vertex(d, n, color, -1, 1, material);
    }

    private void vertex(float[] p, float[] n, float[] c, float u, float v, float material) {
        if (used + STRIDE > data.length) data = Arrays.copyOf(data, data.length * 2);
        for (float f : p) data[used++] = f;
        for (float f : n) data[used++] = f;
        for (float f : c) data[used++] = f;
        data[used++] = u;
        data[used++] = v;
        data[used++] = material;
    }
}
