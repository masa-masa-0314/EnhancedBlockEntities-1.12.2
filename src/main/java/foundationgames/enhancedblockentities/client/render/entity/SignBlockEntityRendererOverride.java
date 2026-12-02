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

    private static long lastFrameNanos = 0L;
    private static int currentFrameRenderedSigns = 0;
    private static int lastFrameRenderedSigns = 0;

    static {
        for (int i = 0; i < 16; i++) {
            double rad = Math.toRadians(i * 360.0 / 16.0);
            STANDING_NX[i] = (float) (-Math.sin(rad));
            STANDING_NZ[i] = (float) Math.cos(rad);
        }
    }

    /**
     * Fast pre-check used both as the BlockEntityRenderCondition (before lightmap/GL setup)
     * and inside render(). Performs empty-text check, dynamic smart distance check, and
     * back-face culling against the camera position.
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

        // Update per-frame sign counter for dynamic smart distance
        long now = System.nanoTime();
        if (now - lastFrameNanos > 4_000_000L) {
            lastFrameRenderedSigns = currentFrameRenderedSigns;
            currentFrameRenderedSigns = 0;
            lastFrameNanos = now;
        }

        BlockPos pos = sign.getPos();
        double camX = TileEntityRendererDispatcher.staticPlayerX;
        double camY = TileEntityRendererDispatcher.staticPlayerY;
        double camZ = TileEntityRendererDispatcher.staticPlayerZ;

        double dx = (pos.getX() + 0.5D) - camX;
        double dy = (pos.getY() + 0.5D) - camY;
        double dz = (pos.getZ() + 0.5D) - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        // 2. Distance check (with density-aware smart mode)
        double maxDist = getMaxTextDistance();
        if (maxDist > 0.0D && distSq > maxDist * maxDist) {
            return false;
        }

        // 3. Back-face culling: skip signs facing away from the camera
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

        currentFrameRenderedSigns++;
        return true;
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
                if (lastFrameRenderedSigns > 120) {
                    return 14.0D;
                }
                if (lastFrameRenderedSigns > 60) {
                    return 18.0D;
                }
                if (lastFrameRenderedSigns > 25) {
                    return 24.0D;
                }
                return 36.0D;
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
