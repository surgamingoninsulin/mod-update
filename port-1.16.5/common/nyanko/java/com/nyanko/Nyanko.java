package com.nyanko;

import com.nyanko.entity.EntityCatBox;
import com.nyanko.entity.EntityDebuNyanko;
import com.nyanko.entity.EntityNyanko;
import com.nyanko.item.ItemCatBox;
import com.nyanko.item.ItemLaserPointer;
import legacypets.core.ModContent;
import legacypets.core.SimpleConfig;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.biome.Biome;

/**
 * NyankoMod 1.2.3 (1.7.10), ported to 1.16.5. Cats with 16 coats, 9 eye colours and 3 tail types, three tame modes
 * (follow / stay in a territory / sit), the fat cat that rides on your head, a paper bag and a pot they climb into,
 * and a laser pointer. The old mod replaced the vanilla Ocelot; here Nyanko is its own mob and ocelots stay as they are.
 */
public final class Nyanko {
    public static final String MODID = "nyanko";
    public static final ModContent CONTENT = new ModContent(MODID);

    public static final EntityType<EntityNyanko> NYANKO = CONTENT.entity("nyanko",
            EntityType.Builder.of(EntityNyanko::new, MobCategory.CREATURE).sized(0.6F, 0.8F).clientTrackingRange(8).build("nyanko:nyanko"));
    public static final EntityType<EntityDebuNyanko> DEBU_NYANKO = CONTENT.entity("debunyanko",
            EntityType.Builder.of(EntityDebuNyanko::new, MobCategory.CREATURE).sized(0.6F, 0.55F).clientTrackingRange(8).build("nyanko:debunyanko"));
    public static final EntityType<EntityCatBox> KAMIBUKURO = CONTENT.entity("kamibukuro",
            EntityType.Builder.<EntityCatBox>of(EntityCatBox::new, MobCategory.MISC).sized(0.6F, 0.8F).clientTrackingRange(5).build("nyanko:kamibukuro"));
    public static final EntityType<EntityCatBox> TSUBO = CONTENT.entity("tsubo",
            EntityType.Builder.<EntityCatBox>of(EntityCatBox::new, MobCategory.MISC).sized(0.6F, 0.8F).clientTrackingRange(5).build("nyanko:tsubo"));

    public static final Item ITEM_KAMIBUKURO = CONTENT.item("kamibukuro", new ItemCatBox(() -> KAMIBUKURO, new Item.Properties().tab(CreativeModeTab.TAB_MISC)));
    public static final Item ITEM_TSUBO = CONTENT.item("tsubo", new ItemCatBox(() -> TSUBO, new Item.Properties().tab(CreativeModeTab.TAB_MISC)));
    public static final Item LASER_POINTER = CONTENT.item("laser_pointer", new ItemLaserPointer(new Item.Properties().tab(CreativeModeTab.TAB_MISC).durability(6000)));
    public static final Item NYANKO_EGG = CONTENT.item("nyanko_spawn_egg", new SpawnEggItem(NYANKO, 0xEFDE7D, 0x564434, new Item.Properties().tab(CreativeModeTab.TAB_MISC)));
    public static final Item DEBU_NYANKO_EGG = CONTENT.item("debunyanko_spawn_egg", new SpawnEggItem(DEBU_NYANKO, 0xF2F2F2, 0xE08A3C, new Item.Properties().tab(CreativeModeTab.TAB_MISC)));

    public static final SoundEvent SOUND_PAPER = CONTENT.sound("paper");
    public static final SoundEvent SOUND_WARE = CONTENT.sound("ware");

    /** Config: nyanko_sit — tame cats go and sit on beds, chests and lit furnaces. */
    public static boolean cfgNyankoSit = true;

    static {
        CONTENT.attributes(NYANKO, EntityNyanko::createAttributes);
        CONTENT.attributes(DEBU_NYANKO, EntityNyanko::createAttributes);
        // where the old mod's cats came from: the Ocelot's jungle spawns (now added next to the ocelots)
        CONTENT.spawn(NYANKO, 3, 1, 2, Biome.BiomeCategory.JUNGLE);
        CONTENT.placement(NYANKO, EntityNyanko::checkNyankoSpawnRules);
    }

    private Nyanko() { }

    /** Called by both loaders at start-up, after {@link legacypets.core.Platform#INSTANCE} is set. */
    public static void init() {
        SimpleConfig c = new SimpleConfig(MODID);
        cfgNyankoSit = c.getBoolean("nyanko_sit", true, "Tame cats sit down on beds, chests and lit furnaces");
        c.save();
    }
}
