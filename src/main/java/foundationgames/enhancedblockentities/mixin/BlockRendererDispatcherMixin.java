package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.util.RenderContext;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockRendererDispatcher.class)
public class BlockRendererDispatcherMixin {
    @Inject(method = "renderBlock", at = @At("HEAD"))
    private void enhanced_bes$pushRenderContext(IBlockState state, BlockPos pos, IBlockAccess blockAccess, BufferBuilder bufferBuilderIn, CallbackInfoReturnable<Boolean> cir) {
        RenderContext.push(blockAccess, pos);
    }

    @Inject(method = "renderBlock", at = @At("RETURN"))
    private void enhanced_bes$popRenderContext(IBlockState state, BlockPos pos, IBlockAccess blockAccess, BufferBuilder bufferBuilderIn, CallbackInfoReturnable<Boolean> cir) {
        RenderContext.pop();
    }

    @Inject(method = "renderBlockDamage", at = @At("HEAD"))
    private void enhanced_bes$pushDamageContext(IBlockState state, BlockPos pos, TextureAtlasSprite texture, IBlockAccess blockAccess, CallbackInfo ci) {
        RenderContext.push(blockAccess, pos);
    }

    @Inject(method = "renderBlockDamage", at = @At("RETURN"))
    private void enhanced_bes$popDamageContext(IBlockState state, BlockPos pos, TextureAtlasSprite texture, IBlockAccess blockAccess, CallbackInfo ci) {
        RenderContext.pop();
    }
}
