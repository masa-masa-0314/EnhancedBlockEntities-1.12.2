package foundationgames.enhancedblockentities.mixin;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Eliminates the per-frame NullPointerException storm in Forge 1.12.2's
 * TileEntity#getRenderBoundingBox() where getCollisionBoundingBox() returns null
 * for non-collidable tile entities (signs, banners, etc.) and .offset(pos) throws NPE.
 */
@Mixin(TileEntity.class)
public abstract class TileEntityMixin {
    @Shadow
    protected World world;

    @Shadow
    protected BlockPos pos;

    @Shadow
    public abstract Block getBlockType();

    @Inject(method = "getRenderBoundingBox", at = @At("HEAD"), cancellable = true, remap = false)
    private void enhanced_bes$safeGetRenderBoundingBox(CallbackInfoReturnable<AxisAlignedBB> cir) {
        BlockPos p = this.pos;
        if (p == null) {
            return;
        }

        Block type = this.getBlockType();
        if (type == Blocks.ENCHANTING_TABLE
                || type == Blocks.STANDING_SIGN
                || type == Blocks.WALL_SIGN) {
            cir.setReturnValue(new AxisAlignedBB(p, p.add(1, 1, 1)));
        } else if (type == Blocks.STANDING_BANNER || type == Blocks.WALL_BANNER) {
            cir.setReturnValue(new AxisAlignedBB(p.getX(), p.getY() - 1, p.getZ(), p.getX() + 1, p.getY() + 2, p.getZ() + 1));
        } else if (type == Blocks.CHEST || type == Blocks.TRAPPED_CHEST) {
            cir.setReturnValue(new AxisAlignedBB(p.add(-1, 0, -1), p.add(2, 2, 2)));
        } else if (type == Blocks.STRUCTURE_BLOCK || type == Blocks.BEACON) {
            cir.setReturnValue(TileEntity.INFINITE_EXTENT_AABB);
        } else if (type != null) {
            World w = this.world;
            if (w != null) {
                try {
                    AxisAlignedBB cbb = w.getBlockState(p).getCollisionBoundingBox(w, p);
                    if (cbb != null) {
                        cir.setReturnValue(cbb.offset(p));
                    } else {
                        cir.setReturnValue(new AxisAlignedBB(p.add(-1, 0, -1), p.add(1, 1, 1)));
                    }
                    return;
                } catch (Exception ignored) {
                    cir.setReturnValue(new AxisAlignedBB(p.add(-1, 0, -1), p.add(1, 1, 1)));
                    return;
                }
            }
            cir.setReturnValue(TileEntity.INFINITE_EXTENT_AABB);
        }
    }
}
