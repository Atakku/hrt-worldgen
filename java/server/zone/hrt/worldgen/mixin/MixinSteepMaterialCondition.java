package zone.hrt.worldgen.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$Context$SteepMaterialCondition")
public abstract class MixinSteepMaterialCondition {
  @Unique
  private AccessorSurfaceRulesContext src;

  @Inject(at = @At("TAIL"), method = "<init>")
  private void init(@Coerce Object src, CallbackInfo ci) {
    this.src = (AccessorSurfaceRulesContext) src;
  }

  @Inject(at = @At("HEAD"), method = "compute()Z", cancellable = true)
  private void compute(CallbackInfoReturnable<Boolean> cir) {
    Supplier<Holder<Biome>> biome = this.src.getBiome();
    if (biome != null && biome.get().is(Biomes.SNOWY_SLOPES)) {
      cir.setReturnValue(false);
    }
  }
}
