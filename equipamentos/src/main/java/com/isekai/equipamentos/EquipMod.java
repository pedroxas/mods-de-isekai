package com.isekai.equipamentos;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.ForgeTier;

@Mod(EquipMod.ID)
public class EquipMod {
    public static final String ID = "isekai_equipamentos";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final RegistryObject<Block> MITHRIL_ORE = block("mithril_ore", () -> new DropExperienceBlock(
            BlockBehaviour.Properties.copy(Blocks.IRON_ORE).strength(4f, 4f), UniformInt.of(2, 5)));
    public static final RegistryObject<Block> MANA_ORE = block("mana_ore", () -> new DropExperienceBlock(
            BlockBehaviour.Properties.copy(Blocks.IRON_ORE).lightLevel(s -> 7), UniformInt.of(3, 7)));
    public static final RegistryObject<Item> MITHRIL = simple("mithril_ingot");
    public static final RegistryObject<Item> MANA_CRYSTAL = simple("mana_crystal");
    public static final RegistryObject<Item> DEMON_CORE = simple("demon_core");

    public static final ForgeTier MITHRIL_TIER = new ForgeTier(3, 900, 8f, 3f, 18,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(MITHRIL.get()));
    public static final ForgeTier MANA_TIER = new ForgeTier(3, 1400, 9f, 4f, 25,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(MANA_CRYSTAL.get()));
    public static final ForgeTier HERO_TIER = new ForgeTier(4, 2500, 10f, 6f, 22,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(DEMON_CORE.get()));

    public static final RegistryObject<Item> MITHRIL_SWORD = ITEMS.register("mithril_sword",
            () -> new SwordItem(MITHRIL_TIER, 3, -2.3f, new Item.Properties()));
    public static final RegistryObject<Item> MANA_BLADE = ITEMS.register("mana_blade",
            () -> new SwordItem(MANA_TIER, 3, -2.0f, new Item.Properties()));
    public static final RegistryObject<Item> HERO_SWORD = ITEMS.register("hero_sword",
            () -> new SwordItem(HERO_TIER, 4, -2.4f, new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> MITHRIL_PICKAXE = ITEMS.register("mithril_pickaxe",
            () -> new PickaxeItem(MITHRIL_TIER, 1, -2.8f, new Item.Properties()));

    public static final ArmorMaterial MITHRIL_ARMOR = new ArmorMaterial() {
        public int getDurabilityForType(ArmorItem.Type t) { return switch (t) { case HELMET -> 360; case CHESTPLATE -> 520; case LEGGINGS -> 490; case BOOTS -> 420; }; }
        public int getDefenseForType(ArmorItem.Type t) { return switch (t) { case HELMET, BOOTS -> 3; case CHESTPLATE -> 8; case LEGGINGS -> 6; }; }
        public int getEnchantmentValue() { return 20; }
        public net.minecraft.sounds.SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }
        public Ingredient getRepairIngredient() { return Ingredient.of(MITHRIL.get()); }
        public String getName() { return ID + ":mithril"; }
        public float getToughness() { return 2.5f; }
        public float getKnockbackResistance() { return 0.05f; }
    };
    public static final RegistryObject<Item> HELMET = armor("mithril_helmet", ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> CHESTPLATE = armor("mithril_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> LEGGINGS = armor("mithril_leggings", ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> BOOTS = armor("mithril_boots", ArmorItem.Type.BOOTS);

    static { TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.isekai_equipamentos"))
                .icon(() -> new ItemStack(HERO_SWORD.get()))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build()); }

    private static RegistryObject<Block> block(String name, java.util.function.Supplier<Block> s) {
        RegistryObject<Block> b = BLOCKS.register(name, s);
        ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
        return b;
    }
    private static RegistryObject<Item> simple(String n) { return ITEMS.register(n, () -> new Item(new Item.Properties())); }
    private static RegistryObject<Item> armor(String n, ArmorItem.Type t) {
        return ITEMS.register(n, () -> new ArmorItem(MITHRIL_ARMOR, t, new Item.Properties()));
    }

    public EquipMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
