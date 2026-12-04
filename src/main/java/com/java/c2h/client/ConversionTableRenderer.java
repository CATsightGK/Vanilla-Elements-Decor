package com.java.c2h.client;

import com.java.c2h.block.ConversionTableBlock;
import com.java.c2h.blockentity.ConversionTableBlockEntity;
import com.java.c2h.init.VsDecoModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public class ConversionTableRenderer implements BlockEntityRenderer<ConversionTableBlockEntity> {
    private static final Component[] PAPER_RUNES = new Component[8];
    static {
        Style runeStyle = Style.EMPTY.withFont(new ResourceLocation("minecraft", "alt"));
        for (int i = 0; i < PAPER_RUNES.length; i++) {
            PAPER_RUNES[i] = Component.literal(String.valueOf("flkryxtz".charAt(i))).setStyle(runeStyle);
        }
    }
    // Centers of the black regions on the model's up and south faces.
    private static final float TOP_SLOT_Z = 9.5F / 16.0F;
    private static final float FRONT_SLOT_Y = 6.0F / 16.0F;
    private static final float PAPER_HEIGHT = 0.33F;
    private static final float PAPER_FLIGHT_TICKS = 26.0F;
    private static final int PAPER_CYCLE_TICKS = 38;
    private static final float PAPER_EXIT_END = 0.30F;
    private static final float PAPER_ENTRY_START = 0.78F;
    private static final float TAKEOFF_TICKS = 8.0F;
    private static final float LANDING_TICKS = 15.0F;
    private static final float OUTPUT_APPEAR_TICKS = 9.0F;
    private final ItemRenderer itemRenderer;
    private final ItemStack paperItem;
    private final Map<ConversionTableBlockEntity, Motion> motions = new WeakHashMap<>();

    public ConversionTableRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = Minecraft.getInstance().getItemRenderer();
        paperItem = new ItemStack(VsDecoModItems.CONVERSION_PAPER_DEBUG.get());
    }

    @Override
    public void render(ConversionTableBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack input = blockEntity.getInputStack();
        ItemStack output = blockEntity.getOutputStack();
        if (blockEntity.getLevel() == null) {
            return;
        }
        long gameTick = blockEntity.getLevel().getGameTime();
        boolean hasOutput = !output.isEmpty();
        Motion motion = motions.computeIfAbsent(blockEntity, ignored -> new Motion(gameTick, hasOutput));
        float time = gameTick - motion.createdAt + partialTick;
        motion.update(blockEntity.isActive(), hasOutput, time);
        float facingRotation = switch (blockEntity.getBlockState().getValue(ConversionTableBlock.FACING)) {
            case NORTH -> 0.0F;
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };

        float paperAge = motion.paperAge(time);
        if (paperAge >= 0 && paperAge < PAPER_FLIGHT_TICKS) {
            renderPaper(poseStack, buffer, packedLight, packedOverlay, blockEntity, facingRotation,
                    paperAge / PAPER_FLIGHT_TICKS);
        }
        if (input.isEmpty() && output.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        orientToModel(poseStack, facingRotation);
        float airborne = motion.airborne(time);
        float rotation = motion.rotation(time);
        float tilt = 30.0F * airborne;
        float lift = (0.35F + Mth.sin(time * 0.35F) * 0.033F) * airborne;
        float itemZ = TOP_SLOT_Z + 0.08F * (1.0F - airborne);
        float scale = 0.16F;

        if (!input.isEmpty()) {
            renderItem(input, 0.75F, itemZ, lift, rotation, tilt, scale,
                    poseStack, buffer, packedLight, packedOverlay, blockEntity);
        }
        float outputScale = scale * easeOutCubic((time - motion.outputAppearedAt) / OUTPUT_APPEAR_TICKS);
        if (hasOutput && outputScale > 0.0F) {
            renderItem(output, 0.25F, itemZ, lift, rotation, tilt, outputScale,
                    poseStack, buffer, packedLight, packedOverlay, blockEntity);
        }
        poseStack.popPose();
    }

    private void renderItem(ItemStack stack, float x, float z, float lift, float rotation, float tilt, float scale,
                            PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                            ConversionTableBlockEntity blockEntity) {
        poseStack.pushPose();
        float radians = tilt * Mth.DEG_TO_RAD;
        float bottomOffset = scale * 0.5F * (Mth.cos(radians) + Mth.sin(radians));
        poseStack.translate(x, 1.001F + bottomOffset + lift, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt));
        poseStack.scale(scale, scale, scale);
        itemRenderer.renderStatic(stack, ItemDisplayContext.NONE, packedLight, packedOverlay,
                poseStack, buffer, blockEntity.getLevel(), 0);
        poseStack.popPose();
    }

    private void renderPaper(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                             ConversionTableBlockEntity blockEntity, float facingRotation, float progress) {
        Vec3 edge = paperPath(progress);
        float turn = smoothStep(paperTurnProgress(progress));
        float sway = Mth.sin(turn * Mth.TWO_PI) * Mth.sin(turn * Mth.PI);
        poseStack.pushPose();
        orientToModel(poseStack, facingRotation);
        poseStack.translate(edge.x, edge.y, edge.z);
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(turn, 180.0F, 90.0F) + sway * 8.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(sway * 7.0F));
        poseStack.scale(0.24F, PAPER_HEIGHT, 0.001F);
        // Move the model's lower edge onto the path before rendering.
        poseStack.translate(0.0F, 0.5F, 0.0F);
        itemRenderer.renderStatic(paperItem, ItemDisplayContext.GUI, packedLight, packedOverlay,
                poseStack, buffer, blockEntity.getLevel(), 0);
        poseStack.popPose();

        poseStack.pushPose();
        orientToModel(poseStack, facingRotation);
        renderPaperRunes(poseStack, buffer, packedLight, facingRotation, progress);
        poseStack.popPose();
    }

    private static Vec3 paperPath(float progress) {
        // The leading edge travels straight up until the whole sheet has cleared the top slot.
        if (progress < PAPER_EXIT_END) {
            float lift = progress / PAPER_EXIT_END;
            return new Vec3(0.5F, Mth.lerp(lift * lift, 0.998F, 1.34F), TOP_SLOT_Z);
        }
        if (progress >= PAPER_ENTRY_START) {
            float entry = (progress - PAPER_ENTRY_START) / (1.0F - PAPER_ENTRY_START);
            float hiddenZ = 0.99F - PAPER_HEIGHT;
            return new Vec3(0.5F, FRONT_SLOT_Y, bezier(entry, 1.13F, 0.905F, hiddenZ, hiddenZ));
        }
        float arc = paperTurnProgress(progress);
        float sway = Mth.sin(arc * Mth.PI);
        float x = 0.5F + Mth.sin(arc * Mth.TWO_PI) * sway * sway * 0.025F;
        return new Vec3(x, bezier(arc, 1.34F, 1.705F, FRONT_SLOT_Y, FRONT_SLOT_Y),
                bezier(arc, TOP_SLOT_Z, TOP_SLOT_Z, 1.62F, 1.13F));
    }

    private static float paperTurnProgress(float progress) {
        return Mth.clamp((progress - PAPER_EXIT_END) / (PAPER_ENTRY_START - PAPER_EXIT_END), 0.0F, 1.0F);
    }

    private static float smoothStep(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static void renderPaperRunes(PoseStack poseStack, MultiBufferSource buffer, int light,
                                         float facingRotation, float progress) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        Camera camera = minecraft.gameRenderer.getMainCamera();
        for (int i = 0; i < 5; i++) {
            float trail = progress - i * 0.065F;
            if (trail <= 0.08F) {
                break;
            }
            float fade = Mth.sin((trail - 0.08F) * Mth.PI / 0.92F) * (1.0F - i * 0.14F)
                    * Mth.clamp((1.0F - progress) * 8.0F, 0, 1);
            int alpha = (int) (170.0F * fade);
            if (alpha < 8) {
                continue;
            }
            Vec3 point = paperPath(trail);
            float orbit = progress * Mth.PI + i * 2.4F;
            poseStack.pushPose();
            poseStack.translate(point.x + Mth.cos(orbit) * 0.12F, point.y + 0.10F + Mth.sin(orbit) * 0.07F,
                    point.z + 0.03F + Mth.sin(orbit) * 0.035F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facingRotation));
            poseStack.mulPose(camera.rotation());
            poseStack.scale(-0.007F, -0.007F, 0.007F);
            Component rune = PAPER_RUNES[i];
            font.drawInBatch(rune, -font.width(rune) / 2.0F, -4.0F, (alpha << 24) | 0xE6C4FF,
                    false, poseStack.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, light);
            poseStack.popPose();
        }
    }

    private static void orientToModel(PoseStack poseStack, float facingRotation) {
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(facingRotation));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
    }

    private static float bezier(float t, float start, float control1, float control2, float end) {
        float u = 1.0F - t;
        return u * u * u * start + 3 * u * u * t * control1 + 3 * u * t * t * control2 + t * t * t * end;
    }

    private static float easeOutCubic(float progress) {
        float t = Math.max(0.0F, Math.min(1.0F, progress));
        float inverse = 1.0F - t;
        return 1.0F - inverse * inverse * inverse;
    }

    private static final class Motion {
        private final long createdAt;
        private boolean active;
        private boolean hasOutput;
        private float outputAppearedAt = Float.NEGATIVE_INFINITY;
        private float startedAt;
        private float stoppedAt = Float.NEGATIVE_INFINITY;
        private float baseRotation;
        private float landingSpin;
        private float transitionAirborne;

        private Motion(long createdAt, boolean hasOutput) {
            this.createdAt = createdAt;
            this.hasOutput = hasOutput;
        }

        private void update(boolean running, boolean outputPresent, float time) {
            if (outputPresent && !hasOutput) {
                outputAppearedAt = time;
            }
            hasOutput = outputPresent;
            if (active == running) {
                return;
            }
            transitionAirborne = airborne(time);
            baseRotation = rotation(time) % 360.0F;
            if (running) {
                startedAt = time;
            } else {
                landingSpin = 45.0F * Mth.clamp((time - startedAt) / TAKEOFF_TICKS, 0.0F, 1.0F);
                stoppedAt = time;
            }
            active = running;
        }

        private float rotation(float time) {
            if (active) {
                float elapsed = time - startedAt;
                float ramp = Math.min(elapsed, TAKEOFF_TICKS);
                return baseRotation + 9.0F * (elapsed - ramp + ramp * ramp / (2.0F * TAKEOFF_TICKS));
            }
            return baseRotation + landingSpin * easeOutCubic((time - stoppedAt) / LANDING_TICKS);
        }

        private float airborne(float time) {
            float progress = active ? (time - startedAt) / TAKEOFF_TICKS : (time - stoppedAt) / LANDING_TICKS;
            return Mth.lerp(smoothStep(Mth.clamp(progress, 0.0F, 1.0F)), transitionAirborne, active ? 1.0F : 0.0F);
        }

        private float paperAge(float time) {
            if (active) {
                return (time - startedAt) % PAPER_CYCLE_TICKS;
            }
            return Float.isFinite(stoppedAt)
                    ? (stoppedAt - startedAt) % PAPER_CYCLE_TICKS + time - stoppedAt : -1.0F;
        }
    }
}
