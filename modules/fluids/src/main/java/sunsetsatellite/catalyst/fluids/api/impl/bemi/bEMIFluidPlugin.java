package sunsetsatellite.catalyst.fluids.api.impl.bemi;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import sunsetsatellite.catalyst.fluids.util.Fluid;
import sunsetsatellite.catalyst.fluids.util.Fluids;

public class bEMIFluidPlugin implements EmiPlugin {
	@Override
	public void register(EmiRegistry registry) {
		registry.addIngredientSerializer(FluidEmiStack.class, new FluidEmiStackSerializer());
		for (Fluid fluid : Fluid.fluidMap.values()) {
			if(fluid == Fluids.WATER || fluid == Fluids.LAVA || fluid == Fluids.ACID) continue;
			registry.addEmiStack(FluidEmiStack.of(fluid));
		}
	}
}
