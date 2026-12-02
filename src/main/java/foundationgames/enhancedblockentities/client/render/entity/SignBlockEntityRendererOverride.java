package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.text.ITextComponent;

import java.util.List;

public class SignBlockEntityRendererOverride extends BlockEntityRendererOverride {
    @Override
    public void render(TileEntitySpecialRenderer<TileEntity> renderer, TileEntity tileEntity, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (!(tileEntity instanceof TileEntitySign)) return;
        TileEntitySign sign = (TileEntitySign) tileEntity;

        if (!shouldRenderText(sign)) {
            return;
        }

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
            if (sign.signText[j] != null) {
                ITextComponent component = sign.signText[j];
                List<ITextComponent> list = GuiUtilRenderComponents.splitText(component, 90, fontRenderer, false, true);
                String s = list != null && !list.isEmpty() ? list.get(0).getFormattedText() : "";
                if (j == sign.lineBeingEdited) {
                    s = "> " + s + " <";
                }
                fontRenderer.drawString(s, -fontRenderer.getStringWidth(s) / 2, j * 10 - sign.signText.length * 5, 0);
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private static boolean shouldRenderText(TileEntitySign sign) {
        String mode = EnhancedBlockEntities.CONFIG.signTextRendering;
        if ("all".equals(mode)) return true;

        Entity view = Minecraft.getMinecraft().getRenderViewEntity();
        if (view == null) return true;

        double distSq = sign.getDistanceSq(view.posX, view.posY, view.posZ);
        double maxDist;
        switch (mode) {
            case "most": maxDist = 48.0; break;
            case "some": maxDist = 32.0; break;
            case "few": maxDist = 16.0; break;
            case "smart":
            default:
                maxDist = 36.0;
                break;
        }
        return distSq <= maxDist * maxDist;
    }
}
