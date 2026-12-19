package com.petrovich.mod;

import com.petrovich.mod.entity.EntityUnclePetrovich;
import com.petrovich.mod.network.ModNetwork;
import com.petrovich.mod.time.TimeHistoryManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod(modid = UnclePetrovichMod.MODID, name = UnclePetrovichMod.NAME, version = UnclePetrovichMod.VERSION)
public class UnclePetrovichMod {
    public static final String MODID = "unclepetrovich";
    public static final String NAME = "Uncle Petrovich Boss Mod";
    public static final String VERSION = "1.0.0";

    @Instance(MODID)
    public static UnclePetrovichMod instance;

    @SidedProxy(
        clientSide = "com.petrovich.mod.ClientProxy",
        serverSide = "com.petrovich.mod.CommonProxy"
    )
    public static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EntityRegistry.registerModEntity(
            new ResourceLocation(MODID, "uncle_petrovich"),
            EntityUnclePetrovich.class,
            "uncle_petrovich",
            1,
            instance,
            80,
            1,
            true,
            0x3A2418,
            0xFF4500
        );

        ModNetwork.registerMessages();
        proxy.preInit();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new TimeHistoryManager());
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new ModGuiHandler());
    }
}
