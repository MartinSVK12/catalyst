package sunsetsatellite.catalyst.fluids.api.impl.bemi;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.serializer.EmiIngredientSerializer;
import net.minecraft.core.util.HardIllegalArgumentException;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import sunsetsatellite.catalyst.fluids.util.Fluid;
import sunsetsatellite.catalyst.fluids.util.Fluids;

public class FluidEmiStackSerializer implements EmiIngredientSerializer<FluidEmiStack> {

	public FluidEmiStackSerializer() {
	}

	@Override
	public String getType() {
		return "fluidStack";
	}

	@Override
	public EmiIngredient deserialize(JsonElement element) {
		Identifier id;
		long amount;
		float chance;
		EmiStack remainder = EmiStack.EMPTY;
		JsonObject json = element.getAsJsonObject();
		id = new Identifier(JsonHelper.getString(json, "id"));
		amount = JsonHelper.getLong(json, "amount", 1);
		chance = JsonHelper.getFloat(json, "chance", 1);
		if (JsonHelper.hasElement(json, "remainder")) {
			EmiIngredient ing = EmiIngredientSerializer.getDeserialized(json.get("remainder"));
			if (ing instanceof EmiStack stack) {
				remainder = stack;
			}
		}
		try {
			return new FluidEmiStack(Fluid.fluidMap.get(NamespaceID.fromPool(id.toString())), amount, chance, remainder);
		} catch (HardIllegalArgumentException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public JsonElement serialize(FluidEmiStack stack) {
		JsonObject json = new JsonObject();
		json.addProperty("type", getType());
		json.addProperty("id", stack.getId().toString());
		if (stack.getAmount() != 1) {
			json.addProperty("amount", stack.getAmount());
		}
		if (stack.getChance() != 1) {
			json.addProperty("chance", stack.getChance());
		}
		if (!stack.getRemainder().isEmpty()) {
			EmiStack remainder = stack.getRemainder();
			if (!remainder.getRemainder().isEmpty()) {
				remainder = remainder.copy().setRemainder(EmiStack.EMPTY);
			}
			if (remainder.getRemainder().isEmpty()) {
				JsonElement remainderElement = EmiIngredientSerializer.getSerialized(remainder);
				if (remainderElement != null) {
					json.add("remainder", remainderElement);
				}
			}
		}
		return json;
	}
}
