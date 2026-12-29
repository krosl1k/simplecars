package com.example.cars;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = CarMod.MODID)
public class ClientCars {
    static void register() {
        RenderingRegistry.registerEntityRenderingHandler(EntityCar.class, manager -> new RenderCar(manager));
    }

    @SubscribeEvent
    public static void models(ModelRegistryEvent event) {
        for (ItemCar item : CarMod.ITEMS) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation("minecraft:minecart", "inventory"));
        }
    }
}
