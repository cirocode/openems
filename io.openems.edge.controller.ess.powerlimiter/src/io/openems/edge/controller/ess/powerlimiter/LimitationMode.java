package io.openems.edge.controller.ess.powerlimiter;
import io.openems.common.types.OptionsEnum;


public enum LimitationMode implements OptionsEnum {
	UNDEFINED(-1, "Undefined"), //
	NONE(0, "No digital input active"), //
	DI1(1, "DI1 active"), //
	DI2(2, "DI2 active"), //
	BOTH(3, "DI1 and DI2 active");

	private final int value;
	private final String name;

	private LimitationMode(int value, String name) {
		this.value = value;
		this.name = name;
	}

	@Override
	public int getValue() {
		return this.value;
	}

	@Override
	public String getName() {
		return this.name;
	}

	@Override
	public OptionsEnum getUndefined() {
		return UNDEFINED;
	}
}