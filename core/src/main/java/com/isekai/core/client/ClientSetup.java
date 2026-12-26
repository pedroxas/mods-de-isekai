package com.isekai.core.client;

import com.isekai.core.CoreMod;
import com.isekai.core.GuildMaster;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = CoreMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    static final KeyMapping STATUS = new KeyMapping("key.isekai.status", GLFW.GLFW_KEY_K, "key.categories.isekai");
    static final KeyMapping QUESTS = new KeyMapping("key.isekai.quests", GLFW.GLFW_KEY_J, "key.categories.isekai");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) { e.register(STATUS); e.register(QUESTS); }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(CoreMod.GUILD_MASTER.get(), ctx -> new HumanoidMobRenderer<GuildMaster, HumanoidModel<GuildMaster>>(
                ctx, new HumanoidModel<GuildMaster>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5f) {
            @Override
            public ResourceLocation getTextureLocation(GuildMaster g) {
                return new ResourceLocation(CoreMod.ID, "textures/entity/guild_master.png");
            }
        });
    }

    @Mod.EventBusSubscriber(modid = CoreMod.ID, value = Dist.CLIENT)
    public static class Keys {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            var player = Minecraft.getInstance().player;
            if (e.phase != TickEvent.Phase.END || player == null) return;
            while (STATUS.consumeClick()) player.connection.sendCommand("isekai status");
            while (QUESTS.consumeClick()) player.connection.sendCommand("isekai quests");
        }
    }
}
