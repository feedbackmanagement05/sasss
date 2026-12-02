package com.yunus.georift.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class OreElementalEntity extends HostileEntity {
    private static final TrackedData<Integer> ORE_TYPE =
            DataTracker.registerData(OreElementalEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public OreElementalEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        if (!world.isClient) {
            int roll = world.random.nextInt(100);
            int selected = (roll < 55) ? 0 : (roll < 85 ? 1 : 2);
            setOreType(selected);
        }
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ORE_TYPE, 0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public static DefaultAttributeContainer.Builder createElementalAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 45.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
                .add(EntityAttributes.GENERIC_ARMOR, 8.0);
    }

    public void setOreType(int type) {
        this.dataTracker.set(ORE_TYPE, type);
        switch (type) {
            case 0 -> { // DEMİR
                this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(45.0);
                this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(10.0);
                this.setCustomName(Text.literal("§7Demir Elementali"));
            }
            case 1 -> { // ALTIN
                this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(30.0);
                this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.38);
                this.setCustomName(Text.literal("§6Altın Elementali"));
            }
            case 2 -> { // ELMAS
                this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(85.0);
                this.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(16.0);
                this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(10.0);
                this.setCustomName(Text.literal("§bElmas Elementali"));
            }
        }
        this.setHealth(this.getMaxHealth());
    }

    public int getOreType() {
        return this.dataTracker.get(ORE_TYPE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient && this.age % 4 == 0) {
            var particle = switch (getOreType()) {
                case 1 -> ParticleTypes.WAX_ON;
                case 2 -> ParticleTypes.GLOW;
                default -> ParticleTypes.CRIT;
            };
            this.getWorld().addParticle(particle, this.getParticleX(0.6), this.getRandomBodyY(), this.getParticleZ(0.6), 0, 0.04, 0);
        }
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        super.dropLoot(source, causedByPlayer);
        if (!this.getWorld().isClient) {
            int count = 2 + this.random.nextInt(4);
            ItemStack drop = switch (getOreType()) {
                case 1 -> new ItemStack(Items.RAW_GOLD, count);
                case 2 -> new ItemStack(Items.DIAMOND, Math.max(1, count - 1));
                default -> new ItemStack(Items.RAW_IRON, count + 2);
            };
            this.dropStack(drop);
            this.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK, 1.2f, 0.8f);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("OreType", getOreType());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("OreType")) {
            setOreType(nbt.getInt("OreType"));
        }
    }
}
