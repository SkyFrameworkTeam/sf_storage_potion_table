package com.skyframework.storagepotiontable.client;

import com.skyframework.storagepotiontable.PotionTableMod;
import com.skyframework.storagepotiontable.upgrade.BrewingLogic;
import com.skyframework.storagepotiontable.upgrade.PotionTableUpgradeContainer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

import java.util.List;

/**
 * Pestaña: combustible arriba a la izquierda, ingrediente arriba en el centro, 3 botellas abajo
 * (misma disposición que el soporte de pociones vanilla).
 */
public class PotionTableUpgradeTab extends UpgradeSettingsTab<PotionTableUpgradeContainer> {

	private static final int W = 64;
	private static final int H = 56;
	// Posiciones (marco 18x18) dentro del control: botellas 0-2, ingrediente, combustible.
	private static final int[][] FRAMES = {{1, 37}, {23, 37}, {45, 37}, {23, 1}, {1, 1}};

	private final BrewingControl control;

	public PotionTableUpgradeTab(PotionTableUpgradeContainer container, Position position, StorageScreenBase<?> screen) {
		super(container, position, screen,
				Component.translatable("gui." + PotionTableMod.MOD_ID + ".tab"),
				Component.translatable("gui." + PotionTableMod.MOD_ID + ".tab.tooltip"));
		openTabDimension = new Dimension(W + 6, 24 + H + 4);
		control = addHideableChild(new BrewingControl(new Position(x + 3, y + 24), container));
	}

	@Override
	protected void moveSlotsToTab() {
		List<Slot> slots = getContainer().getBrewingSlots();
		for (int i = 0; i < slots.size() && i < FRAMES.length; i++) {
			Slot slot = slots.get(i);
			slot.x = control.left() - screen.getLeftX() + FRAMES[i][0] + 1;
			slot.y = control.top() - screen.getTopY() + FRAMES[i][1] + 1;
		}
	}

	private static final class BrewingControl extends WidgetBase {
		private final PotionTableUpgradeContainer container;

		private BrewingControl(Position position, PotionTableUpgradeContainer container) {
			super(position, new Dimension(W, H));
			this.container = container;
		}

		int left() {
			return x;
		}

		int top() {
			return y;
		}

		@Override
		protected void renderBg(GuiGraphics graphics, Minecraft minecraft, int mouseX, int mouseY) {
			for (int[] frame : FRAMES) {
				int fx = x + frame[0];
				int fy = y + frame[1];
				graphics.fill(fx, fy, fx + 18, fy + 18, 0xFF373737);
				graphics.fill(fx + 1, fy + 1, fx + 18, fy + 18, 0xFFFFFFFF);
				graphics.fill(fx + 1, fy + 1, fx + 17, fy + 17, 0xFF8B8B8B);
			}
			BrewingLogic logic = container.getBrewingLogic();
			// Combustible (barra naranja bajo su ranura).
			int fuelWidth = Math.round(16 * Math.min(1F, logic.getFuel() / (float) BrewingLogic.FUEL_PER_BLAZE));
			graphics.fill(x + 2, y + 21, x + 18, y + 24, 0xFF373737);
			graphics.fill(x + 2, y + 21, x + 2 + fuelWidth, y + 24, 0xFFE8A33B);
			// Progreso (barra vertical que baja del ingrediente a las botellas).
			graphics.fill(x + 48, y + 2, x + 52, y + 34, 0xFF373737);
			if (logic.isBrewing()) {
				float progress = 1F - logic.getRemaining() / (float) logic.getTotal();
				int fill = Math.round(32 * Math.max(0F, Math.min(1F, progress)));
				graphics.fill(x + 48, y + 2, x + 52, y + 2 + fill, 0xFFB57CE8);
			}
		}

		@Override
		protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		}

		@Override
		public void updateNarration(NarrationElementOutput output) {
		}
	}
}
