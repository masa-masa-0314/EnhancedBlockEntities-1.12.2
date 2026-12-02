package foundationgames.enhancedblockentities.util;

import foundationgames.enhancedblockentities.EnhancedBlockEntities;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

public enum EBEUtil {;
    public static ResourceLocation id(String path) {
        return new ResourceLocation(EnhancedBlockEntities.NAMESPACE, path);
    }

    public static float angle(EnumFacing facing) {
        switch (facing) {
            case NORTH: return 180.0F;
            case WEST: return 90.0F;
            case SOUTH: return 0.0F;
            case EAST: return 270.0F;
            default: return 0.0F;
        }
    }

    public static void renderBakedModel(IBakedModel model, IBlockState state) {
        if (model == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getBlockRendererDispatcher().getBlockModelRenderer().renderModelBrightnessColor(state, model, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
