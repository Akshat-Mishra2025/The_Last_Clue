package gui;

import java.awt.Point;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Reusable javax.swing.Timer animation utilities: easing curves, tweening, shake,
 * value interpolation, and one-shot delayed callbacks.
 */
public final class AnimationTimer {
    private AnimationTimer() { }

    public interface FloatStep { void update(float value); }

    public static float easeOutCubic(float t) {
        t = clamp01(t);
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }

    public static float easeInOutCubic(float t) {
        t = clamp01(t);
        return t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    }

    public static float easeOutBack(float t) {
        t = clamp01(t);
        float c1 = 1.70158f;
        float c3 = c1 + 1f;
        return 1f + c3 * (float) Math.pow(t - 1f, 3) + c1 * (float) Math.pow(t - 1f, 2);
    }

    public static float clamp01(float t) { return Math.max(0f, Math.min(1f, t)); }

    public static float lerp(float a, float b, float t) { return a + (b - a) * clamp01(t); }

    public static int lerpInt(int a, int b, float t) { return Math.round(lerp(a, b, t)); }

    public static Timer animate(int durationMs, FloatStep step, Runnable onComplete) {
        if (!Theme.isAnimationsEnabled() || durationMs <= 0) {
            step.update(1f);
            if (onComplete != null) onComplete.run();
            return null;
        }
        final long start = System.currentTimeMillis();
        final Timer[] holder = new Timer[1];
        Timer timer = new Timer(16, e -> {
            long elapsed = System.currentTimeMillis() - start;
            float p = clamp01((float) elapsed / durationMs);
            step.update(p);
            if (p >= 1f) {
                holder[0].stop();
                if (onComplete != null) onComplete.run();
            }
        });
        holder[0] = timer;
        timer.setRepeats(true);
        timer.start();
        return timer;
    }

    public static Timer animate(int durationMs, FloatStep step) {
        return animate(durationMs, step, null);
    }

    public static Timer delay(int ms, Runnable action) {
        Timer t = new Timer(Math.max(1, ms), e -> {
            ((Timer) e.getSource()).stop();
            if (action != null) action.run();
        });
        t.setRepeats(false);
        t.start();
        return t;
    }

    public static void shake(JComponent comp, int amplitude, int durationMs) {
        if (comp == null || !Theme.isAnimationsEnabled()) return;
        final Point base = comp.getLocation();
        animate(durationMs, p -> {
            float decay = 1f - p;
            int dx = Math.round((float) Math.sin(p * Math.PI * 8f) * amplitude * decay);
            comp.setLocation(base.x + dx, base.y);
            if (comp.getParent() != null) comp.getParent().repaint();
        }, () -> comp.setLocation(base));
    }

    public static float pulse(long timeMs, float periodMs) {
        return 0.5f + 0.5f * (float) Math.sin((timeMs / periodMs) * Math.PI * 2.0);
    }
}
