package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;

import java.util.List;

public class SignBlockEntityRendererOverride extends BlockEntityRendererOverride {
    private static final float[] STANDING_NX = new float[16];
    private static final float[] STANDING_NZ = new float[16];

    private static final double SMART_BASE_DIST = 36.0D;
    private static final double SMART_BASE_DIST_SQ = SMART_BASE_DIST * SMART_BASE_DIST;

    // Count of front-facing non-empty signs within SMART_BASE_DIST (independent of current cutoff,
    // so the distance cutoff never oscillates/flickers).
    private static int currentFrameCandidateSigns = 0;
    private static double activeSmartMaxDist = SMART_BASE_DIST;

    static {
        for (int i = 0; i < 16; i++) {
            double rad = Math.toRadians(i * 360.0 / 16.0);
            STANDING_NX[i] = (float) (-Math.sin(rad));
            STANDING_NZ[i] = (float) Math.cos(rad);
        }
    }

    /**
     * Called once per world render pass from TileEntityRendererDispatcher#preDrawBatch().
     * Updates the smart distance tier with hysteresis to prevent boundary flicker.
     */
    public static void onBeginFrame() {
        int count = currentFrameCandidateSigns;
        currentFrameCandidateSigns = 0;

        double target = activeSmartMaxDist;
        if (target >= 36.0D) {
            if (count > 140) target = 14.0D;
            else if (count > 70) target = 18.0D;
            else if (count > 30) target = 24.0D;
        } else if (target >= 24.0D) {
            if (count > 140) target = 14.0D;
            else if (count > 70) target = 18.0D;
            else if (count < 20) target = 36.0D;
        } else if (target >= 18.0D) {
            if (count > 140) target = 14.0D;
            else if (count < 20) target = 36.0D;
            else if (count < 50) target = 24.0D;
        } else {
            if (count < 20) target = 36.0D;
            else if (count < 50) target = 24.0D;
            else if (count < 100) target = 18.0D;
        }
        activeSmartMaxDist = target;
    }

    /**
     * Fast pre-check used as the BlockEntityRenderCondition (before lightmap/GL setup).
     * Performs empty-text check, back-face culling, and hysteresis-stabilized smart distance check.
     */
    public static boolean shouldRenderSignText(TileEntity te) {
        if (!(te instanceof TileEntitySign)) {
            return false;
        }
        TileEntitySign sign = (TileEntitySign) te;

        // 1. Skip completely empty signs (unless currently being edited)
        if (!hasVisibleText(sign)) {
            return false;
        }

        BlockPos pos = sign.getPos();
        double camX = TileEntityRendererDispatcher.staticPlayerX;
        double camY = TileEntityRendererDispatcher.staticPlayerY;
        double camZ = TileEntityRendererDispatcher.staticPlayerZ;

        double dx = (pos.getX() + 0.5D) - camX;
        double dy = (pos.getY() + 0.5D) - camY;
        double dz = (pos.getZ() + 0.5D) - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        // 2. Back-face culling: skip signs facing away from the camera
        Block block = sign.getBlockType();
        int meta = sign.getBlockMetadata();
        float nx;
        float nz;
        double textCenterX = pos.getX() + 0.5D;
        double textCenterZ = pos.getZ() + 0.5D;

        if (block == Blocks.STANDING_SIGN) {
            int idx = meta & 15;
            nx = STANDING_NX[idx];
            nz = STANDING_NZ[idx];
        } else {
            switch (meta) {
                case 2: // NORTH (-Z)
                    nx = 0.0F;
                    nz = -1.0F;
                    break;
                case 4: // WEST (-X)
                    nx = -1.0F;
                    nz = 0.0F;
                    break;
                case 5: // EAST (+X)
                    nx = 1.0F;
                    nz = 0.0F;
                    break;
                case 3: // SOUTH (+Z)
                default:
                    nx = 0.0F;
                    nz = 1.0F;
                    break;
            }
            textCenterX -= nx * 0.39D;
            textCenterZ -= nz * 0.39D;
        }

        double toCamX = camX - textCenterX;
        double toCamZ = camZ - textCenterZ;
        if (toCamX * nx + toCamZ * nz < -0.05D) {
            return false;
        }

        // Count front-facing non-empty signs within base radius (independent of activeSmartMaxDist)
        if (distSq <= SMART_BASE_DIST_SQ) {
            currentFrameCandidateSigns++;
        }

        // 3. Distance check
        double maxDist = getMaxTextDistance();
        return maxDist < 0.0D || distSq <= maxDist * maxDist;
    }

    private static boolean hasVisibleText(TileEntitySign sign) {
        if (sign.lineBeingEdited >= 0) {
            return true;
        }
        ITextComponent[] lines = sign.signText;
        if (lines == null) {
            return false;
        }
        for (int i = 0; i < lines.length; i++) {
            ITextComponent comp = lines[i];
            if (comp != null && !comp.getUnformattedText().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static double getMaxTextDistance() {
        String mode = EnhancedBlockEntities.CONFIG.signTextRendering;
        if ("all".equals(mode)) {
            return -1.0D;
        }
        switch (mode) {
            case "most":
                return 48.0D;
            case "some":
                return 32.0D;
            case "few":
                return 16.0D;
            case "smart":
            default:
                return activeSmartMaxDist;
        }
    }

    @Override
    public void render(TileEntitySpecialRenderer<TileEntity> renderer, TileEntity tileEntity, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (!(tileEntity instanceof TileEntitySign)) return;
        TileEntitySign sign = (TileEntitySign) tileEntity;

        Block block = sign.getBlockType();
        GlStateManager.pushMatrix();

        if (block == Blocks.STANDING_SIGN) {
            GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
            float angle = (float) (sign.getBlockMetadata() * 360) / 16.0F;
            GlStateManager.rotate(-angle, 0.0F, 1.0F, 0.0F);
        } else {
            int meta = sign.getBlockMetadata();
            float angle = 0.0F;
            if (meta == 2) angle = 180.0F;
            if (meta == 4) angle = 90.0F;
            if (meta == 5) angle = -90.0F;

            GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
            GlStateManager.rotate(-angle, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
        }

        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        GlStateManager.translate(0.0F, 0.33333334F, 0.046666667F);
        GlStateManager.scale(0.010416667F, -0.010416667F, 0.010416667F);
        GlStateManager.glNormal3f(0.0F, 0.0F, -0.010416667F);
        GlStateManager.depthMask(false);

        for (int j = 0; j < sign.signText.length; ++j) {
            ITextComponent component = sign.signText[j];
            if (component == null) {
                continue;
            }
            if (j != sign.lineBeingEdited && component.getUnformattedText().isEmpty()) {
                continue;
            }
            List<ITextComponent> list = GuiUtilRenderComponents.splitText(component, 90, fontRenderer, false, true);
            String s = list != null && !list.isEmpty() ? list.get(0).getFormattedText() : "";
            if (j == sign.lineBeingEdited) {
                s = "> " + s + " <";
            } else if (s.isEmpty()) {
                continue;
            }
            fontRenderer.drawString(s, -fontRenderer.getStringWidth(s) / 2, j * 10 - sign.signText.length * 5, 0);
        }

        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}
