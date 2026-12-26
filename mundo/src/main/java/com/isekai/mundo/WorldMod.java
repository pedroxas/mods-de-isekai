package com.isekai.mundo;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;

@Mod(WorldMod.ID)
public class WorldMod {
    public static final String ID = "isekai_mundo";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final RegistryObject<Block> RUNE_BRICK = BLOCKS.register("rune_brick",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_BRICKS).lightLevel(s -> 9)));
    public static final RegistryObject<Item> RUNE_ITEM = ITEMS.register("rune_brick",
            () -> new BlockItem(RUNE_BRICK.get(), new Item.Properties()));
    static { TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.isekai_mundo"))
                .icon(() -> new ItemStack(RUNE_ITEM.get()))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build()); }

    public WorldMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
