package legacypets.core;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Everything one mod adds, listed in shared code; the Forge and Fabric entry points register what is listed here
 * (Forge: registry events / BiomeLoadingEvent; Fabric: Registry.register / BiomeModifications).
 */
public class ModContent {
    public final String modid;
    public final Map<ResourceLocation, EntityType<?>> entities = new LinkedHashMap<>();
    public final Map<ResourceLocation, Block> blocks = new LinkedHashMap<>();
    public final Map<ResourceLocation, Item> items = new LinkedHashMap<>();
    public final Map<ResourceLocation, SoundEvent> sounds = new LinkedHashMap<>();
    public final Map<EntityType<? extends LivingEntity>, Supplier<AttributeSupplier.Builder>> attributes = new LinkedHashMap<>();
    public final List<Spawn> spawns = new ArrayList<>();
    public final List<Placement<?>> placements = new ArrayList<>();

    public ModContent(String modid) { this.modid = modid; }

    public ResourceLocation id(String path) { return new ResourceLocation(modid, path); }

    public <T extends EntityType<?>> T entity(String name, T type) { entities.put(id(name), type); return type; }
    public <T extends Item> T item(String name, T item) { items.put(id(name), item); return item; }
    public <T extends Block> T block(String name, T block) { blocks.put(id(name), block); return block; }
    public SoundEvent sound(String name) { SoundEvent s = new SoundEvent(id(name)); sounds.put(id(name), s); return s; }
    public <T extends LivingEntity> void attributes(EntityType<T> type, Supplier<AttributeSupplier.Builder> attrs) { attributes.put(type, attrs); }

    /** Natural spawning in every biome of the given categories (added next to what is there; vanilla mobs stay). */
    public void spawn(EntityType<?> type, int weight, int min, int max, Biome.BiomeCategory... categories) { spawns.add(new Spawn(type, weight, min, max, categories)); }

    /** Where natural spawns may appear (vanilla keeps this table private; Forge opens it, Fabric uses an invoker mixin). */
    public <T extends Mob> void placement(EntityType<T> type, SpawnPlacements.SpawnPredicate<T> rule) { placements.add(new Placement<>(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rule)); }

    public static class Placement<T extends Mob> {
        public final EntityType<T> type; public final SpawnPlacements.Type where; public final Heightmap.Types heightmap; public final SpawnPlacements.SpawnPredicate<T> rule;
        Placement(EntityType<T> type, SpawnPlacements.Type where, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> rule) { this.type = type; this.where = where; this.heightmap = heightmap; this.rule = rule; }
    }

    public static class Spawn {
        public final EntityType<?> type; public final int weight, min, max; public final Biome.BiomeCategory[] categories;
        Spawn(EntityType<?> type, int weight, int min, int max, Biome.BiomeCategory[] categories) { this.type = type; this.weight = weight; this.min = min; this.max = max; this.categories = categories; }
    }
}
