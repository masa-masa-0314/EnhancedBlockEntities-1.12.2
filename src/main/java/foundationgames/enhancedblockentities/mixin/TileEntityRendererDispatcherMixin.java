package foundationgames.enhancedblockentities.mixin;

import foundationgames.enhancedblockentities.EnhancedBlockEntityRegistry;
import foundationgames.enhancedblockentities.client.render.entity.SignBlockEntityRendererOverride;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.MinecraftForgeClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityRendererDispatcher.class)
public abstract class TileEntityRendererDispatcherMixin {
    @Shadow public abstract <T extends TileEntity> TileEntitySpecialRenderer<T> getRenderer(TileEntity tileEntityIn);

    @Unique
    private boolean enhanced_bes$inWorldRender = false;

    @Inject(method = "preDrawBatch", at = @At("HEAD"), remap = false)
    private void enhanced_bes$onPreDrawBatch(CallbackInfo ci) {
        if (MinecraftForgeClient.getRenderPass() == 0) {
            SignBlockEntityRendererOverride.onBeginFrame();
        }
    }

    @Inject(
            method = "render(Lnet/minecraft/tileentity/TileEntity;FI)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void enhanced_bes$enterWorldRender(TileEntity tileentityIn, float partialTicks, int destroyStage, CallbackInfo ci) {
        if (destroyStage < 0 && tileentityIn != null && tileentityIn.hasWorld()) {
            EnhancedBlockEntityRegistry.Entry entry = EnhancedBlockEntityRegistry.ENTITIES.get(tileentityIn.getClass());
            if (entry != null && EnhancedBlockEntityRegistry.BLOCKS.contains(tileentityIn.getBlockType())) {
                if (!entry.condition.shouldRender(tileentityIn)) {
                    ci.cancel();
                    return;
                }
            }
        }
        this.enhanced_bes$inWorldRender = true;
    }

    @Inject(
            method = "render(Lnet/minecraft/tileentity/TileEntity;FI)V",
            at = @At("RETURN")
    )
    private void enhanced_bes$exitWorldRender(TileEntity tileentityIn, float partialTicks, int destroyStage, CallbackInfo ci) {
        this.enhanced_bes$inWorldRender = false;
    }

    @Inject(
            method = "render(Lnet/minecraft/tileentity/TileEntity;DDDFIF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void enhanced_bes$renderOverrides(TileEntity tileEntityIn, double x, double y, double z, float partialTicks, int destroyStage, float alpha, CallbackInfo ci) {
        if (!this.enhanced_bes$inWorldRender || destroyStage >= 0 || tileEntityIn == null || !tileEntityIn.hasWorld()) return;

        EnhancedBlockEntityRegistry.Entry entry = EnhancedBlockEntityRegistry.ENTITIES.get(tileEntityIn.getClass());
        if (entry != null && EnhancedBlockEntityRegistry.BLOCKS.contains(tileEntityIn.getBlockType())) {
            if (entry.condition.shouldRender(tileEntityIn)) {
                TileEntitySpecialRenderer<TileEntity> renderer = this.getRenderer(tileEntityIn);
                if (renderer != null) {
                    entry.renderer.render(renderer, tileEntityIn, x, y, z, partialTicks, destroyStage, alpha);
                }
            }
            ci.cancel();
        }
    }
}
