package com.isekai.core.client;

import com.isekai.core.Progress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private final CompoundTag d;
    private final boolean status;

    private MenuScreen(CompoundTag d) {
        super(Component.translatable("screen.isekai." + d.getString("screen")));
        this.d = d;
        this.status = d.getString("screen").equals("status");
    }

    public static void open(CompoundTag tag) { Minecraft.getInstance().setScreen(new MenuScreen(tag)); }

    private void send(String cmd) {
        if (minecraft != null && minecraft.player != null) minecraft.player.connection.sendCommand(cmd);
    }

    private void button(Component label, int x, int y, int w, String cmd, boolean active) {
        Button b = Button.builder(label, btn -> send(cmd)).bounds(x, y, w, 20).build();
        b.active = active;
        addRenderableWidget(b);
    }

    @Override
    protected void init() {
        int x = width / 2, y = 70;
        if (status) {
            String[] keys = {"str", "vit", "agi", "int"};
            for (int i = 0; i < keys.length; i++)
                button(Component.literal("+"), x + 80, y + i * 24, 20, "isekai up " + keys[i], d.getInt("points") > 0);
        } else {
            int active = d.getInt("quest");
            for (int i = 0; i < Progress.QUESTS.size(); i++) {
                Progress.Quest q = Progress.QUESTS.get(i);
                Component label = Component.translatable("quest.isekai." + q.mob(), q.goal());
                if (i == active) label = label.copy().append(" [" + d.getInt("progress") + "/" + q.goal() + "]");
                button(label, x - 152 + (i % 2) * 154, y + (i / 2) * 22, 150, "isekai accept " + i, active < 0);
            }
            boolean done = active >= 0 && d.getInt("progress") >= Progress.QUESTS.get(active).goal();
            button(Component.translatable("button.isekai.claim"), x - 152, y + 114, 150, "isekai claim", done);
            button(Component.translatable("button.isekai.abandon"), x + 2, y + 114, 150, "isekai abandon", active >= 0);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        int x = width / 2, y = 70;
        g.fill(x - 160, 20, x + 160, y + 140, 0xD0140F2E);
        g.renderOutline(x - 160, 20, 320, y + 120, 0xFFE0B84A);
        g.drawCenteredString(font, title, x, 28, 0xFFE0B84A);
        g.drawCenteredString(font, Component.translatable("screen.isekai.level", d.getInt("level"), d.getInt("xp"), d.getInt("needed")), x, 42, 0xFFFFFF);
        if (status) {
            g.drawCenteredString(font, Component.translatable("screen.isekai.points", d.getInt("points"), d.getInt("maxmana")), x, 54, 0x88DDFF);
            String[] keys = {"str", "vit", "agi", "int"};
            for (int i = 0; i < keys.length; i++)
                g.drawString(font, Component.translatable("stat.isekai." + keys[i], d.getInt(keys[i])), x - 110, y + 6 + i * 24, 0xFFFFFF);
        }
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
