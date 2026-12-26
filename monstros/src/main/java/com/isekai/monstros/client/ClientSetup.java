package com.isekai.monstros.client;

import com.isekai.monstros.IsekaiMonster;
import com.isekai.monstros.MonsterMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@Mod.EventBusSubscriber(modid = MonsterMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        reg(e, MonsterMod.GOBLIN.get(), "goblin", true);
        reg(e, MonsterMod.ARCANE_SLIME.get(), "arcane_slime", false);
        reg(e, MonsterMod.HELL_WOLF.get(), "hell_wolf", true);
        reg(e, MonsterMod.CRYSTAL_SPIDER.get(), "crystal_spider", true);
        reg(e, MonsterMod.WRAITH.get(), "wraith", true);
        reg(e, MonsterMod.DARK_MAGE.get(), "dark_mage", true);
        reg(e, MonsterMod.CURSED_KNIGHT.get(), "cursed_knight", true);
        reg(e, MonsterMod.CRYSTAL_GOLEM.get(), "crystal_golem", true);
        reg(e, MonsterMod.DEMON_LORD.get(), "demon_lord", true);
    }

    private static <T extends IsekaiMonster> void reg(EntityRenderersEvent.RegisterRenderers e, EntityType<T> type, String name, boolean head) {
        e.registerEntityRenderer(type, ctx -> {
            GeoEntityRenderer<T> r = new GeoEntityRenderer<>(ctx,
                    new DefaultedEntityGeoModel<T>(new ResourceLocation(MonsterMod.ID, name), head));
            r.addRenderLayer(new AutoGlowingGeoLayer<>(r));
            return r;
        });
    }
}
