package com.nyanko.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Where laser pointers are shining (server side). The old mod spawned a one-tick entity for this; a short-lived
 * list does the same job without an entity type that clients would have to know.
 */
public final class LaserPoints {
    private static final Map<Level, List<Spot>> SPOTS = new WeakHashMap<>();
    private static final class Spot { final Vec3 pos; final long until; Spot(Vec3 p, long u) { pos = p; until = u; } }

    private LaserPoints() { }

    public static synchronized void add(Level level, Vec3 pos) {
        SPOTS.computeIfAbsent(level, l -> new ArrayList<>()).add(new Spot(pos, level.getGameTime() + 4));
    }

    /** The nearest spot within the box half-sizes, or null. */
    public static synchronized Vec3 nearest(Level level, Vec3 from, double rx, double ry, double rz) {
        List<Spot> list = SPOTS.get(level);
        if (list == null) return null;
        long now = level.getGameTime();
        Vec3 best = null; double bestD = Double.MAX_VALUE;
        for (Iterator<Spot> it = list.iterator(); it.hasNext(); ) {
            Spot s = it.next();
            if (s.until < now) { it.remove(); continue; }
            if (Math.abs(s.pos.x - from.x) > rx || Math.abs(s.pos.y - from.y) > ry || Math.abs(s.pos.z - from.z) > rz) continue;
            double d = s.pos.distanceToSqr(from);
            if (d < bestD) { bestD = d; best = s.pos; }
        }
        return best;
    }
}
