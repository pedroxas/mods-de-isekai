package com.isekai.magia;

import com.isekai.core.Progress;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StaffItem extends Item {
    public enum Element { FIRE, WATER, EARTH, AIR }
    private final Element element;

    public StaffItem(Element element, Properties p) { super(p); this.element = element; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(stack);
        int cost = element == Element.AIR ? 15 : 25;
        if (!player.getAbilities().instabuild && !Progress.useMana(sp, cost)) {
            sp.displayClientMessage(Component.translatable("msg.isekai.no_mana"), true);
            return InteractionResultHolder.fail(stack);
        }
        ServerLevel world = sp.serverLevel();
        float power = 6f + Progress.stat(sp, "int") * 0.6f;
        Vec3 look = sp.getLookAngle();
        switch (element) {
            case FIRE -> {
                beam(world, sp, ParticleTypes.FLAME, 9);
                for (LivingEntity t : targets(world, sp, 9, 0.85)) { hit(sp, t, power + 2); t.setSecondsOnFire(5); }
            }
            case WATER -> {
                beam(world, sp, ParticleTypes.SPLASH, 8);
                sp.heal(4f + Progress.stat(sp, "int") * 0.2f);
                sp.clearFire();
                for (LivingEntity t : targets(world, sp, 8, 0.8)) {
                    hit(sp, t, power * 0.7f);
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                    t.knockback(1.0, -look.x, -look.z);
                }
            }
            case EARTH -> {
                world.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, sp.getX(), sp.getY() + 0.2, sp.getZ(), 40, 3, 0.1, 3, 0.01);
                sp.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
                for (LivingEntity t : targets(world, sp, 5, -1)) {
                    hit(sp, t, power);
                    t.setDeltaMovement(t.getDeltaMovement().add(0, 0.8, 0));
                    t.hurtMarked = true;
                }
            }
            case AIR -> {
                for (LivingEntity t : targets(world, sp, 7, 0.6)) { hit(sp, t, power * 0.5f); t.knockback(2.0, -look.x, -look.z); }
                sp.setDeltaMovement(look.x * 1.4, look.y * 0.8 + 0.4, look.z * 1.4);
                sp.hurtMarked = true;
                sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80));
                world.sendParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 1, sp.getZ(), 30, 0.5, 0.5, 0.5, 0.1);
            }
        }
        world.playSound(null, sp.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1f, 1f);
        sp.getCooldowns().addCooldown(this, 30);
        return InteractionResultHolder.success(stack);
    }

    private static void hit(ServerPlayer sp, LivingEntity t, float dmg) {
        t.hurt(sp.damageSources().indirectMagic(sp, sp), dmg);
    }

    private static java.util.List<LivingEntity> targets(ServerLevel w, ServerPlayer sp, double range, double cone) {
        Vec3 look = sp.getLookAngle();
        return w.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(range), e ->
                e != sp && !(e instanceof Player) && !(e instanceof com.isekai.core.GuildMaster) && e.isAlive()
                        && e.distanceTo(sp) <= range && sp.hasLineOfSight(e)
                        && e.getBoundingBox().getCenter().subtract(sp.getEyePosition()).normalize().dot(look) >= cone);
    }

    private static void beam(ServerLevel w, ServerPlayer sp, ParticleOptions p, int len) {
        Vec3 from = sp.getEyePosition(), dir = sp.getLookAngle();
        for (double d = 1; d < len; d += 0.5) {
            Vec3 at = from.add(dir.scale(d));
            w.sendParticles(p, at.x, at.y - 0.2, at.z, 4, d * 0.05, d * 0.05, d * 0.05, 0.01);
        }
    }
}
