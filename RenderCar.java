package com.example.cars;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** \u041a\u0443\u0437\u043e\u0432 \u0438 \u043a\u043e\u043b\u0451\u0441\u0430 \u0438\u0437 \u0446\u0432\u0435\u0442\u043d\u044b\u0445 \u0431\u043b\u043e\u043a\u043e\u0432, \u043f\u0435\u0440\u0435\u0434 \u043c\u0430\u0448\u0438\u043d\u044b \u0441\u043c\u043e\u0442\u0440\u0438\u0442 \u0432 +Z. */
class RenderCar extends Render<EntityCar> {
    private static final int GLASS = 0x8FC3DA, BLACK = 0x17171A, TRIM = 0x3A3A40,
            LAMP = 0xFFF2B0, STOP = 0xB01010, HUB = 0xB8B8C0;

    RenderCar(RenderManager manager) {
        super(manager);
        shadowSize = 1.1F;
    }

    @Override
    public void doRender(EntityCar car, double x, double y, double z, float yaw, float partial) {
        CarType type = car.type();
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(-yaw, 0F, 1F, 0F);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();

        int body = type.color;
        box(body, -0.8, 0.25, -1.4, 0.8, 0.65, 1.4);            // \u043d\u0438\u0437 \u043a\u0443\u0437\u043e\u0432\u0430
        box(TRIM, -0.82, 0.25, 1.4, 0.82, 0.45, 1.5);           // \u0431\u0430\u043c\u043f\u0435\u0440\u044b
        box(TRIM, -0.82, 0.25, -1.5, 0.82, 0.45, -1.4);
        for (int s = -1; s <= 1; s += 2) {
            box(LAMP, s * 0.55 - 0.14, 0.46, 1.39, s * 0.55 + 0.14, 0.6, 1.42);
            box(STOP, s * 0.6 - 0.12, 0.46, -1.42, s * 0.6 + 0.12, 0.6, -1.39);
        }

        // \u043a\u0430\u0431\u0438\u043d\u0430: \u0441\u0442\u043e\u0439\u043a\u0438, \u043e\u043a\u043d\u0430 \u0438 \u043a\u0440\u044b\u0448\u0430
        double back = type == CarType.PICKUP ? -0.25 : -0.95;
        double front = 0.6;
        double top = type == CarType.SPORT ? 1.15 : 1.45;
        box(GLASS, -0.72, 0.65, front, 0.72, top - 0.1, front + 0.05);   // \u043b\u043e\u0431\u043e\u0432\u043e\u0435 \u0441\u0442\u0435\u043a\u043b\u043e
        box(GLASS, -0.72, 0.65, back - 0.05, 0.72, top - 0.1, back);
        box(body, -0.78, top - 0.1, back - 0.08, 0.78, top, front + 0.08);
        for (int s = -1; s <= 1; s += 2) {
            box(body, s * 0.72, 0.65, front - 0.02, s * 0.78, top - 0.1, front + 0.08);
            box(body, s * 0.72, 0.65, back - 0.08, s * 0.78, top - 0.1, back + 0.02);
        }
        if (type == CarType.PICKUP) {                                    // \u0431\u043e\u0440\u0442\u0430 \u043a\u0443\u0437\u043e\u0432\u0430
            box(body, -0.8, 0.65, -1.4, -0.7, 0.95, -0.35);
            box(body, 0.7, 0.65, -1.4, 0.8, 0.95, -0.35);
            box(body, -0.7, 0.65, -1.4, 0.7, 0.95, -1.3);
        }
        if (type == CarType.SPORT) {                                     // \u0441\u043f\u043e\u0439\u043b\u0435\u0440
            box(BLACK, -0.75, 0.85, -1.4, 0.75, 0.92, -1.15);
            box(BLACK, -0.55, 0.65, -1.3, -0.45, 0.85, -1.2);
            box(BLACK, 0.45, 0.65, -1.3, 0.55, 0.85, -1.2);
        }

        float roll = car.prevWheelRoll + (car.wheelRoll - car.prevWheelRoll) * partial;
        float steer = MathHelper.clamp(-MathHelper.wrapDegrees(car.rotationYaw - car.prevRotationYaw) * 7F, -28F, 28F);
        for (int s = -1; s <= 1; s += 2) {
            wheel(s * 0.82, 0.95, roll, steer);
            wheel(s * 0.82, -0.95, roll, 0F);
        }

        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1F, 1F, 1F, 1F);
        GlStateManager.popMatrix();
        super.doRender(car, x, y, z, yaw, partial);
    }

    private void wheel(double x, double z, float roll, float steer) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, 0.3, z);
        GlStateManager.rotate(steer, 0F, 1F, 0F);
        GlStateManager.rotate(roll, 1F, 0F, 0F);
        for (int i = 0; i < 2; i++) { // \u0434\u0432\u0430 \u043a\u0432\u0430\u0434\u0440\u0430\u0442\u0430 \u043f\u043e\u0434 \u0443\u0433\u043b\u043e\u043c \u0434\u0430\u044e\u0442 \u043a\u0440\u0443\u0433\u043b\u043e\u0435 \u043a\u043e\u043b\u0435\u0441\u043e
            box(BLACK, -0.13 - i * 0.002, -0.26, -0.26, 0.13 + i * 0.002, 0.26, 0.26);
            GlStateManager.rotate(45F, 1F, 0F, 0F);
        }
        box(HUB, -0.15, -0.11, -0.11, 0.15, 0.11, 0.11);
        GlStateManager.popMatrix();
    }

    private static void box(int color, double x1, double y1, double z1, double x2, double y2, double z2) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder b = tessellator.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_COLOR);
        quad(b, color, 1.0F, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        quad(b, color, 0.5F, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        quad(b, color, 0.8F, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        quad(b, color, 0.8F, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        quad(b, color, 0.65F, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        quad(b, color, 0.65F, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
        tessellator.draw();
    }

    private static void quad(BufferBuilder b, int color, float shade, double... v) {
        int r = (int) ((color >> 16 & 255) * shade), g = (int) ((color >> 8 & 255) * shade),
                bl = (int) ((color & 255) * shade);
        for (int i = 0; i < 4; i++) b.pos(v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).color(r, g, bl, 255).endVertex();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityCar entity) {
        return null;
    }
}
