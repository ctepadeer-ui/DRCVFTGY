package com.petrovich.mod.entity;

import com.petrovich.mod.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.PotionTypes;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

public class EntityUnclePetrovich extends EntityMob {
    public static final double REAL_MAX_HEALTH = 100000.0D;

    private double realHealth = REAL_MAX_HEALTH;
    private int phase = 1;
    private int abilityCooldown = 60;
    private int secondaryCooldown = 140;

    private final BossInfoServer bossInfo = new BossInfoServer(
        this.getDisplayName(),
        BossInfo.Color.GREEN,
        BossInfo.Overlay.PROGRESS
    );

    public EntityUnclePetrovich(World worldIn) {
        super(worldIn);
        this.setSize(0.9F, 2.2F);
        this.isImmuneToFire = true;
        this.experienceValue = 1500;
        this.enablePersistence();
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.15D, true));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.8D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 24.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, false));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(1000.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(14.0D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.95D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48.0D);
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        updatePhase();

        float pct = (float) Math.max(0.0, Math.min(1.0, realHealth / REAL_MAX_HEALTH));
        bossInfo.setPercent(pct);
        bossInfo.setName(new TextComponentString(
            getPhaseColor() + "Дядя Петрович [Фаза " + phase + "] "
                + TextFormatting.WHITE + ((int) Math.ceil(realHealth)) + " / " + ((int) REAL_MAX_HEALTH) + " HP"
        ));

        EntityLivingBase target = this.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return;

        abilityCooldown--;
        secondaryCooldown--;

        if (abilityCooldown <= 0) {
            triggerPrimaryAbility(target);
            abilityCooldown = (phase == 1) ? 90 : (phase == 2 ? 60 : 40);
        }

        if (secondaryCooldown <= 0) {
            triggerSecondaryAbility(target);
            secondaryCooldown = (phase == 1) ? 200 : (phase == 2 ? 140 : 95);
        }
    }

    private TextFormatting getPhaseColor() {
        if (phase == 1) return TextFormatting.GREEN;
        if (phase == 2) return TextFormatting.YELLOW;
        return TextFormatting.LIGHT_PURPLE;
    }

    private void updatePhase() {
        double ratio = realHealth / REAL_MAX_HEALTH;
        int newPhase = ratio > 0.66 ? 1 : (ratio > 0.33 ? 2 : 3);
        if (newPhase != phase) {
            phase = newPhase;
            if (phase == 2) {
                bossInfo.setColor(BossInfo.Color.YELLOW);
                this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.39D);
                this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(20.0D);
                broadcast(TextFormatting.YELLOW + "Дядя Петрович розізлився! [ФАЗА 2]");
                spawnShockwave(8.0, 2.2);
            } else if (phase == 3) {
                bossInfo.setColor(BossInfo.Color.PURPLE);
                this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.45D);
                this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(28.0D);
                broadcast(TextFormatting.LIGHT_PURPLE + "" + TextFormatting.BOLD + "ПІКОВИЙ ДЯДЯ ПЕТРОВИЧ! [ФАЗА 3]");
                spawnShockwave(12.0, 3.0);
                summonMinions(4);
            }
            world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.5F, 0.9F);
        }
    }

    private void triggerPrimaryAbility(EntityLivingBase target) {
        int roll = rand.nextInt(phase == 1 ? 3 : 4);
        if (roll == 0) {
            // Throw poison bottle
            EntityPotion potion = new EntityPotion(world, this,
                PotionUtils.addPotionToItemStack(new ItemStack(Items.SPLASH_POTION), PotionTypes.POISON));
            double dx = target.posX - posX;
            double dy = target.posY + target.getEyeHeight() - posY - 1.2;
            double dz = target.posZ - posZ;
            potion.shoot(dx, dy + 1.5, dz, 1.2F, 4.0F);
            world.spawnEntity(potion);
        } else if (roll == 1) {
            // Ground slam shockwave
            spawnShockwave(phase == 3 ? 10.0 : 7.0, phase == 3 ? 2.0 : 1.3);
        } else if (roll == 2) {
            // Fireball volley
            int count = (phase == 3) ? 3 : 1;
            for (int i = 0; i < count; i++) {
                double dx = target.posX - posX + (rand.nextDouble() - 0.5) * 2.0;
                double dy = target.posY + 1.0 - (posY + 1.5);
                double dz = target.posZ - posZ + (rand.nextDouble() - 0.5) * 2.0;
                EntityLargeFireball fb = new EntityLargeFireball(world, this, dx, dy, dz);
                fb.explosionPower = (phase == 3) ? 3 : 2;
                fb.posY = this.posY + 1.8;
                world.spawnEntity(fb);
            }
        } else {
            // Blink behind target (Phase 2 & 3)
            double nx = target.posX - target.getLookVec().x * 2.5;
            double nz = target.posZ - target.getLookVec().z * 2.5;
            if (world instanceof WorldServer) {
                ((WorldServer) world).spawnParticle(EnumParticleTypes.PORTAL, posX, posY + 1, posZ, 25, 0.5, 1.0, 0.5, 0.2);
            }
            setPositionAndUpdate(nx, target.posY, nz);
            world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.HOSTILE, 1.2F, 0.7F);
        }
    }

    private void triggerSecondaryAbility(EntityLivingBase target) {
        if (phase == 1) {
            summonMinions(2);
        } else if (phase == 2) {
            // Lightning strikes near target
            for (int i = 0; i < 3; i++) {
                double lx = target.posX + (rand.nextDouble() - 0.5) * 8.0;
                double lz = target.posZ + (rand.nextDouble() - 0.5) * 8.0;
                world.addWeatherEffect(new EntityLightningBolt(world, lx, target.posY, lz, false));
            }
            // Small regen burst
            realHealth = Math.min(REAL_MAX_HEALTH, realHealth + 1200.0);
        } else {
            // Phase 3 Chaos: Wither/Blindness pulse + Levitation + Lightning + Minions
            AxisAlignedBB box = this.getEntityBoundingBox().grow(14.0);
            List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class, box);
            for (EntityPlayer p : players) {
                p.addPotionEffect(new PotionEffect(MobEffects.WITHER, 100, 1));
                p.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 60, 0));
                p.addPotionEffect(new PotionEffect(MobEffects.LEVITATION, 50, 1));
            }
            world.addWeatherEffect(new EntityLightningBolt(world, target.posX, target.posY, target.posZ, false));
            summonMinions(2);
        }
    }

    private void spawnShockwave(double radius, double power) {
        world.playSound(null, posX, posY, posZ, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.HOSTILE, 1.3F, 0.6F);
        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.EXPLOSION_LARGE,
                posX, posY + 0.5, posZ, 12, radius * 0.35, 0.4, radius * 0.35, 0.1);
        }
        AxisAlignedBB box = this.getEntityBoundingBox().grow(radius);
        List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class, box);
        for (EntityPlayer p : players) {
            double dx = p.posX - posX;
            double dz = p.posZ - posZ;
            double dist = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
            p.motionX += (dx / dist) * power;
            p.motionY += 0.65;
            p.motionZ += (dz / dist) * power;
            p.velocityChanged = true;
            p.attackEntityFrom(DamageSource.causeMobDamage(this), phase == 3 ? 12.0F : 7.0F);
        }
    }

    private void summonMinions(int count) {
        for (int i = 0; i < count; i++) {
            EntityZombie z = new EntityZombie(world);
            double x = posX + (rand.nextDouble() - 0.5) * 6.0;
            double zCoord = posZ + (rand.nextDouble() - 0.5) * 6.0;
            z.setLocationAndAngles(x, posY, zCoord, rand.nextFloat() * 360F, 0F);
            z.addPotionEffect(new PotionEffect(MobEffects.SPEED, 600, phase >= 3 ? 1 : 0));
            z.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 600, phase >= 3 ? 1 : 0));
            world.spawnEntity(z);
        }
    }

    private void broadcast(String msg) {
        for (EntityPlayer p : world.playerEntities) {
            if (p.getDistanceSq(this) < 64.0 * 64.0) {
                p.sendMessage(new TextComponentString(msg));
            }
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        boolean hit = super.attackEntityAsMob(entityIn);
        if (hit && entityIn instanceof EntityLivingBase) {
            entityIn.motionY += 0.4;
            if (phase >= 2) {
                ((EntityLivingBase) entityIn).addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 80, 1));
            }
        }
        return hit;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (world.isRemote || this.isEntityInvulnerable(source) || amount <= 0.0F) {
            return false;
        }
        if (source == DamageSource.FALL || source == DamageSource.IN_WALL || source == DamageSource.DROWN) {
            return false;
        }

        realHealth -= amount;
        if (realHealth > 0.0D) {
            // Keep vanilla entity alive while internal pool > 0
            this.setHealth(this.getMaxHealth());
            this.hurtTime = 10;
            return true;
        } else {
            realHealth = 0.0D;
            this.setHealth(0.0F);
            this.onDeath(source);
            return true;
        }
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int looting) {
        boolean gotPeak = rand.nextFloat() < 0.15F; // 15% chance for Peak form
        ItemStack drop = new ItemStack(gotPeak ? ModItems.CHEKUSHKA_67_PEAK : ModItems.CHEKUSHKA_67);
        this.entityDropItem(drop, 0.5F);

        if (gotPeak) {
            broadcast(TextFormatting.GOLD + "" + TextFormatting.BOLD
                + "ПОВЕЗЛО! Випала ПІКОВА Чекушка 67!");
        } else {
            broadcast(TextFormatting.AQUA + "Випала звичайна Чекушка 67 (не пікова).");
        }
    }

    @Override
    public void addTrackingPlayer(EntityPlayerMP player) {
        super.addTrackingPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void removeTrackingPlayer(EntityPlayerMP player) {
        super.removeTrackingPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setDouble("RealHealth", realHealth);
        compound.setInteger("Phase", phase);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("RealHealth")) {
            realHealth = compound.getDouble("RealHealth");
        }
        if (compound.hasKey("Phase")) {
            phase = compound.getInteger("Phase");
        }
        updatePhase();
    }

    @Override
    public boolean isNonBoss() {
        return false;
    }
}
