package com.olympus.quiz.graphics;

import com.olympus.quiz.model.EnemyDefinition.BackdropTheme;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

/**
 * Renders 9 distinct atmospheric Greek mythology indie 2D battle backdrops
 * with classical fluted Doric columns, silhouettes, and Greek meander marble floor friezes.
 */
public final class BackdropRenderer {

    public void render(GraphicsContext gc, BackdropTheme theme, double w, double h, double timeSec) {
        double groundY = h * 0.77;

        switch (theme) {
            case GATES_OF_TROY -> {
                drawSky(gc, w, groundY, "#1D2B4C", "#6A4B5C", "#E08E5A");
                drawCelestial(gc, w * 0.78, h * 0.24, 34, Color.web("#FFE49E", 0.90), Color.web("#FF9F5A", 0.25));
                drawMountains(gc, w, groundY, Color.web("#2B2335"), 0.55);
                drawTroyWalls(gc, w, groundY, false);
                drawDoricColumns(gc, w, groundY, Color.web("#3D3140"), Color.web("#5B4A58"));
                drawMarbleFloor(gc, w, h, groundY, "#4A3A3A", "#2C2229", "#C99A5B");
            }
            case MYCENAEAN_CAMP -> {
                drawSky(gc, w, groundY, "#191229", "#5C2235", "#D95D39");
                drawCelestial(gc, w * 0.25, h * 0.22, 28, Color.web("#FF9B71", 0.85), Color.web("#E03E36", 0.28));
                drawMountains(gc, w, groundY, Color.web("#241522"), 0.60);
                drawCampTents(gc, w, groundY);
                drawDoricColumns(gc, w, groundY, Color.web("#331D27"), Color.web("#57313C"));
                drawMarbleFloor(gc, w, h, groundY, "#3F262A", "#231419", "#D8824B");
            }
            case WOODEN_HORSE -> {
                drawSky(gc, w, groundY, "#140E1C", "#4E1B24", "#C84B24");
                drawMountains(gc, w, groundY, Color.web("#1D111A"), 0.50);
                drawTroyWalls(gc, w, groundY, true);
                drawWoodenHorseSilhouette(gc, w * 0.50, groundY);
                drawDoricColumns(gc, w, groundY, Color.web("#2E1A1E"), Color.web("#543235"));
                drawMarbleFloor(gc, w, h, groundY, "#382321", "#1F1314", "#E68A3E");
            }
            case NEMEAN_RUINS -> {
                drawSky(gc, w, groundY, "#102833", "#275359", "#C29B59");
                drawCelestial(gc, w * 0.52, h * 0.22, 30, Color.web("#FFF0B8", 0.85), Color.web("#E0B96B", 0.24));
                drawMountains(gc, w, groundY, Color.web("#1C3236"), 0.52);
                drawRuinedTemple(gc, w * 0.5, groundY, Color.web("#2A4143"));
                drawDoricColumns(gc, w, groundY, Color.web("#2D3F3D"), Color.web("#4D665E"));
                drawMarbleFloor(gc, w, h, groundY, "#3C463B", "#212A24", "#C6A85B");
            }
            case SCAMANDER_PLAINS -> {
                drawSky(gc, w, groundY, "#211229", "#782936", "#E8A24A");
                drawCelestial(gc, w * 0.72, h * 0.25, 36, Color.web("#FFD57A", 0.9), Color.web("#E66C37", 0.26));
                drawMountains(gc, w, groundY, Color.web("#331926"), 0.58);
                drawDoricColumns(gc, w, groundY, Color.web("#42222B"), Color.web("#6D3D41"));
                drawMarbleFloor(gc, w, h, groundY, "#4A2E2B", "#2B181A", "#E6B954");
            }
            case GORGON_CAVERN -> {
                drawSky(gc, w, groundY, "#0A1419", "#133133", "#245C53");
                drawStalactites(gc, w, h);
                drawCelestial(gc, w * 0.50, h * 0.34, 42, Color.web("#4AE6B0", 0.20), Color.web("#26A67D", 0.12));
                drawDoricColumns(gc, w, groundY, Color.web("#152B2B"), Color.web("#29524D"));
                drawMarbleFloor(gc, w, h, groundY, "#213838", "#101E20", "#42C79A");
            }
            case BRIDGE_OF_FATE -> {
                drawSky(gc, w, groundY, "#090817", "#231542", "#5A2E7A");
                drawStars(gc, w, groundY, timeSec);
                drawCelestial(gc, w * 0.50, h * 0.24, 34, Color.web("#E8D6FF", 0.85), Color.web("#A864F5", 0.24));
                drawDoricColumns(gc, w, groundY, Color.web("#211838"), Color.web("#44306B"));
                drawMarbleFloor(gc, w, h, groundY, "#2D2147", "#161026", "#B978F5");
            }
            case CLOUD_PARTHENON -> {
                drawSky(gc, w, groundY, "#12244A", "#2C5891", "#9EC8E8");
                drawStars(gc, w, groundY * 0.55, timeSec);
                drawClouds(gc, w, groundY, timeSec, Color.web("#EAF3FF", 0.28));
                drawParthenon(gc, w * 0.50, groundY, Color.web("#D4DCE8", 0.35));
                drawDoricColumns(gc, w, groundY, Color.web("#546B8A"), Color.web("#8CA3BF"));
                drawMarbleFloor(gc, w, h, groundY, "#4E5C73", "#2A3447", "#F2CE6B");
            }
            case MOUNT_OLYMPUS -> {
                drawSky(gc, w, groundY, "#0A0C20", "#292252", "#6B4F8A");
                drawStars(gc, w, groundY * 0.65, timeSec);
                drawClouds(gc, w, groundY, timeSec * 1.4, Color.web("#B39CE8", 0.24));
                drawParthenon(gc, w * 0.50, groundY, Color.web("#FFE596", 0.30));
                drawDoricColumns(gc, w, groundY, Color.web("#332D52"), Color.web("#665B96"));
                // Periodic distant Olympus lightning flash
                double cycle = timeSec % 4.7;
                if (cycle < 0.14) {
                    gc.setFill(Color.web("#FFF8C4", 0.16));
                    gc.fillRect(0, 0, w, groundY);
                    drawBackgroundBolt(gc, w * 0.64, 0, groundY * 0.72);
                }
                drawMarbleFloor(gc, w, h, groundY, "#3A3352", "#1C182E", "#FFE066");
            }
        }
    }

