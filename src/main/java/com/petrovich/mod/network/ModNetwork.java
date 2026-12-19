package com.petrovich.mod.network;

import com.petrovich.mod.UnclePetrovichMod;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class ModNetwork {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(UnclePetrovichMod.MODID);

    public static void registerMessages() {
        INSTANCE.registerMessage(PacketPickCard.Handler.class, PacketPickCard.class, 0, Side.SERVER);
    }
}
