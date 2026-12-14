package legacypets.core;

import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;

import java.nio.file.Path;

/** The few things that differ between Forge and Fabric; each loader sets {@link #INSTANCE} first thing. */
public abstract class Platform {
    public static Platform INSTANCE;

    /** Packet that makes a non-living modded entity appear on clients (vanilla's only knows vanilla types). */
    public abstract Packet<?> spawnPacket(Entity entity);

    public abstract Path configDir();
}
