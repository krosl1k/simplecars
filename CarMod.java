package com.example.cars;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = CarMod.MODID, name = "Simple Cars", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = CarMod.MODID)
public class CarMod {
    public static final String MODID = "simplecars";
    static final ItemCar[] ITEMS = new ItemCar[CarType.values().length];

    static {
        for (CarType type : CarType.values()) ITEMS[type.ordinal()] = new ItemCar(type);
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        EntityRegistry.registerModEntity(new ResourceLocation(MODID, "car"), EntityCar.class,
                MODID + ".car", 0, this, 80, 1, true);
        if (event.getSide().isClient()) ClientCars.register();
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> event) {
        for (ItemCar item : ITEMS) event.getRegistry().register(item);
    }

    @SubscribeEvent
    public static void recipes(RegistryEvent.Register<IRecipe> event) {
        recipe(CarType.SEDAN, Items.IRON_INGOT);
        recipe(CarType.SPORT, Items.GOLD_INGOT);
        recipe(CarType.PICKUP, Item.getItemFromBlock(Blocks.IRON_BLOCK));
    }

    private static void recipe(CarType type, Item metal) {
        GameRegistry.addShapedRecipe(new ResourceLocation(MODID, type.id), new ResourceLocation(MODID, "cars"),
                new ItemStack(ITEMS[type.ordinal()]), " G ", "MFM", "W W",
                'G', Blocks.GLASS, 'M', metal, 'F', Blocks.FURNACE, 'W', Blocks.COAL_BLOCK);
    }
}
