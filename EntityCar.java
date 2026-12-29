package com.example.cars;

import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityCar extends Entity {
    private static final DataParameter<Integer> TYPE =
            EntityDataManager.createKey(EntityCar.class, DataSerializers.VARINT);

    private float speed, damage;
    float wheelRoll, prevWheelRoll;
    private int lerpSteps;
    private double lerpX, lerpY, lerpZ;
    private float lerpYaw;

    public EntityCar(World world) {
        super(world);
        setSize(1.6F, 1.3F);
        stepHeight = 1.0F;
        preventEntitySpawning = true;
    }

    CarType type() {
        return CarType.of(dataManager.get(TYPE));
    }

    void setType(CarType type) {
        dataManager.set(TYPE, type.ordinal());
    }

    @Override
    protected void entityInit() {
        dataManager.register(TYPE, 0);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (damage > 0F) damage -= 0.2F;

        if (canPassengerSteer()) {
            // \u0444\u0438\u0437\u0438\u043a\u0443 \u0441\u0447\u0438\u0442\u0430\u0435\u0442 \u0442\u043e\u0442, \u043a\u0442\u043e \u0437\u0430 \u0440\u0443\u043b\u0451\u043c (\u0438\u043b\u0438 \u0441\u0435\u0440\u0432\u0435\u0440, \u0435\u0441\u043b\u0438 \u0432\u043e\u0434\u0438\u0442\u0435\u043b\u044f \u043d\u0435\u0442)
            lerpSteps = 0;
            drive();
        } else {
            motionX = motionY = motionZ = 0;
            if (world.isRemote && lerpSteps > 0) {
                setPosition(posX + (lerpX - posX) / lerpSteps, posY + (lerpY - posY) / lerpSteps,
                        posZ + (lerpZ - posZ) / lerpSteps);
                rotationYaw += MathHelper.wrapDegrees(lerpYaw - rotationYaw) / lerpSteps;
                lerpSteps--;
            }
        }

        double yaw = Math.toRadians(rotationYaw);
        double travelled = -(posX - prevPosX) * Math.sin(yaw) + (posZ - prevPosZ) * Math.cos(yaw);
        prevWheelRoll = wheelRoll;
        wheelRoll += (float) Math.toDegrees(travelled / 0.3);
        doBlockCollisions();
    }

    private void drive() {
        CarType type = type();
        Entity driver = getControllingPassenger();
        float gas = 0F, turn = 0F;
        if (driver instanceof EntityPlayer) {
            gas = ((EntityPlayer) driver).moveForward;
            turn = ((EntityPlayer) driver).moveStrafing;
        }

        if (onGround) {
            if (gas > 0F) speed += type.acceleration * (speed < 0F ? 3F : 1F);
            else if (gas < 0F) speed -= type.acceleration * (speed > 0F ? 3F : 0.7F);
            else speed *= 0.95F;
        }
        float limit = type.maxSpeed * (isInWater() ? 0.25F : 1F);
        speed = MathHelper.clamp(speed, -limit * 0.35F, limit);
        if (Math.abs(speed) < 0.005F && gas == 0F) speed = 0F;

        // \u043d\u0430 \u043c\u0435\u0441\u0442\u0435 \u043c\u0430\u0448\u0438\u043d\u0430 \u043d\u0435 \u043f\u043e\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u0435\u0442, \u0437\u0430\u0434\u043d\u0438\u043c \u0445\u043e\u0434\u043e\u043c \u0440\u0443\u043b\u044c \u0440\u0430\u0431\u043e\u0442\u0430\u0435\u0442 \u043d\u0430\u043e\u0431\u043e\u0440\u043e\u0442
        float grip = MathHelper.clamp(speed / 0.2F, -1F, 1F);
        rotationYaw -= Math.signum(turn) * grip * 4F;

        double yaw = Math.toRadians(rotationYaw);
        motionX = -Math.sin(yaw) * speed;
        motionZ = Math.cos(yaw) * speed;
        motionY -= 0.08;
        move(MoverType.SELF, motionX, motionY, motionZ);
        if (collidedHorizontally) speed *= 0.5F;
        if (onGround) motionY = 0;
    }

    @Override
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch,
                                             int steps, boolean teleport) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yaw;
        lerpSteps = 3;
    }

    @Override
    public Entity getControllingPassenger() {
        return getPassengers().isEmpty() ? null : getPassengers().get(0);
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return getPassengers().size() < type().seats;
    }

    @Override
    public void updatePassenger(Entity passenger) {
        if (!isPassenger(passenger)) return;
        int seat = getPassengers().indexOf(passenger);
        double side = seat % 2 == 0 ? 0.4 : -0.4;
        double forward = seat < 2 ? 0.0 : -0.8;
        Vec3d offset = new Vec3d(side, 0, forward).rotateYaw((float) -Math.toRadians(rotationYaw));
        passenger.setPosition(posX + offset.x, posY + 0.15 + passenger.getYOffset(), posZ + offset.z);
        passenger.rotationYaw += MathHelper.wrapDegrees(rotationYaw - prevRotationYaw);
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (player.isSneaking()) return false;
        if (!world.isRemote) player.startRiding(this);
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (world.isRemote || isDead || isEntityInvulnerable(source)) return true;
        Entity attacker = source.getTrueSource();
        if (attacker != null && isPassenger(attacker)) return false;
        boolean creative = attacker instanceof EntityPlayer && ((EntityPlayer) attacker).capabilities.isCreativeMode;
        damage += amount * 4F;
        if (creative || damage > 40F) {
            removePassengers();
            if (!creative) entityDropItem(new ItemStack(CarMod.ITEMS[type().ordinal()]), 0.5F);
            setDead();
        }
        return true;
    }

    @Override public boolean canBeCollidedWith() { return !isDead; }
    @Override public boolean canBePushed() { return false; }
    @Override public AxisAlignedBB getCollisionBoundingBox() { return getEntityBoundingBox(); }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        setType(CarType.of(tag.getInteger("CarType")));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("CarType", type().ordinal());
    }
}
