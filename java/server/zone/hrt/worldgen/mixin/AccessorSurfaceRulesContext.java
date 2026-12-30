package zone.hrt.worldgen.mixin;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Supplier;

@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$Context")
public interface AccessorSurfaceRulesContext {
  @Accessor("biome")
  Supplier<Holder<Biome>> getBiome();
}
