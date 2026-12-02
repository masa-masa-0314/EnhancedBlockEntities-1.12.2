package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.client.model.EBEModelBakery;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockModelShapes;
import net.minecraft.client.renderer.block.model.IBakedModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(BlockModelShapes.class)
public class BlockModelShapesMixin {
    @Shadow @Final private Map<IBlockState, IBakedModel> bakedModelStore;

    @Inject(method = "reloadModels", at = @At("TAIL"))
    private void enhanced_bes$injectBakedModels(CallbackInfo ci) {
        EBEModelBakery.onReloadModels(this.bakedModelStore);
    }
}
