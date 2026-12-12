package com.example.angelporcelainfly.client.renderer;

import com.example.angelporcelainfly.AngelPorcelainFlyMod;
import com.example.angelporcelainfly.item.OracleScrollItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * 當玩家持有「神諭卷軸」時，在玩家背後渲染與白瓷天使相同的 64 道自發光白金背景光輪。
 */
@EventBusSubscriber(modid = AngelPorcelainFlyMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class PlayerOracleHaloRenderer {

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        if (player.isInvisible() || !OracleScrollItem.isHoldingOracleScroll(player)) {
            return;
        }

        float partialTicks = event.getPartialTick();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();

        poseStack.pushPose();

        float bodyYaw = Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot);
        float time = player.tickCount + partialTicks;

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));

        if (player.isCrouching()) {
            poseStack.translate(0.0F, 0.98F, 0.30F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-25.0F));
        } else {
            float hoverOffset = Mth.sin(time * 0.14F) * 0.022F;
            poseStack.translate(0.0F, 1.18F - hoverOffset, 0.28F);
        }

        float pulse = 0.94F + Mth.sin(time * 0.14F) * 0.10F;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(AngelPorcelainFlyRenderer.HALO_RAY_TEX));

        AngelPorcelainFlyRenderer.render64RayDisc(poseStack, vc, time, pulse);

        poseStack.popPose();
    }
}
