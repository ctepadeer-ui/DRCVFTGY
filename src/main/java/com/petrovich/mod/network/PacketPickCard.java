package com.petrovich.mod.network;

import com.petrovich.mod.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class PacketPickCard implements IMessage {
    private String itemRegistryName;

    public PacketPickCard() {
    }

    public PacketPickCard(String itemRegistryName) {
        this.itemRegistryName = itemRegistryName;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.itemRegistryName = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, this.itemRegistryName);
    }

    public static class Handler implements IMessageHandler<PacketPickCard, IMessage> {
        @Override
        public IMessage onMessage(PacketPickCard message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                // Verify player holds Peak Chekushka 67
                boolean holdingPeak = player.getHeldItemMainhand().getItem() == ModItems.CHEKUSHKA_67_PEAK
                    || player.getHeldItemOffhand().getItem() == ModItems.CHEKUSHKA_67_PEAK;
                if (!holdingPeak) return;

                if (player.getCooldownTracker().hasCooldown(ModItems.CHEKUSHKA_67_PEAK)) {
                    player.sendStatusMessage(new TextComponentString(
                        TextFormatting.RED + "Секретні карти ще перезаряджаються!"
                    ), true);
                    return;
                }

                Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(message.itemRegistryName));
                if (item != null) {
                    ItemStack reward = new ItemStack(item, 1);
                    if (!player.inventory.addItemStackToInventory(reward)) {
                        player.dropItem(reward, false);
                    }
                    player.getCooldownTracker().setCooldown(ModItems.CHEKUSHKA_67_PEAK, 200); // 10s cooldown
                    player.world.playSound(null, player.posX, player.posY, player.posZ,
                        SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.2F);
                    player.sendMessage(new TextComponentString(
                        TextFormatting.GOLD + "Ти витягнув секретну карту: "
                            + TextFormatting.YELLOW + reward.getDisplayName()
                    ));
                }
            });
            return null;
        }
    }
}
