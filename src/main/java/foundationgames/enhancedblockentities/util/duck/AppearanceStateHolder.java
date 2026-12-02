package foundationgames.enhancedblockentities.util.duck;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface AppearanceStateHolder {
    int getModelState();

    void setModelState(int state);

    int getRenderState();

    void setRenderState(int state);

    default void updateAppearanceState(int state, World world, BlockPos pos) {
        this.setModelState(state);
        this.setRenderState(state);
        if (world != null) {
            world.markBlockRangeForRenderUpdate(pos, pos);
        }
    }
}
