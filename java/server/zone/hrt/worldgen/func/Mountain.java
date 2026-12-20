// Copyright 2026 Atakku <https://atakku.dev>
//
// This project is dual licensed under MIT and Apache.

package zone.hrt.worldgen.func;

import net.minecraft.util.CubicSpline;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.level.levelgen.DensityFunction;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import zone.hrt.worldgen.Worldgen;
import zone.hrt.worldgen.Util;

public record Mountain(DensityFunction temperature, DensityFunction mountainNoise)
    implements DensityFunction.SimpleFunction {
  public static final KeyDispatchDataCodec<Mountain> CODEC_HOLDER = KeyDispatchDataCodec
      .of(RecordCodecBuilder.mapCodec(instance -> instance.group(
          DensityFunction.HOLDER_HELPER_CODEC.fieldOf("temperature").forGetter(Mountain::temperature),
          DensityFunction.HOLDER_HELPER_CODEC.fieldOf("mountain_noise").forGetter(Mountain::mountainNoise))
          .apply(instance, Mountain::new)));

  private static final CubicSpline<Float, ToFloatFunction<Float>> MNT_SPLINE;
  static {
    float radius = 0.001f;
    float derivative = 10f;

    CubicSpline.Builder<Float, ToFloatFunction<Float>> spline = CubicSpline.builder(ToFloatFunction.IDENTITY);
    for (float peak : new float[] { -0.45f, 0.55f }) {
      spline = spline.addPoint(peak - radius, 0f, -derivative);
      spline = spline.addPoint(peak + radius, 0f, derivative);
    }
    MNT_SPLINE = spline.build();
  }

  public double compute(DensityFunction.FunctionContext pos) {
    if (Util.isOutside(pos, Worldgen.R_BLOCKS))
      return 0;

    return Mth.clamp(MNT_SPLINE.apply((float) (temperature.compute(pos) + mountainNoise.compute(pos))), 0.0, 1.0);
  }

  @Override
  public void fillArray(double[] doubles, ContextProvider ctx) {
    ctx.fillAllDirectly(doubles, this);
  }

  @Override
  public DensityFunction mapAll(Visitor visitor) {
    return visitor.apply(new Mountain(temperature.mapAll(visitor), mountainNoise.mapAll(visitor)));
  }

  @Override
  public double minValue() {
    return 0.0;
  }

  @Override
  public double maxValue() {
    return 1.0;
  }

  @Override
  public KeyDispatchDataCodec<? extends DensityFunction> codec() {
    return CODEC_HOLDER;
  }
}
