package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityChest.class)
public abstract class TileEntityChestMixin extends TileEntity implements AppearanceStateHolder {
    @Shadow public float lidAngle;
    @Shadow public float prevLidAngle;
    @Shadow public TileEntityChest adjacentChestZNeg;
    @Shadow public TileEntityChest adjacentChestXPos;
    @Shadow public TileEntityChest adjacentChestXNeg;
    @Shadow public TileEntityChest adjacentChestZPos;

    @Unique private int enhanced_bes$modelState = 0;
    @Unique private int enhanced_bes$renderState = 0;
    @Unique private int enhanced_bes$closingTicks = 0;

    @Inject(method = "update", at = @At("TAIL"))
    private void enhanced_bes$listenForOpenClose(CallbackInfo ci) {
        if (this.world == null || !this.world.isRemote || !EnhancedBlockEntities.CONFIG.renderEnhancedChests) {
            return;
        }
        boolean open = this.lidAngle > 0.0F || this.prevLidAngle > 0.0F;
        if (!open) {
            if (isChestOpen(this.adjacentChestZNeg) || isChestOpen(this.adjacentChestXPos)
                    || isChestOpen(this.adjacentChestXNeg) || isChestOpen(this.adjacentChestZPos)) {
                open = true;
            }
        }
        int mState = open ? 1 : 0;
        if (mState == 1) {
            this.enhanced_bes$closingTicks = 0;
            if (this.enhanced_bes$modelState != 1 || this.enhanced_bes$renderState != 1) {
                this.updateAppearanceState(1, this.world, this.pos);
            }
        } else {
            if (this.enhanced_bes$modelState != 0) {
                this.enhanced_bes$modelState = 0;
                this.enhanced_bes$closingTicks = 4;
                this.world.markBlockRangeForRenderUpdate(this.pos, this.pos);
            } else if (this.enhanced_bes$closingTicks > 0) {
                this.enhanced_bes$closingTicks--;
                if (this.enhanced_bes$closingTicks == 0) {
                    this.enhanced_bes$renderState = 0;
                }
            }
        }
    }

    @Unique
    private static boolean isChestOpen(TileEntityChest chest) {
        return chest != null && !chest.isInvalid() && (chest.lidAngle > 0.0F || chest.prevLidAngle > 0.0F);
    }

    @Override
    public int getModelState() {
        return this.enhanced_bes$modelState;
    }

    @Override
    public void setModelState(int state) {
        this.enhanced_bes$modelState = state;
    }

    @Override
    public int getRenderState() {
        return this.enhanced_bes$renderState;
    }

    @Override
    public void setRenderState(int state) {
        this.enhanced_bes$renderState = state;
    }
}
