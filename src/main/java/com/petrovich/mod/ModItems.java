package com.petrovich.mod;

import com.petrovich.mod.entity.EntityUnclePetrovich;
import com.petrovich.mod.item.ItemChekushka67;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = UnclePetrovichMod.MODID)
public class ModItems {
    public static final Item CHEKUSHKA_67 = new ItemChekushka67(false)
        .setRegistryName(UnclePetrovichMod.MODID, "chekushka_67")
        .setUnlocalizedName("chekushka_67");

    public static final Item CHEKUSHKA_67_PEAK = new ItemChekushka67(true)
        .setRegistryName(UnclePetrovichMod.MODID, "chekushka_67_peak")
        .setUnlocalizedName("chekushka_67_peak");

    public static final Item SUMMON_PETROVICH = new ItemSummonPetrovich()
        .setRegistryName(UnclePetrovichMod.MODID, "summon_petrovich")
        .setUnlocalizedName("summon_petrovich")
        .setCreativeTab(CreativeTabs.MISC)
        .setMaxStackSize(16);

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(CHEKUSHKA_67, CHEKUSHKA_67_PEAK, SUMMON_PETROVICH);
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        registerItemModel(CHEKUSHKA_67);
        registerItemModel(CHEKUSHKA_67_PEAK);
        registerItemModel(SUMMON_PETROVICH);
    }

    private static void registerItemModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(
            item,
            0,
            new ModelResourceLocation(item.getRegistryName(), "inventory")
        );
    }

    public static class ItemSummonPetrovich extends Item {
        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                          EnumFacing facing, float hitX, float hitY, float hitZ) {
            if (!world.isRemote) {
                BlockPos spawn = pos.offset(facing);
                EntityUnclePetrovich boss = new EntityUnclePetrovich(world);
                boss.setLocationAndAngles(spawn.getX() + 0.5, spawn.getY() + 0.1, spawn.getZ() + 0.5,
                    player.rotationYaw + 180F, 0F);
                world.spawnEntity(boss);

                player.sendMessage(new TextComponentString(
                    TextFormatting.DARK_RED + "" + TextFormatting.BOLD + "Дядя Петрович прокинувся!"
                ));

                ItemStack stack = player.getHeldItem(hand);
                if (!player.capabilities.isCreativeMode) {
                    stack.shrink(1);
                }
            }
            return EnumActionResult.SUCCESS;
        }
    }
}
