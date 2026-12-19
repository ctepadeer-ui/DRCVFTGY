package com.petrovich.mod;

import com.petrovich.mod.client.RenderUnclePetrovich;
import com.petrovich.mod.entity.EntityUnclePetrovich;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(
            EntityUnclePetrovich.class,
            RenderUnclePetrovich::new
        );
    }
}
