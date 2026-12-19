package com.petrovich.mod.item;

import com.petrovich.mod.ModGuiHandler;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.time.TimeHistoryManager;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemChekushka67 extends Item {
    public static final int MODE_TELEPORT = 0;
    public static final int MODE_REWIND = 1;
    public static final int MODE_FORWARD = 2;
    public static final int MODE_CARDS = 3;

    private final boolean peak;

    public ItemChekushka67(boolean peak) {
        this.peak = peak;
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.COMBAT);
    }

    public boolean isPeak() {
        return peak;
    }

    public static int getMode(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return MODE_TELEPORT;
        return tag.getInteger("ChekushkaMode");
    }

    public static void cycleMode(ItemStack stack, EntityPlayer player) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        int next = (tag.getInteger("ChekushkaMode") + 1) % 4;
        tag.setInteger("ChekushkaMode", next);
        player.sendStatusMessage(new TextComponentString(
            TextFormatting.GOLD + "Режим: " + getModeName(next)
        ), true);
    }

    public static String getModeName(int mode) {
        switch (mode) {
            case MODE_TELEPORT: return TextFormatting.AQUA + "Телепорт (40 бл.)";
            case MODE_REWIND:   return TextFormatting.LIGHT_PURPLE + "Час назад (-10 сек)";
            case MODE_FORWARD:  return TextFormatting.GREEN + "Час вперед (+10 сек)";
            case MODE_CARDS:    return TextFormatting.YELLOW + "3 Секретні Карти";
            default:            return "Телепорт";
        }
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return peak;
    }

    @Override
    public boolean onEntitySwing(EntityLivingBase entityLiving, ItemStack stack) {
        if (peak && entityLiving instanceof EntityPlayer && entityLiving.isSneaking()) {
            EntityPlayer player = (EntityPlayer) entityLiving;
            if (!player.world.isRemote) {
                cycleMode(stack, player);
            }
            return true;
        }
        return false;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (!peak) {
            // Normal Chekushka 67: Shift+RMB = rewind 5s, RMB = teleport 20 blocks
            if (!world.isRemote && player instanceof EntityPlayerMP) {
                EntityPlayerMP mp = (EntityPlayerMP) player;
                if (player.isSneaking()) {
                    if (TimeHistoryManager.rewind(mp, 5, false)) {
                        world.playSound(null, player.posX, player.posY, player.posZ,
                            SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.5F);
                        player.sendStatusMessage(new TextComponentString(
                            TextFormatting.LIGHT_PURPLE + "Час перемотано на 5 секунд назад!"
                        ), true);
                        player.getCooldownTracker().setCooldown(this, 60);
                    } else {
                        player.sendStatusMessage(new TextComponentString(
                            TextFormatting.GRAY + "Ще немає історії для перемотування."
                        ), true);
                    }
                } else {
                    teleportForward(world, mp, 20.0);
                    player.getCooldownTracker().setCooldown(this, 20);
                }
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }

        // Peak Chekushka 67
        int mode = getMode(stack);
        if (mode == MODE_CARDS) {
            if (world.isRemote) {
                player.openGui(UnclePetrovichMod.instance, ModGuiHandler.GUI_SECRET_CARDS,
                    world, (int) player.posX, (int) player.posY, (int) player.posZ);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }

        if (!world.isRemote && player instanceof EntityPlayerMP) {
            EntityPlayerMP mp = (EntityPlayerMP) player;
            if (mode == MODE_TELEPORT) {
                teleportForward(world, mp, 40.0);
                player.getCooldownTracker().setCooldown(this, 10);
            } else if (mode == MODE_REWIND) {
                if (TimeHistoryManager.rewind(mp, 10, true)) {
                    world.playSound(null, player.posX, player.posY, player.posZ,
                        SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 0.7F);
                    player.sendStatusMessage(new TextComponentString(
                        TextFormatting.LIGHT_PURPLE + "Час перемотано на 10 секунд назад! (Точку майбутнього збережено)"
                    ), true);
                    player.getCooldownTracker().setCooldown(this, 40);
                } else {
                    player.sendStatusMessage(new TextComponentString(
                        TextFormatting.GRAY + "Ще немає достатньої історії часу."
                    ), true);
                }
            } else if (mode == MODE_FORWARD) {
                TimeHistoryManager.fastForward(mp);
                world.playSound(null, player.posX, player.posY, player.posZ,
                    SoundEvents.ENTITY_ILLAGER_CAST_SPELL, SoundCategory.PLAYERS, 1.0F, 1.4F);
                player.sendStatusMessage(new TextComponentString(
                    TextFormatting.GREEN + "Стрибок уперед у часі!"
                ), true);
                player.getCooldownTracker().setCooldown(this, 30);
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    private void teleportForward(World world, EntityPlayerMP player, double range) {
        Vec3d start = player.getPositionEyes(1.0F);
        Vec3d look = player.getLook(1.0F);
        Vec3d end = start.addVector(look.x * range, look.y * range, look.z * range);
        RayTraceResult trace = world.rayTraceBlocks(start, end, false, true, false);

        double tx, ty, tz;
        if (trace != null && trace.hitVec != null) {
            tx = trace.hitVec.x - look.x * 1.1;
            ty = trace.hitVec.y + 0.2;
            tz = trace.hitVec.z - look.z * 1.1;
        } else {
            tx = end.x;
            ty = end.y;
            tz = end.z;
        }

        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.PORTAL,
                player.posX, player.posY + 1.0, player.posZ, 25, 0.4, 0.8, 0.4, 0.2);
        }

        player.connection.setPlayerLocation(tx, ty, tz, player.rotationYaw, player.rotationPitch);
        player.fallDistance = 0F;

        world.playSound(null, tx, ty, tz, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.PORTAL,
                tx, ty + 1.0, tz, 25, 0.4, 0.8, 0.4, 0.2);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (peak) {
            tooltip.add(TextFormatting.GOLD + "ПІКОВА ФОРМА (Рідкісний дроп!)");
            tooltip.add(TextFormatting.GRAY + "Shift + ЛКМ: перемкнути режим");
            tooltip.add(TextFormatting.GRAY + "Поточний: " + getModeName(getMode(stack)));
            tooltip.add(TextFormatting.AQUA + "• Телепорт до 40 блоків");
            tooltip.add(TextFormatting.LIGHT_PURPLE + "• Перемотування на 10 сек назад і вперед");
            tooltip.add(TextFormatting.YELLOW + "• 3 Секретні Карти з будь-яким предметом");
        } else {
            tooltip.add(TextFormatting.GRAY + "Звичайна форма (не пікова)");
            tooltip.add(TextFormatting.AQUA + "ПКМ: Телепорт до 20 блоків");
            tooltip.add(TextFormatting.LIGHT_PURPLE + "Shift + ПКМ: Час назад на 5 сек");
        }
    }
}
