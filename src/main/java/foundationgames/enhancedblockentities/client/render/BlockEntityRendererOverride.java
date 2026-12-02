package foundationgames.enhancedblockentities.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

public abstract class BlockEntityRendererOverride {
    public abstract void render(TileEntitySpecialRenderer<TileEntity> renderer, TileEntity tileEntity, double x, double y, double z, float partialTicks, int destroyStage, float alpha);

    public void onModelsReload() {}
}
