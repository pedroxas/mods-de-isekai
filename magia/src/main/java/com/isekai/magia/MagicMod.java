package com.isekai.magia;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(MagicMod.ID)
public class MagicMod {
    public static final String ID = "isekai_magia";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final RegistryObject<Item> FIRE_STAFF = ITEMS.register("fire_staff",
            () -> new StaffItem(StaffItem.Element.FIRE, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> WATER_STAFF = ITEMS.register("water_staff",
            () -> new StaffItem(StaffItem.Element.WATER, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> EARTH_STAFF = ITEMS.register("earth_staff",
            () -> new StaffItem(StaffItem.Element.EARTH, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> AIR_STAFF = ITEMS.register("air_staff",
            () -> new StaffItem(StaffItem.Element.AIR, new Item.Properties().stacksTo(1)));
    static { TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.isekai_magia"))
                .icon(() -> new ItemStack(FIRE_STAFF.get()))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build()); }

    public MagicMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
