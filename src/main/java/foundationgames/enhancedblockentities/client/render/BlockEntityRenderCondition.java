package foundationgames.enhancedblockentities.client.render;

import net.minecraft.tileentity.TileEntity;

@FunctionalInterface
public interface BlockEntityRenderCondition {
    BlockEntityRenderCondition ALWAYS = te -> true;
    BlockEntityRenderCondition NEVER = te -> false;

    boolean shouldRender(TileEntity tileEntity);
}
