package com.skyframework.storagepotiontable.upgrade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Items;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

import java.util.ArrayList;
import java.util.List;

/** 5 ranuras vanilla sobre el inventario guardado en el ítem de mejora. La pestaña las coloca. */
public class PotionTableUpgradeContainer extends UpgradeContainerBase<PotionTableUpgradeWrapper, PotionTableUpgradeContainer> {

	private final List<Slot> brewingSlots = new ArrayList<>();

	public PotionTableUpgradeContainer(Player player, int upgradeContainerId, PotionTableUpgradeWrapper upgradeWrapper,
			UpgradeContainerType<PotionTableUpgradeWrapper, PotionTableUpgradeContainer> type) {
		super(player, upgradeContainerId, upgradeWrapper, type);
		Container inventory = upgradeWrapper.getBrewingLogic().getInventory();
		for (int i = 0; i < BrewingLogic.BOTTLE_SLOTS; i++) {
			add(new Slot(inventory, i, -100, -100) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return BrewingLogic.isBottle(stack);
				}

				@Override
				public int getMaxStackSize() {
					return 1;
				}
			});
		}
		add(new Slot(inventory, BrewingLogic.INGREDIENT_SLOT, -100, -100) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return player.level().potionBrewing().isIngredient(stack);
			}
		});
		add(new Slot(inventory, BrewingLogic.FUEL_SLOT, -100, -100) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(Items.BLAZE_POWDER);
			}
		});
	}

	private void add(Slot slot) {
		slots.add(slot);
		brewingSlots.add(slot);
	}

	public List<Slot> getBrewingSlots() {
		return brewingSlots;
	}

	public BrewingLogic getBrewingLogic() {
		return upgradeWrapper.getBrewingLogic();
	}

	@Override
	public void handlePacket(CompoundTag data) {
	}
}
