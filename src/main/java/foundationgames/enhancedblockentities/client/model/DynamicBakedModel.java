package foundationgames.enhancedblockentities.client.model;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

public class DynamicBakedModel implements IBakedModel {
    private final Function<IBlockState, IBakedModel> selector;
    private final BooleanSupplier aoSupplier;
    private final TextureAtlasSprite particle;

    public DynamicBakedModel(Function<IBlockState, IBakedModel> selector, BooleanSupplier aoSupplier, TextureAtlasSprite particle) {
        this.selector = selector;
        this.aoSupplier = aoSupplier;
        this.particle = particle;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        IBakedModel selected = this.selector.apply(state);
        if (selected == null) {
            return Collections.emptyList();
        }
        return selected.getQuads(state, side, rand);
    }

    @Override
    public boolean isAmbientOcclusion() {
        return this.aoSupplier.getAsBoolean();
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean isBuiltInRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return this.particle;
    }

    @Override
    public ItemCameraTransforms getItemCameraTransforms() {
        return ItemCameraTransforms.DEFAULT;
    }

    @Override
    public ItemOverrideList getOverrides() {
        return ItemOverrideList.NONE;
    }
}
