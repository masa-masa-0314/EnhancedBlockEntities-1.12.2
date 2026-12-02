package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntityRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.util.EnumBlockRenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockStateContainer.StateImplementation.class)
public abstract class BlockStateContainerStateMixin {
    @Shadow @Final private Block block;

    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void enhanced_bes$overrideRenderType(CallbackInfoReturnable<EnumBlockRenderType> cir) {
        if (EnhancedBlockEntityRegistry.BLOCKS.contains(this.block)) {
            cir.setReturnValue(EnumBlockRenderType.MODEL);
        }
    }
}
