package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import foundationgames.enhancedblockentities.util.duck.AppearanceStateHolder;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnderChest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityEnderChest.class)
public abstract class TileEntityEnderChestMixin extends TileEntity implements AppearanceStateHolder {
    @Shadow public float lidAngle;
    @Shadow public float prevLidAngle;

    @Unique private int enhanced_bes$modelState = 0;
    @Unique private int enhanced_bes$renderState = 0;
    @Unique private int enhanced_bes$closingTicks = 0;

    @Inject(method = "update", at = @At("TAIL"))
    private void enhanced_bes$listenForOpenClose(CallbackInfo ci) {
        if (this.world == null || !this.world.isRemote || !EnhancedBlockEntities.CONFIG.renderEnhancedChests) {
            return;
        }
        int mState = (this.lidAngle > 0.0F || this.prevLidAngle > 0.0F) ? 1 : 0;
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
