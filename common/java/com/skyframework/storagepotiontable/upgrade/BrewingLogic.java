package com.skyframework.storagepotiontable.upgrade;

import com.skyframework.storagepotiontable.PotionTableMod;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Soporte de pociones guardado DENTRO del ítem de mejora (componentes vanilla, igual en Fabric y
 * NeoForge): minecraft:container = 5 ranuras (0-2 botellas, 3 ingrediente, 4 combustible) y
 * minecraft:custom_data = progreso. Reglas copiadas de BrewingStandBlockEntity: 1 polvo de blaze = 20
 * destilados, 400 ticks por destilado (÷ speedMultiplier), el ingrediente se gasta al terminar.
 */
public class BrewingLogic {

	public static final int BOTTLE_SLOTS = 3;
	public static final int INGREDIENT_SLOT = 3;
	public static final int FUEL_SLOT = 4;
	public static final int SIZE = 5;
	public static final int FUEL_PER_BLAZE = 20;
	public static final int BREW_TIME = 400;
	/** El wrapper llama a tick() cada STEP ticks (cooldown de Sophisticated). */
	public static final int STEP = 10;

	private static final String KEY = "sf_potion_table";

	private final ItemStack upgrade;
	private final Consumer<ItemStack> saveHandler;
	private final Inventory inventory;

	public BrewingLogic(ItemStack upgrade, Consumer<ItemStack> saveHandler) {
		this.upgrade = upgrade;
		this.saveHandler = saveHandler;
		this.inventory = new Inventory();
		ItemContainerContents contents = upgrade.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		NonNullList<ItemStack> stored = NonNullList.withSize(SIZE, ItemStack.EMPTY);
		contents.copyInto(stored);
		inventory.loading = true;
		for (int i = 0; i < SIZE; i++) {
			inventory.setItem(i, stored.get(i));
		}
		inventory.loading = false;
	}

	public SimpleContainer getInventory() {
		return inventory;
	}

	// --- Estado (custom_data del ítem de mejora) ---

	private CompoundTag state() {
		CustomData data = upgrade.get(DataComponents.CUSTOM_DATA);
		return data == null ? new CompoundTag() : data.copyTag().getCompound(KEY);
	}

	private void writeState(int fuel, int remaining, int total) {
		CustomData.update(DataComponents.CUSTOM_DATA, upgrade, tag -> {
			CompoundTag state = new CompoundTag();
			state.putInt("fuel", fuel);
			state.putInt("remaining", remaining);
			state.putInt("total", total);
			tag.put(KEY, state);
		});
	}

	public int getFuel() {
		return state().getInt("fuel");
	}

	public int getRemaining() {
		return state().getInt("remaining");
	}

	public int getTotal() {
		int total = state().getInt("total");
		return total <= 0 ? BREW_TIME : total;
	}

	public boolean isBrewing() {
		return getRemaining() > 0;
	}

	// --- Lógica ---

	/** @return true si hizo algo (para que el wrapper no entre en espera larga). */
	public boolean tick(Level level) {
		PotionBrewing brewing = level.potionBrewing();
		int fuel = getFuel();
		int remaining = getRemaining();
		int total = getTotal();
		boolean brewable = isBrewable(brewing);

		if (remaining > 0) {
			if (!brewable) {
				// Se cambió el ingrediente o las botellas: se cancela como en el soporte vanilla.
				writeState(fuel, 0, total);
				save();
				return false;
			}
			remaining -= STEP;
			if (remaining <= 0) {
				doBrew(brewing);
				remaining = 0;
			}
			writeState(fuel, remaining, total);
			save();
			return true;
		}

		if (!brewable) {
			return false;
		}
		ItemStack fuelStack = inventory.getItem(FUEL_SLOT);
		if (fuel <= 0 && fuelStack.is(Items.BLAZE_POWDER)) {
			fuel = FUEL_PER_BLAZE;
			fuelStack.shrink(1);
			inventory.setChanged();
		}
		if (fuel <= 0) {
			return false;
		}
		total = Math.max(STEP, (int) Math.round(BREW_TIME / PotionTableMod.Config.get().speedMultiplier));
		writeState(fuel - 1, total, total);
		save();
		return true;
	}

	private boolean isBrewable(PotionBrewing brewing) {
		ItemStack ingredient = inventory.getItem(INGREDIENT_SLOT);
		if (ingredient.isEmpty() || !brewing.isIngredient(ingredient)) {
			return false;
		}
		for (int i = 0; i < BOTTLE_SLOTS; i++) {
			ItemStack bottle = inventory.getItem(i);
			if (!bottle.isEmpty() && brewing.hasMix(bottle, ingredient)) {
				return true;
			}
		}
		return false;
	}

	private void doBrew(PotionBrewing brewing) {
		ItemStack ingredient = inventory.getItem(INGREDIENT_SLOT);
		for (int i = 0; i < BOTTLE_SLOTS; i++) {
			inventory.setItem(i, brewing.mix(ingredient, inventory.getItem(i)));
		}
		ItemStack remainder = ingredient.getItem().hasCraftingRemainingItem()
				? new ItemStack(ingredient.getItem().getCraftingRemainingItem()) : ItemStack.EMPTY;
		ingredient.shrink(1);
		if (ingredient.isEmpty() && !remainder.isEmpty()) {
			inventory.setItem(INGREDIENT_SLOT, remainder);
		}
		inventory.setChanged();
	}

	public static boolean isBottle(ItemStack stack) {
		return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE);
	}

	private void save() {
		saveHandler.accept(upgrade);
	}

	/** Contenedor vanilla que guarda en el ítem de mejora en cada cambio. */
	private final class Inventory extends SimpleContainer {
		private boolean loading;

		private Inventory() {
			super(SIZE);
		}

		@Override
		public void setChanged() {
			super.setChanged();
			if (loading) {
				return;
			}
			NonNullList<ItemStack> copy = NonNullList.withSize(SIZE, ItemStack.EMPTY);
			for (int i = 0; i < SIZE; i++) {
				copy.set(i, getItem(i).copy());
			}
			upgrade.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(copy));
			save();
		}
	}
}
