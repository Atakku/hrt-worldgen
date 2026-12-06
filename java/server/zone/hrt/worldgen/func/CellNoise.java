// Copyright 2026 Atakku <https://atakku.dev>
//
// This project is dual licensed under MIT and Apache.

package zone.hrt.worldgen.func;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.phys.Vec3;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import zone.hrt.worldgen.Worldgen;
import zone.hrt.worldgen.Util;

public record CellNoise(DensityFunction argument, DensityFunction noise, DensityFunction factor) implements DensityFunction.SimpleFunction {
  public static final KeyDispatchDataCodec<CellNoise> CODEC_HOLDER = KeyDispatchDataCodec
      .of(RecordCodecBuilder.mapCodec(instance -> instance.group(
          DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument").forGetter(CellNoise::argument),
          DensityFunction.HOLDER_HELPER_CODEC.optionalFieldOf("edge_noise", DensityFunctions.constant(0.0)).forGetter(CellNoise::noise),
          DensityFunction.HOLDER_HELPER_CODEC.optionalFieldOf("factor", DensityFunctions.constant(1.0)).forGetter(CellNoise::factor)
        )
          .apply(instance, CellNoise::new)));

  public double compute(DensityFunction.FunctionContext pos) {
    if(Util.isOutside(pos, Worldgen.R_BLOCKS))
      return 0;

    if (factor.compute(pos) < 1.0)
      return argument.compute(pos);

    Vec3 samplePos = Util.getSamplePos(noise, pos);
    Vec3 p = Util.getNearestPoints(pos, samplePos).findFirst().get();
    FunctionContext cellPos = new SinglePointContext((int)p.x, 0, (int)p.z);

    if (factor.compute(cellPos) < 1.0)
      return argument.compute(pos);

    return argument.compute(cellPos);
  }

  @Override
  public void fillArray(double[] doubles, ContextProvider ctx) {
    ctx.fillAllDirectly(doubles, this);
  }

  @Override
  public DensityFunction mapAll(Visitor visitor) {
    return visitor.apply(new CellNoise(argument.mapAll(visitor), noise.mapAll(visitor), factor.mapAll(visitor)));
  }

  @Override
  public double minValue() {
    return argument.minValue();
  }

  @Override
  public double maxValue() {
    return argument.maxValue();
  }

  @Override
  public KeyDispatchDataCodec<? extends DensityFunction> codec() {
    return CODEC_HOLDER;
  }
}