    public Color ambientEmberColor(BackdropTheme theme) {
        return switch (theme) {
            case GATES_OF_TROY, MYCENAEAN_CAMP, WOODEN_HORSE -> Color.web("#FF9B42");
            case NEMEAN_RUINS, SCAMANDER_PLAINS -> Color.web("#F5CF6B");
            case GORGON_CAVERN -> Color.web("#42E3A9");
            case BRIDGE_OF_FATE -> Color.web("#C78CFF");
            case CLOUD_PARTHENON -> Color.web("#A8E1FF");
            case MOUNT_OLYMPUS -> Color.web("#FFF07C");
        };
    }

    private void drawSky(GraphicsContext gc, double w, double h, String top, String mid, String bot) {
        LinearGradient grad = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web(top)),
                new Stop(0.55, Color.web(mid)),
                new Stop(1.0, Color.web(bot)));
        gc.setFill(grad);
        gc.fillRect(0, 0, w, h);
    }

    private void drawCelestial(GraphicsContext gc, double cx, double cy, double r, Color core, Color halo) {
        gc.setFill(halo);
        gc.fillOval(cx - r * 1.9, cy - r * 1.9, r * 3.8, r * 3.8);
        gc.setFill(core);
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
    }

    private void drawStars(GraphicsContext gc, double w, double maxH, double timeSec) {
        for (int i = 0; i < 42; i++) {
            double sx = ((i * 197.3) % 1.0) * w;
            double sy = ((i * 83.7) % 1.0) * maxH * 0.85;
            double twinkle = Math.max(0.15, Math.min(1.0, 0.55 + 0.45 * Math.sin(timeSec * 2.4 + i)));
            gc.setFill(Color.rgb(255, 250, 230, twinkle * 0.85));
            double size = (i % 4 == 0) ? 3 : 2;
            gc.fillRect(sx, sy, size, size);
        }
    }

    private void drawClouds(GraphicsContext gc, double w, double groundY, double timeSec, Color color) {
        gc.setFill(color);
        for (int i = 0; i < 5; i++) {
            double cx = ((i * 290 + timeSec * (12 + i * 3)) % (w + 260)) - 130;
            double cy = groundY - 40 - (i % 3) * 32;
            gc.fillRoundRect(cx, cy, 170 + (i % 2) * 50, 26, 20, 20);
            gc.fillRoundRect(cx + 30, cy - 12, 110, 22, 18, 18);
        }
    }

    private void drawMountains(GraphicsContext gc, double w, double groundY, Color color, double heightFactor) {
        gc.setFill(color);
        double[] xs = {0, w * 0.14, w * 0.30, w * 0.48, w * 0.66, w * 0.84, w, w, 0};
        double[] ys = {
                groundY - 40,
                groundY - groundY * 0.32 * heightFactor,
                groundY - groundY * 0.18 * heightFactor,
                groundY - groundY * 0.40 * heightFactor,
                groundY - groundY * 0.22 * heightFactor,
                groundY - groundY * 0.35 * heightFactor,
                groundY - 45,
                groundY,
                groundY
        };
        gc.fillPolygon(xs, ys, xs.length);
    }

    private void drawTroyWalls(GraphicsContext gc, double w, double groundY, boolean burning) {
        gc.setFill(Color.web(burning ? "#251418" : "#3A2C34"));
        double wallY = groundY - 58;
        gc.fillRect(w * 0.15, wallY, w * 0.70, 58);
        for (double x = w * 0.15; x < w * 0.85; x += 28) {
            gc.fillRect(x, wallY - 12, 16, 12);
        }
        // Central gate arch
        gc.setFill(Color.web("#140D14"));
        gc.fillRoundRect(w * 0.46, groundY - 44, w * 0.08, 48, 22, 22);
    }

    private void drawCampTents(GraphicsContext gc, double w, double groundY) {
        gc.setFill(Color.web("#331820"));
        double[] centers = {w * 0.22, w * 0.36, w * 0.65, w * 0.80};
        for (double cx : centers) {
            gc.fillPolygon(
                    new double[]{cx - 34, cx, cx + 34},
                    new double[]{groundY, groundY - 48, groundY},
                    3
            );
        }
    }

    private void drawWoodenHorseSilhouette(GraphicsContext gc, double cx, double groundY) {
        gc.setFill(Color.web("#1C0E10"));
        // Body
        gc.fillRect(cx - 42, groundY - 76, 82, 34);
        // Legs
        gc.fillRect(cx - 36, groundY - 42, 12, 42);
        gc.fillRect(cx + 22, groundY - 42, 12, 42);
        // Neck & head
        gc.fillPolygon(
                new double[]{cx + 20, cx + 46, cx + 62, cx + 48, cx + 30},
                new double[]{groundY - 74, groundY - 118, groundY - 106, groundY - 94, groundY - 62},
                5
        );
    }

    private void drawRuinedTemple(GraphicsContext gc, double cx, double groundY, Color color) {
        gc.setFill(color);
        gc.fillRect(cx - 110, groundY - 12, 220, 12);
        for (int i = -2; i <= 2; i++) {
            double colH = (i == 0) ? 55 : (i == 1 ? 82 : 95);
            gc.fillRect(cx + i * 42 - 8, groundY - 12 - colH, 16, colH);
        }
    }

    private void drawParthenon(GraphicsContext gc, double cx, double groundY, Color color) {
        gc.setFill(color);
        // Pediment triangle
        gc.fillPolygon(
                new double[]{cx - 150, cx, cx + 150},
                new double[]{groundY - 108, groundY - 152, groundY - 108},
                3
        );
        gc.fillRect(cx - 144, groundY - 108, 288, 12);
        for (int i = -3; i <= 3; i++) {
            gc.fillRect(cx + i * 42 - 7, groundY - 96, 14, 96);
        }
    }

    private void drawStalactites(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#0A1A1D"));
        for (int i = 0; i < 16; i++) {
            double sx = i * (w / 15.0);
            double len = 30 + ((i * 37) % 58);
            gc.fillPolygon(new double[]{sx - 18, sx, sx + 18}, new double[]{0, len, 0}, 3);
        }
    }

    private void drawDoricColumns(GraphicsContext gc, double w, double groundY, Color shadow, Color highlight) {
        double[] positions = {w * 0.04, w * 0.96 - 38};
        for (double x : positions) {
            gc.setFill(shadow);
            gc.fillRect(x, 0, 38, groundY);
            gc.setFill(highlight);
            gc.fillRect(x + 6, 0, 6, groundY);
            gc.fillRect(x + 18, 0, 5, groundY);
            // Base plinth
            gc.setFill(highlight);
            gc.fillRect(x - 6, groundY - 14, 50, 14);
        }
    }

    private void drawMarbleFloor(GraphicsContext gc, double w, double h, double groundY,
                                 String topHex, String botHex, String friezeHex) {
        LinearGradient floorGrad = new LinearGradient(0, groundY, 0, h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web(topHex)),
                new Stop(1.0, Color.web(botHex)));
        gc.setFill(floorGrad);
        gc.fillRect(0, groundY, w, h - groundY);

        // Greek meander / gold trim frieze along arena floor edge
        gc.setFill(Color.web(friezeHex, 0.85));
        gc.fillRect(0, groundY, w, 3);
        gc.setFill(Color.web(friezeHex, 0.42));
        for (double x = 8; x < w; x += 28) {
            gc.fillRect(x, groundY + 6, 16, 3);
            gc.fillRect(x + 13, groundY + 6, 3, 9);
            gc.fillRect(x + 6, groundY + 12, 10, 3);
        }
    }

    private void drawBackgroundBolt(GraphicsContext gc, double x, double yStart, double yEnd) {
        gc.setStroke(Color.web("#FFF8B8", 0.85));
        gc.setLineWidth(3);
        double curX = x;
        double curY = yStart;
        double step = (yEnd - yStart) / 6.0;
        for (int i = 0; i < 6; i++) {
            double nextX = curX + ((i % 2 == 0) ? -18 : 22);
            double nextY = curY + step;
            gc.strokeLine(curX, curY, nextX, nextY);
            curX = nextX;
            curY = nextY;
        }
    }
}
