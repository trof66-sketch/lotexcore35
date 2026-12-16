package dev.lotexcore.fx;

import dev.lotexcore.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Kill Effect «Lotex» (по видео): голубое свечение и кресты/ромбы → белый пиксельный взрыв-облако → огненный взрыв с дымом.
 * Всё — клиентские частицы, на сервер ничего не отправляется.
 */
public final class KillEffect {
    /** Цель, по которой мы недавно били. */
    public static LivingEntity target;
    public static long targetTime;
    private static Vec3d lastPos = Vec3d.ZERO;
    private static float lastHeight = 1f;

    private static final List<Fx> ACTIVE = new ArrayList<>();

    private KillEffect() {}

    private static final class Fx {
        final Vec3d pos; final float h; final int mode; int age;
        Fx(Vec3d pos, float h, int mode) { this.pos = pos; this.h = h; this.mode = mode; }
    }

    public static void onAttack(Entity e) {
        if (e instanceof LivingEntity le) { target = le; targetTime = System.currentTimeMillis(); }
    }

    public static void tick(MinecraftClient mc) {
        ClientWorld w = mc.world;
        if (w == null) { ACTIVE.clear(); target = null; return; }

        if (target != null) {
            boolean stale = System.currentTimeMillis() - targetTime > 6000;
            if (target.isDead() || target.getHealth() <= 0f || target.isRemoved()) {
                if (!stale && Modules.KILL_FX.enabled) ACTIVE.add(new Fx(lastPos, lastHeight, Modules.KILL_FX.mode));
                target = null;
            } else if (stale) {
                target = null;
            } else {
                lastPos = target.getPos(); lastHeight = target.getHeight();
            }
        }

        for (Iterator<Fx> it = ACTIVE.iterator(); it.hasNext(); ) {
            Fx f = it.next();
            play(w, f);
            if (++f.age > 40) it.remove();
        }
    }

    private static void play(ClientWorld w, Fx f) {
        switch (f.mode) {
            case 1 -> soul(w, f);
            case 2 -> blood(w, f);
            default -> lotex(w, f);
        }
    }

    // ───────── Lotex ─────────
    private static void lotex(ClientWorld w, Fx f) {
        Vec3d c = f.pos.add(0, f.h * 0.5, 0);
        int t = f.age;

        if (t == 0) w.playSound(c.x, c.y, c.z, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.6f, 1.6f, false);

        // Фаза 1 (0–15): голубое свечение, спираль и кресты/ромбы вокруг цели
        if (t < 16) {
            for (int i = 0; i < 3; i++) {
                double a = t * 0.55 + i * Math.PI * 2 / 3, rad = 0.75 - t * 0.02;
                double y = f.pos.y + (t / 16.0) * f.h;
                p(w, ParticleTypes.END_ROD, f.pos.x + Math.cos(a) * rad, y, f.pos.z + Math.sin(a) * rad, 0, 0.02, 0);
                p(w, ParticleTypes.SOUL_FIRE_FLAME, f.pos.x + Math.cos(a + 1) * rad, y, f.pos.z + Math.sin(a + 1) * rad, 0, 0.01, 0);
            }
            if (t % 2 == 0) for (int i = 0; i < 4; i++)
                p(w, ParticleTypes.ENCHANTED_HIT, c.x + rnd(0.7), c.y + rnd(0.7), c.z + rnd(0.7), rnd(0.05), 0.03, rnd(0.05));
        }

        // Фаза 2 (16–26): белое «пиксельное» облако
        if (t >= 16 && t < 27) {
            int n = t == 16 ? 40 : 10;
            for (int i = 0; i < n; i++)
                p(w, ParticleTypes.POOF, c.x + rnd(0.5), c.y + rnd(0.5), c.z + rnd(0.5), rnd(0.25), rnd(0.15) + 0.03, rnd(0.25));
            if (t == 16) w.playSound(c.x, c.y, c.z, SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE, SoundCategory.PLAYERS, 0.8f, 0.8f, false);
        }

        // Фаза 3 (28): огненный взрыв
        if (t == 28) {
            w.playSound(c.x, c.y, c.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.7f, 1.2f, false);
            p(w, ParticleTypes.EXPLOSION, c.x, c.y, c.z, 0, 0, 0);
            for (int i = 0; i < 60; i++) p(w, ParticleTypes.FLAME, c.x, c.y, c.z, rnd(0.45), Math.abs(rnd(0.4)) + 0.05, rnd(0.45));
            for (int i = 0; i < 25; i++) p(w, ParticleTypes.LAVA, c.x, c.y, c.z, rnd(0.3), Math.abs(rnd(0.3)), rnd(0.3));
            for (int i = 0; i < 30; i++) p(w, ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, rnd(0.25), Math.abs(rnd(0.25)) + 0.02, rnd(0.25));
        }
        if (t > 28 && t < 38) for (int i = 0; i < 4; i++)
            p(w, ParticleTypes.SMOKE, c.x + rnd(0.6), c.y + rnd(0.4), c.z + rnd(0.6), 0, 0.04, 0);
    }

    // ───────── Soul ─────────
    private static void soul(ClientWorld w, Fx f) {
        Vec3d c = f.pos;
        if (f.age == 0) w.playSound(c.x, c.y, c.z, SoundEvents.PARTICLE_SOUL_ESCAPE.value(), SoundCategory.PLAYERS, 1f, 1f, false);
        if (f.age < 30) for (int i = 0; i < 3; i++) {
            double a = f.age * 0.4 + i * 2.1;
            p(w, ParticleTypes.SOUL, c.x + Math.cos(a) * 0.5, c.y + f.age * f.h / 30.0, c.z + Math.sin(a) * 0.5, 0, 0.05, 0);
            p(w, ParticleTypes.SOUL_FIRE_FLAME, c.x + Math.cos(a + 3) * 0.4, c.y + f.age * f.h / 30.0, c.z + Math.sin(a + 3) * 0.4, 0, 0.03, 0);
        }
    }

    // ───────── Blood ─────────
    private static void blood(ClientWorld w, Fx f) {
        if (f.age > 3) return;
        Vec3d c = f.pos.add(0, f.h * 0.5, 0);
        for (int i = 0; i < 25; i++)
            p(w, ParticleTypes.DAMAGE_INDICATOR, c.x + rnd(0.3), c.y + rnd(0.3), c.z + rnd(0.3), rnd(0.2), rnd(0.2), rnd(0.2));
        for (int i = 0; i < 12; i++)
            p(w, ParticleTypes.CRIMSON_SPORE, c.x, c.y, c.z, rnd(0.2), rnd(0.2), rnd(0.2));
    }

    private static void p(ClientWorld w, ParticleEffect t, double x, double y, double z, double vx, double vy, double vz) {
        w.addParticle(t, true, x, y, z, vx, vy, vz);
    }
    private static double rnd(double r) { return (Math.random() * 2 - 1) * r; }
}
