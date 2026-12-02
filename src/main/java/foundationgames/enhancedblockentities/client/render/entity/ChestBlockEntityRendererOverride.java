package foundationgames.enhancedblockentities.client.render.entity;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.client.model.EBEModelBakery;
import foundationgames.enhancedblockentities.client.render.BlockEntityRendererOverride;
import foundationgames.enhancedblockentities.util.DateUtil;
import foundationgames.enhancedblockentities.util.EBEUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ChestBlockEntityRendererOverride extends BlockEntityRendererOverride {
    @Override
    public void render(TileEntitySpecialRenderer<TileEntity> renderer, TileEntity tileEntity, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        World world = tileEntity.getWorld();
        BlockPos pos = tileEntity.getPos();
        IBlockState state = world.getBlockState(pos);

        float lidAngle = 0.0F;
        int variant = 0;
        int partBase = 0;
        EnumFacing facing = EnumFacing.NORTH;

        if (tileEntity instanceof TileEntityChest) {
            TileEntityChest chest = (TileEntityChest) tileEntity;
            if (state.getBlock() instanceof BlockChest) {
                facing = state.getValue(BlockChest.FACING);
            }
            lidAngle = getChestLidAngle(chest, partialTicks);
            boolean trapped = chest.getChestType() == BlockChest.Type.TRAP;
            variant = DateUtil.isChristmas() ? 2 : (trapped ? 1 : 0);

            Block selfBlock = chest.getBlockType();
            if (world.getBlockState(pos.offset(facing.rotateYCCW())).getBlock() == selfBlock) {
                partBase = 3; // left
            } else if (world.getBlockState(pos.offset(facing.rotateY())).getBlock() == selfBlock) {
                partBase = 6; // right
            }
        } else if (tileEntity instanceof TileEntityEnderChest) {
            TileEntityEnderChest ender = (TileEntityEnderChest) tileEntity;
            if (state.getBlock() instanceof BlockEnderChest) {
                facing = state.getValue(BlockEnderChest.FACING);
            }
            lidAngle = ender.prevLidAngle + (ender.lidAngle - ender.prevLidAngle) * partialTicks;
            variant = 3;
        } else {
            return;
        }

        lidAngle = 1.0F - lidAngle;
        lidAngle = 1.0F - lidAngle * lidAngle * lidAngle;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        // Rotate around center to match facing, apply lid hinge pivot at (0, 9/16, 15/16) in NORTH space
        GlStateManager.translate(0.5F, 0.0F, 0.5F);
        GlStateManager.rotate(180.0F - EBEUtil.angle(facing), 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5F, 0.0F, -0.5F);

        float yPiv = 9.0F / 16.0F;
        float zPiv = 15.0F / 16.0F;
        GlStateManager.translate(0.0F, yPiv, zPiv);
        GlStateManager.rotate(lidAngle * 90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0.0F, -yPiv, -zPiv);

        // Render lid in NORTH orientation (already rotated by GlStateManager above)
        IBakedModel lidModel = EBEModelBakery.getChestLidModel(variant, partBase, EnumFacing.NORTH.getHorizontalIndex());
        EBEUtil.renderBakedModel(lidModel, state);

        GlStateManager.popMatrix();

        // If experimentalChests is false, also render the static trunk here when open
        if (!EnhancedBlockEntities.CONFIG.experimentalChests) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, z);
            IBakedModel trunkModel = EBEModelBakery.getChestTrunkModel(variant, partBase, facing.getHorizontalIndex());
            EBEUtil.renderBakedModel(trunkModel, state);
            GlStateManager.popMatrix();
        }
    }

    public static float getChestLidAngle(TileEntityChest chest, float partialTicks) {
        float angle = chest.prevLidAngle + (chest.lidAngle - chest.prevLidAngle) * partialTicks;
        angle = Math.max(angle, getNeighborAngle(chest.adjacentChestXNeg, partialTicks));
        angle = Math.max(angle, getNeighborAngle(chest.adjacentChestXPos, partialTicks));
        angle = Math.max(angle, getNeighborAngle(chest.adjacentChestZNeg, partialTicks));
        angle = Math.max(angle, getNeighborAngle(chest.adjacentChestZPos, partialTicks));
        return angle;
    }

    private static float getNeighborAngle(TileEntityChest neighbor, float partialTicks) {
        if (neighbor != null && !neighbor.isInvalid()) {
            return neighbor.prevLidAngle + (neighbor.lidAngle - neighbor.prevLidAngle) * partialTicks;
        }
        return 0.0F;
    }
}
