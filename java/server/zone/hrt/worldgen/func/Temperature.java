// Copyright 2026 Atakku <https://atakku.dev>
//
// This project is dual licensed under MIT and Apache.

package zone.hrt.worldgen.func;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import zone.hrt.worldgen.Util;
import zone.hrt.worldgen.Worldgen;

public record Temperature(DensityFunction shift) implements DensityFunction.SimpleFunction {
  public static final KeyDispatchDataCodec<Temperature> CODEC_HOLDER = KeyDispatchDataCodec
      .of(RecordCodecBuilder.mapCodec(instance -> instance.group(
          DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift").forGetter(Temperature::shift))
          .apply(instance, Temperature::new)));

  public double compute(DensityFunction.FunctionContext pos) {
    if (Util.isOutside(pos, Worldgen.R_BLOCKS))
      return 0;

    double raw = (Util.rotZ(pos) / Worldgen.CR_BLOCKS + 0.05f) / 1.4f;
    double shift = this.shift.compute(new SinglePointContext((int) Util.rotX(pos), 0, (int) (Util.rotZ(pos) / 10.)));

    return Mth.clamp(raw + shift, -1, 1);
  }

  @Override
  public void fillArray(double[] doubles, ContextProvider ctx) {
    ctx.fillAllDirectly(doubles, this);
  }

  @Override
  public DensityFunction mapAll(Visitor visitor) {
    return visitor.apply(new Temperature(shift.mapAll(visitor)));
  }

  @Override
  public double minValue() {
    return -1;
  }

  @Override
  public double maxValue() {
    return 1;
  }

  @Override
  public KeyDispatchDataCodec<? extends DensityFunction> codec() {
    return CODEC_HOLDER;
  }
}