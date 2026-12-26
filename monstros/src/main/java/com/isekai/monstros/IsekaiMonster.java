package com.isekai.monstros;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class IsekaiMonster extends Monster implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public IsekaiMonster(EntityType<? extends IsekaiMonster> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder stats(double hp, double dmg, double speed, double armor) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, hp).add(Attributes.ATTACK_DAMAGE, dmg)
                .add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.ARMOR, armor)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        if (getType() == MonsterMod.HELL_WOLF.get() || getType() == MonsterMod.CRYSTAL_SPIDER.get())
            goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4f));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0f; }

    @Override
    public boolean doHurtTarget(Entity target) {
        triggerAnim("action", "attack");
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity t) {
            EntityType<?> type = getType();
            if (type == MonsterMod.WRAITH.get()) t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80));
            if (type == MonsterMod.HELL_WOLF.get()) t.setSecondsOnFire(4);
            if (type == MonsterMod.CRYSTAL_SPIDER.get()) t.addEffect(new MobEffectInstance(MobEffects.POISON, 80));
            if (type == MonsterMod.ARCANE_SLIME.get()) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            if (type == MonsterMod.CURSED_KNIGHT.get()) heal(4f);
            if (type == MonsterMod.CRYSTAL_GOLEM.get()) { t.setDeltaMovement(t.getDeltaMovement().add(0, 0.6, 0)); t.hurtMarked = true; }
        }
        return hit;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        // Mago sombrio: raio magico a distancia
        if (getType() == MonsterMod.DARK_MAGE.get() && target != null && tickCount % 60 == 0
                && distanceTo(target) < 16 && hasLineOfSight(target)) {
            triggerAnim("action", "attack");
            var from = getEyePosition();
            var dir = target.getEyePosition().subtract(from);
            for (double i = 0; i <= 1; i += 0.06) {
                var at = from.add(dir.scale(i));
                ((ServerLevel) level()).sendParticles(ParticleTypes.WITCH, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0);
            }
            target.hurt(damageSources().indirectMagic(this, this), 6f);
            playSound(SoundEvents.EVOKER_CAST_SPELL, 1f, 1.2f);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "base", 5, state -> state.setAndContinue(state.isMoving() ? WALK : IDLE)));
        AnimationController<IsekaiMonster> action = new AnimationController<>(this, "action", 3, state -> PlayState.STOP);
        for (String name : new String[]{"attack", "fire", "slam", "summon", "meteor", "enrage"})
            action.triggerableAnim(name, RawAnimation.begin().thenPlay(name));
        controllers.add(action);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
