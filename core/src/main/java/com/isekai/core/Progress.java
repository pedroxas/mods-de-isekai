package com.isekai.core;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.UUID;

/** Status, niveis, mana e missoes. Tudo salvo no jogador (sobrevive a morte). */
public class Progress {
    public record Quest(String mob, int goal, int xp, String reward, int amount) {}
    public static final List<Quest> QUESTS = List.of(
            new Quest("goblin", 10, 150, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("arcane_slime", 8, 160, "isekai_equipamentos:mana_crystal", 3),
            new Quest("hell_wolf", 8, 220, "minecraft:golden_apple", 3),
            new Quest("crystal_spider", 8, 250, "isekai_equipamentos:mithril_ingot", 8),
            new Quest("wraith", 6, 280, "isekai_equipamentos:mana_crystal", 8),
            new Quest("dark_mage", 5, 350, "minecraft:ender_pearl", 6),
            new Quest("cursed_knight", 5, 450, "minecraft:diamond", 5),
            new Quest("crystal_golem", 4, 500, "minecraft:diamond", 8),
            new Quest("demon_lord", 1, 2000, "minecraft:netherite_ingot", 2));

    private static final UUID STR = UUID.fromString("6a1d7c10-0b1e-4c57-9a51-1a2b3c4d0001");
    private static final UUID VIT = UUID.fromString("6a1d7c10-0b1e-4c57-9a51-1a2b3c4d0002");
    private static final UUID AGI = UUID.fromString("6a1d7c10-0b1e-4c57-9a51-1a2b3c4d0003");

    public static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        CompoundTag kept = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, kept);
        if (!kept.contains("isekai")) {
            CompoundTag t = new CompoundTag();
            t.putInt("level", 1);
            t.putInt("quest", -1);
            t.putInt("mana", 100);
            kept.put("isekai", t);
        }
        return kept.getCompound("isekai");
    }

    public static int stat(Player p, String key) { return data(p).getInt(key); }
    public static int maxMana(Player p) { return 100 + stat(p, "int") * 5; }
    public static int needed(int level) { return 50 + (level - 1) * 35; }

    public static boolean useMana(ServerPlayer p, int cost) {
        CompoundTag d = data(p);
        if (d.getInt("mana") < cost) return false;
        d.putInt("mana", d.getInt("mana") - cost);
        showMana(p);
        return true;
    }

    private static void showMana(ServerPlayer p) {
        p.displayClientMessage(Component.literal("§bMana " + stat(p, "mana") + "/" + maxMana(p)), true);
    }

    public static void addXp(ServerPlayer p, int amount) {
        CompoundTag d = data(p);
        int xp = d.getInt("xp") + amount, level = d.getInt("level");
        while (level < 100 && xp >= needed(level)) {
            xp -= needed(level);
            level++;
            d.putInt("points", d.getInt("points") + 3);
            p.sendSystemMessage(Component.translatable("msg.isekai.levelup", level));
        }
        d.putInt("xp", xp);
        d.putInt("level", level);
    }

    private static void modifier(ServerPlayer p, Attribute attr, UUID id, double value, AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (value > 0) inst.addPermanentModifier(new AttributeModifier(id, "isekai", value, op));
    }

    public static void apply(ServerPlayer p) {
        modifier(p, Attributes.ATTACK_DAMAGE, STR, stat(p, "str") * 0.5, AttributeModifier.Operation.ADDITION);
        modifier(p, Attributes.MAX_HEALTH, VIT, stat(p, "vit"), AttributeModifier.Operation.ADDITION);
        modifier(p, Attributes.MOVEMENT_SPEED, AGI, Math.min(stat(p, "agi"), 50) * 0.01, AttributeModifier.Operation.MULTIPLY_BASE);
    }

    public static void open(ServerPlayer p, String screen) {
        CompoundTag t = data(p).copy();
        t.putString("screen", screen);
        t.putInt("needed", needed(t.getInt("level")));
        t.putInt("maxmana", maxMana(p));
        Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Net.Open(t));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p)) return;
        // Somente monstros da masmorra dao experiencia de nivel
        if (!e.getEntity().getTags().contains("isekai_dungeon")) return;
        String id = ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType()).getPath();
        int xp = switch (id) { case "goblin" -> 12; case "arcane_slime" -> 10; case "hell_wolf" -> 18; case "crystal_spider" -> 20;
                case "wraith" -> 25; case "dark_mage" -> 35; case "cursed_knight" -> 45; case "crystal_golem" -> 60; case "demon_lord" -> 800; default -> 5; };
        addXp(p, xp);
        p.displayClientMessage(Component.translatable("msg.isekai.xp", xp), true);
        CompoundTag d = data(p);
        int q = d.getInt("quest");
        if (q >= 0 && QUESTS.get(q).mob().equals(id) && d.getInt("progress") < QUESTS.get(q).goal()) {
            d.putInt("progress", d.getInt("progress") + 1);
            if (d.getInt("progress") >= QUESTS.get(q).goal()) p.sendSystemMessage(Component.translatable("msg.isekai.quest_done"));
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        CompoundTag d = data(p);
        int max = maxMana(p);
        if (d.getInt("mana") < max) {
            d.putInt("mana", Math.min(max, d.getInt("mana") + 4 + d.getInt("int") / 5));
            if (ForgeRegistries.ITEMS.getKey(p.getMainHandItem().getItem()).getNamespace().equals("isekai_magia")) showMana(p);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            apply(p);
            if (!data(p).getBoolean("welcomed")) {
                data(p).putBoolean("welcomed", true);
                p.sendSystemMessage(Component.translatable("msg.isekai.welcome"));
            }
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { apply(p); p.setHealth(p.getMaxHealth()); }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("isekai")
            .then(Commands.literal("status").executes(c -> { open(c.getSource().getPlayerOrException(), "status"); return 1; }))
            .then(Commands.literal("quests").executes(c -> { open(c.getSource().getPlayerOrException(), "quests"); return 1; }))
            .then(Commands.literal("up").then(Commands.argument("stat", StringArgumentType.word()).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                String s = StringArgumentType.getString(c, "stat");
                CompoundTag d = data(p);
                if (List.of("str", "vit", "agi", "int").contains(s) && d.getInt("points") > 0) {
                    d.putInt("points", d.getInt("points") - 1);
                    d.putInt(s, d.getInt(s) + 1);
                    apply(p);
                }
                open(p, "status");
                return 1;
            })))
            .then(Commands.literal("accept").then(Commands.argument("id", IntegerArgumentType.integer(0, QUESTS.size() - 1)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                CompoundTag d = data(p);
                if (d.getInt("quest") < 0) {
                    d.putInt("quest", IntegerArgumentType.getInteger(c, "id"));
                    d.putInt("progress", 0);
                }
                open(p, "quests");
                return 1;
            })))
            .then(Commands.literal("abandon").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                data(p).putInt("quest", -1);
                open(p, "quests");
                return 1;
            }))
            .then(Commands.literal("claim").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                CompoundTag d = data(p);
                int q = d.getInt("quest");
                if (q >= 0 && d.getInt("progress") >= QUESTS.get(q).goal()) {
                    Quest quest = QUESTS.get(q);
                    d.putInt("quest", -1);
                    ItemStack reward = new ItemStack(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(quest.reward())), quest.amount());
                    if (!p.getInventory().add(reward)) p.drop(reward, false);
                    addXp(p, quest.xp());
                }
                open(p, "quests");
                return 1;
            })));
    }
}
