package zone.hrt.worldgen.mixin;

import net.minecraft.world.level.levelgen.carver.CanyonWorldCarver;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CanyonWorldCarver.class)
public class MixinCanyonWorldCarver {
  @ModifyVariable(at = @At("STORE"), method = "Lnet/minecraft/world/level/levelgen/carver/CanyonWorldCarver;carve(Lnet/minecraft/world/level/levelgen/carver/CarvingContext;Lnet/minecraft/world/level/levelgen/carver/CanyonCarverConfiguration;Lnet/minecraft/world/level/chunk/ChunkAccess;Ljava/util/function/Function;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/levelgen/Aquifer;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/chunk/CarvingMask;)Z", remap = false, ordinal = 2)
  private float modifyWidth(float width) {
    return width * 10;
  }

  @ModifyVariable(at = @At("STORE"), method = "Lnet/minecraft/world/level/levelgen/carver/CanyonWorldCarver;carve(Lnet/minecraft/world/level/levelgen/carver/CarvingContext;Lnet/minecraft/world/level/levelgen/carver/CanyonCarverConfiguration;Lnet/minecraft/world/level/chunk/ChunkAccess;Ljava/util/function/Function;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/levelgen/Aquifer;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/chunk/CarvingMask;)Z", remap = false, ordinal = 2)
  private int modifyLength(int length) {
    return length * 10;
  }
}
