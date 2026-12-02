package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.client.model.EBEModelBakery;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityShulkerBox;
import net.minecraft.util.EnumFacing;

public class ShulkerBoxBlockEntityRendererOverride extends BlockEntityRendererOverride {
    @Override
    public void render(TileEntitySpecialRenderer<TileEntity> renderer, TileEntity tileEntity, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (!(tileEntity instanceof TileEntityShulkerBox)) return;
        TileEntityShulkerBox shulker = (TileEntityShulkerBox) tileEntity;
        IBlockState state = shulker.getWorld().getBlockState(shulker.getPos());
        EnumFacing facing = EnumFacing.UP;
        if (state.getBlock() instanceof BlockShulkerBox) {
            facing = state.getValue(BlockShulkerBox.FACING);
        }

        float progress = shulker.getProgress(partialTicks);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5F, y + 0.5F, z + 0.5F);
        GlStateManager.translate(
                facing.getXOffset() * 0.5F * progress,
                facing.getYOffset() * 0.5F * progress,
                facing.getZOffset() * 0.5F * progress
        );

        // Rotate lid as it opens (270 degrees * progress around facing axis)
        GlStateManager.rotate(270.0F * progress, facing.getXOffset(), facing.getYOffset(), facing.getZOffset());
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);

        int colorMeta = shulker.getColor().getMetadata();
        IBakedModel lidModel = EBEModelBakery.getShulkerLidModel(colorMeta, facing.getIndex());
        GlStateManager.disableCull();
        EBEUtil.renderBakedModel(lidModel, state);
        GlStateManager.enableCull();

        GlStateManager.popMatrix();
    }
}
