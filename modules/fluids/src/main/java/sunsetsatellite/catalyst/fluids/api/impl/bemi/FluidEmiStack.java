package sunsetsatellite.catalyst.fluids.api.impl.bemi;

import com.google.common.collect.Lists;
import com.rewindmc.retroemi.RetroEMI;
import dev.emi.emi.api.render.EmiRender;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.platform.EmiAgnos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TextTooltipComponent;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.core.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import sunsetsatellite.catalyst.core.util.EnhancedItemElement;
import sunsetsatellite.catalyst.core.util.NumberUtil;
import sunsetsatellite.catalyst.fluids.util.Fluid;
import sunsetsatellite.catalyst.fluids.util.FluidStack;

import java.util.List;
import java.util.stream.Collectors;

public class FluidEmiStack extends EmiStack {

	private static final EnhancedItemElement itemRenderer = new EnhancedItemElement(Minecraft.getMinecraft());
	public FluidStack fluidStack;

	public FluidEmiStack(FluidStack stack){
		this.fluidStack = stack;
		setAmount(stack.amount);
	}

	public static FluidEmiStack of(FluidStack stack){
		return new FluidEmiStack(stack);
	}

	public static FluidEmiStack of(Fluid fluid){
		return new FluidEmiStack(new FluidStack(fluid, 0));
	}

	public FluidEmiStack(Fluid fluid, long amount){
		this(new FluidStack(fluid, (int) amount));
	}

	public FluidEmiStack(Fluid fluid, long amount, float chance, EmiStack remainder){
		this(new FluidStack(fluid, (int) amount));
		setChance(chance);
		setRemainder(remainder);
	}

	@Override
	public EmiStack copy() {
		FluidEmiStack e = new FluidEmiStack(fluidStack);
		e.setChance(chance);
		e.setRemainder(getRemainder().copy());
		e.comparison = comparison;
		return e;
	}

	@Override
	public void render(DrawContext draw, int x, int y, float delta, int flags) {
		if ((flags & RENDER_ICON) != 0) {
			itemRenderer.render(fluidStack.toItemStack(), x, y, fluidStack.amount > 0 ? NumberUtil.format(fluidStack.amount) : "");
		}
		if ((flags & RENDER_REMAINDER) != 0) {
			EmiRender.renderRemainderIcon(this, draw, x, y);
		}
	}

	@Override
	public boolean isEmpty() {
		return fluidStack.toItemStack() == null;
	}

	@Override
	public NbtCompound getNbt() {
		return null;
	}

	@Override
	public Object getKey() {
		return fluidStack.fluid;
	}

	@Override
	public Identifier getId() {
		return new Identifier(fluidStack.fluid.id.namespace(), fluidStack.fluid.id.value());
	}

	@Override
	public List<Text> getTooltipText() {
		return EmiAgnos.getItemTooltip(fluidStack.toItemStack()).stream()
			.map(c -> Text.literal(c instanceof TextTooltipComponent t ? t.getText() : ""))
			.collect(Collectors.toList());
	}

	@Override
	public List<TooltipComponent> getTooltip() {
		ItemStack stack = fluidStack.toItemStack();
		List<TooltipComponent> list = Lists.newArrayList();
		if (!isEmpty()) {
			list.addAll(EmiAgnos.getItemTooltip(stack));
			if(fluidStack.amount > 0){
				list.add(TooltipComponent.of(Text.literal(fluidStack.amount+"mB").formatted(Formatting.GRAY)));
			}
			list.add(TooltipComponent.of(Text.literal(RetroEMI.getMod(stack))
				.setStyle(
					Style.EMPTY.withFormatting(Formatting.ITALIC)
						.withColor(0x5555FF)
				)
			));
			list.addAll(super.getTooltip());
		}
		return list;
	}

	@Override
	public Text getName() {
		return Text.literal(fluidStack.fluid.getName());
	}
}
