package com.example.cars;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class ItemCar extends Item {
    private final CarType type;

    ItemCar(CarType type) {
        this.type = type;
        setRegistryName(CarMod.MODID, type.id);
        setUnlocalizedName(CarMod.MODID + "." + type.id);
        setCreativeTab(CreativeTabs.TRANSPORTATION);
        setMaxStackSize(1);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return type.title;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing side, float hitX, float hitY, float hitZ) {
        if (side != EnumFacing.UP) return EnumActionResult.PASS;
        if (!world.isRemote) {
            EntityCar car = new EntityCar(world);
            car.setType(type);
            car.setPositionAndRotation(pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, player.rotationYaw, 0F);
            if (!world.getCollisionBoxes(car, car.getEntityBoundingBox()).isEmpty()) return EnumActionResult.FAIL;
            world.spawnEntity(car);
            if (!player.capabilities.isCreativeMode) player.getHeldItem(hand).shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }
}
