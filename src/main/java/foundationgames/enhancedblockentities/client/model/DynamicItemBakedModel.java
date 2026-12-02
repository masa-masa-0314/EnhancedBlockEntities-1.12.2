package foundationgames.enhancedblockentities.client.model;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;
import org.lwjgl.util.vector.Vector3f;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class DynamicItemBakedModel implements IBakedModel {
    @SuppressWarnings("deprecation")
    public static final ItemCameraTransforms BLOCK_ITEM_TRANSFORMS = new ItemCameraTransforms(
            new ItemTransformVec3f(new Vector3f(75, 45, 0), new Vector3f(0, 2.5F / 16F, 0), new Vector3f(0.375F, 0.375F, 0.375F)),
            new ItemTransformVec3f(new Vector3f(75, 45, 0), new Vector3f(0, 2.5F / 16F, 0), new Vector3f(0.375F, 0.375F, 0.375F)),
            new ItemTransformVec3f(new Vector3f(0, 225, 0), new Vector3f(0, 0, 0), new Vector3f(0.4F, 0.4F, 0.4F)),
            new ItemTransformVec3f(new Vector3f(0, 45, 0), new Vector3f(0, 0, 0), new Vector3f(0.4F, 0.4F, 0.4F)),
            new ItemTransformVec3f(new Vector3f(0, 0, 0), new Vector3f(0, 0, 0), new Vector3f(1F, 1F, 1F)),
            new ItemTransformVec3f(new Vector3f(30, 225, 0), new Vector3f(0, 0, 0), new Vector3f(0.625F, 0.625F, 0.625F)),
            new ItemTransformVec3f(new Vector3f(0, 0, 0), new Vector3f(0, 3F / 16F, 0), new Vector3f(0.25F, 0.25F, 0.25F)),
            new ItemTransformVec3f(new Vector3f(0, 0, 0), new Vector3f(0, 0, 0), new Vector3f(0.5F, 0.5F, 0.5F))
    );

    private final Supplier<IBakedModel> modelSupplier;
    private final IBakedModel fallback;
    private final BooleanSupplier enabledSupplier;

    public DynamicItemBakedModel(Supplier<IBakedModel> modelSupplier, IBakedModel fallback, BooleanSupplier enabledSupplier) {
        this.modelSupplier = modelSupplier;
        this.fallback = fallback;
        this.enabledSupplier = enabledSupplier;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        IBakedModel model = this.enabledSupplier.getAsBoolean() ? this.modelSupplier.get() : this.fallback;
        return model.getQuads(state, side, rand);
    }

    @Override
    public boolean isAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean isBuiltInRenderer() {
        return !this.enabledSupplier.getAsBoolean() && this.fallback.isBuiltInRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        IBakedModel model = this.enabledSupplier.getAsBoolean() ? this.modelSupplier.get() : this.fallback;
        return model.getParticleTexture();
    }

    @Override
    @SuppressWarnings("deprecation")
    public ItemCameraTransforms getItemCameraTransforms() {
        return this.enabledSupplier.getAsBoolean() ? BLOCK_ITEM_TRANSFORMS : this.fallback.getItemCameraTransforms();
    }

    @Override
    public ItemOverrideList getOverrides() {
        return ItemOverrideList.NONE;
    }
}
