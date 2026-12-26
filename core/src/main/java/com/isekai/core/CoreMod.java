package com.isekai.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

@Mod(CoreMod.ID)
public class CoreMod {
    public static final String ID = "isekai_core";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final RegistryObject<EntityType<GuildMaster>> GUILD_MASTER = ENTITIES.register("guild_master",
            () -> EntityType.Builder.of(GuildMaster::new, MobCategory.MISC).sized(0.6f, 1.95f).build("guild_master"));
    public static final RegistryObject<Item> EGG = ITEMS.register("guild_master_egg",
            () -> new ForgeSpawnEggItem(GUILD_MASTER, 0x23407a, 0xf0d070, new Item.Properties()));

    static { TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.isekai_core"))
                .icon(() -> new ItemStack(EGG.get()))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build()); }

    public CoreMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(GUILD_MASTER.get(),
                Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).build()));
        Net.register();
        MinecraftForge.EVENT_BUS.register(Progress.class);
    }
}
