package com.isekai.monstros;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.world.entity.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

@Mod(MonsterMod.ID)
public class MonsterMod {
    public static final String ID = "isekai_monstros";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final RegistryObject<EntityType<IsekaiMonster>> GOBLIN = ENTITIES.register("goblin",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.4f).build("goblin"));
    public static final RegistryObject<EntityType<IsekaiMonster>> ARCANE_SLIME = ENTITIES.register("arcane_slime",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.0f, 0.9f).build("arcane_slime"));
    public static final RegistryObject<EntityType<IsekaiMonster>> HELL_WOLF = ENTITIES.register("hell_wolf",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.9f, 1.1f).fireImmune().build("hell_wolf"));
    public static final RegistryObject<EntityType<IsekaiMonster>> CRYSTAL_SPIDER = ENTITIES.register("crystal_spider",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 0.9f).build("crystal_spider"));
    public static final RegistryObject<EntityType<IsekaiMonster>> WRAITH = ENTITIES.register("wraith",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 2.0f).build("wraith"));
    public static final RegistryObject<EntityType<IsekaiMonster>> DARK_MAGE = ENTITIES.register("dark_mage",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 2.0f).build("dark_mage"));
    public static final RegistryObject<EntityType<IsekaiMonster>> CURSED_KNIGHT = ENTITIES.register("cursed_knight",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.8f, 2.1f).build("cursed_knight"));
    public static final RegistryObject<EntityType<IsekaiMonster>> CRYSTAL_GOLEM = ENTITIES.register("crystal_golem",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 2.7f).build("crystal_golem"));
    public static final RegistryObject<EntityType<DemonLord>> DEMON_LORD = ENTITIES.register("demon_lord",
            () -> EntityType.Builder.<DemonLord>of(DemonLord::new, MobCategory.MONSTER).sized(1.4f, 3.4f).fireImmune().build("demon_lord"));

    static {
        ITEMS.register("goblin_egg", () -> new ForgeSpawnEggItem(GOBLIN, 4880946, 14266940, new Item.Properties()));
        ITEMS.register("arcane_slime_egg", () -> new ForgeSpawnEggItem(ARCANE_SLIME, 6963152, 10217471, new Item.Properties()));
        ITEMS.register("hell_wolf_egg", () -> new ForgeSpawnEggItem(HELL_WOLF, 2757652, 16742938, new Item.Properties()));
        ITEMS.register("crystal_spider_egg", () -> new ForgeSpawnEggItem(CRYSTAL_SPIDER, 2831184, 7336703, new Item.Properties()));
        ITEMS.register("wraith_egg", () -> new ForgeSpawnEggItem(WRAITH, 1774896, 7336703, new Item.Properties()));
        ITEMS.register("dark_mage_egg", () -> new ForgeSpawnEggItem(DARK_MAGE, 3806294, 13656319, new Item.Properties()));
        ITEMS.register("cursed_knight_egg", () -> new ForgeSpawnEggItem(CURSED_KNIGHT, 3816776, 4259728, new Item.Properties()));
        ITEMS.register("crystal_golem_egg", () -> new ForgeSpawnEggItem(CRYSTAL_GOLEM, 4935782, 10217471, new Item.Properties()));
        ITEMS.register("demon_lord_egg", () -> new ForgeSpawnEggItem(DEMON_LORD, 4853528, 16742938, new Item.Properties()));
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.isekai_monstros"))
                .icon(() -> new ItemStack(Items.WITHER_SKELETON_SKULL))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
    }

    public MonsterMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(GOBLIN.get(), IsekaiMonster.stats(18, 3, 0.32, 0).build());
        e.put(ARCANE_SLIME.get(), IsekaiMonster.stats(22, 4, 0.26, 0).build());
        e.put(HELL_WOLF.get(), IsekaiMonster.stats(28, 6, 0.36, 0).build());
        e.put(CRYSTAL_SPIDER.get(), IsekaiMonster.stats(30, 5, 0.33, 4).build());
        e.put(WRAITH.get(), IsekaiMonster.stats(32, 6, 0.28, 0).build());
        e.put(DARK_MAGE.get(), IsekaiMonster.stats(30, 5, 0.25, 0).build());
        e.put(CURSED_KNIGHT.get(), IsekaiMonster.stats(55, 8, 0.26, 10).build());
        e.put(CRYSTAL_GOLEM.get(), IsekaiMonster.stats(90, 11, 0.21, 10).build());
        e.put(DEMON_LORD.get(), IsekaiMonster.stats(500, 15, 0.28, 12).build());
    }
}
