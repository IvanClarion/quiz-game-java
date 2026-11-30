package com.olympus.quiz.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Retro pixel-square particle emitter + floating combat callouts (damage, strikes, vanquished banners).
 */
public final class ParticleSystem {
    private static final class Particle {
        double x, y, vx, vy, size, life, maxLife, gravity;
        Color color;
    }

    private static final class FloatingText {
        double x, y, vy, life, maxLife, fontSize;
        String text;
        Color color;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final List<FloatingText> texts = new ArrayList<>();
    private final Random random = new Random();

    public void burst(double x, double y, Color primary, Color secondary, int count, double speed, double gravity) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double mag = speed * (0.35 + random.nextDouble() * 0.85);
            Particle p = new Particle();
            p.x = x + (random.nextDouble() - 0.5) * 18;
            p.y = y + (random.nextDouble() - 0.5) * 18;
            p.vx = Math.cos(angle) * mag;
            p.vy = Math.sin(angle) * mag - (gravity > 0 ? 45 : 0);
            p.size = 3 + random.nextInt(5);
            p.maxLife = 0.38 + random.nextDouble() * 0.45;
            p.life = p.maxLife;
            p.gravity = gravity;
            p.color = random.nextBoolean() ? primary : secondary;
            particles.add(p);
        }
    }

    public void spawnAmbientEmber(double width, double height, Color color) {
        if (particles.size() > 140) return;
        Particle p = new Particle();
        p.x = random.nextDouble() * width;
        p.y = height * (0.65 + random.nextDouble() * 0.35);
        p.vx = (random.nextDouble() - 0.5) * 24;
        p.vy = -(18 + random.nextDouble() * 34);
        p.size = 2 + random.nextInt(3);
        p.maxLife = 1.6 + random.nextDouble() * 1.6;
        p.life = p.maxLife;
        p.gravity = -4;
        p.color = color;
        particles.add(p);
    }

    public void addFloatingText(double x, double y, String text, Color color, double fontSize) {
        FloatingText ft = new FloatingText();
        ft.x = x;
        ft.y = y;
        ft.vy = -48;
        ft.maxLife = 1.35;
        ft.life = ft.maxLife;
        ft.text = text;
        ft.color = color;
        ft.fontSize = fontSize;
        texts.add(ft);
    }

    public void clear() {
        particles.clear();
        texts.clear();
    }

    public void update(double dt) {
        Iterator<Particle> pit = particles.iterator();
        while (pit.hasNext()) {
            Particle p = pit.next();
            p.life -= dt;
            if (p.life <= 0) {
                pit.remove();
                continue;
            }
            p.vy += p.gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }

        Iterator<FloatingText> tit = texts.iterator();
        while (tit.hasNext()) {
            FloatingText ft = tit.next();
            ft.life -= dt;
            if (ft.life <= 0) {
                tit.remove();
                continue;
            }
            ft.y += ft.vy * dt;
            ft.vy *= 0.96;
        }
    }

    public void render(GraphicsContext gc) {
        for (Particle p : particles) {
            double alpha = Math.max(0, Math.min(1, p.life / p.maxLife));
            gc.setGlobalAlpha(alpha);
            gc.setFill(p.color);
            gc.fillRect(Math.round(p.x), Math.round(p.y), p.size, p.size);
        }
        gc.setGlobalAlpha(1.0);

        gc.setTextAlign(TextAlignment.CENTER);
        for (FloatingText ft : texts) {
            double alpha = Math.max(0, Math.min(1, ft.life / (ft.maxLife * 0.65)));
            gc.setGlobalAlpha(alpha);
            gc.setFont(Font.font("Consolas", FontWeight.EXTRA_BOLD, ft.fontSize));
            gc.setFill(Color.rgb(12, 10, 18, 0.92));
            gc.fillText(ft.text, ft.x + 2, ft.y + 2);
            gc.setFill(ft.color);
            gc.fillText(ft.text, ft.x, ft.y);
        }
        gc.setGlobalAlpha(1.0);
    }
}
