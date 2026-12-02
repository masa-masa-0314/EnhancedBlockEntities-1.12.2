package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.util.BlockRenderLayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockShulkerBox.class)
public abstract class BlockShulkerBoxMixin extends net.minecraft.block.BlockContainer {
    protected BlockShulkerBoxMixin(net.minecraft.block.material.Material materialIn) {
        super(materialIn);
    }

    @Override
    public BlockRenderLayer getRenderLayer() {
        return EnhancedBlockEntities.CONFIG.renderEnhancedShulkerBoxes ? BlockRenderLayer.CUTOUT_MIPPED : super.getRenderLayer();
    }
}
