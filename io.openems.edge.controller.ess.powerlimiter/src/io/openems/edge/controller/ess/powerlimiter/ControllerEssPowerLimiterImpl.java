package io.openems.edge.controller.ess.powerlimiter;

import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.openems.common.exceptions.OpenemsError.OpenemsNamedException;
import io.openems.common.types.ChannelAddress;
import io.openems.edge.common.channel.BooleanReadChannel;
import io.openems.edge.common.component.AbstractOpenemsComponent;
import io.openems.edge.common.component.ComponentManager;
import io.openems.edge.common.component.OpenemsComponent;
import io.openems.edge.controller.api.Controller;
import io.openems.edge.ess.api.ManagedSymmetricEss;

@Designate(ocd = Config.class, factory = true)
@Component(//
		name = "Controller.Ess.PowerLimiter", //
		immediate = true, //
		configurationPolicy = ConfigurationPolicy.REQUIRE //
)
public class ControllerEssPowerLimiterImpl extends AbstractOpenemsComponent implements ControllerEssPowerLimiter, Controller, OpenemsComponent {

	private final Logger log = LoggerFactory.getLogger(ControllerEssPowerLimiterImpl.class);
	
	@Reference
	private ComponentManager componentManager;
	
	private String essId;
	private ChannelAddress inputChannelAddressDi1;
	private ChannelAddress inputChannelAddressDi2;
	private double di1Factor;
	private double di2Factor;

	public ControllerEssPowerLimiterImpl() {
		super(//
				OpenemsComponent.ChannelId.values(), //
				Controller.ChannelId.values(), //
				ControllerEssPowerLimiter.ChannelId.values() //
		);
	}

	@Activate
	private void activate(ComponentContext context, Config config) throws OpenemsNamedException {
		super.activate(context, config.id(), config.alias(), config.enabled());
		this.essId = config.essId();
		this.inputChannelAddressDi1 = parseChannelAddress("DI1", config.inputChannelAddressDi1());
		this.inputChannelAddressDi2 = parseChannelAddress("DI2", config.inputChannelAddressDi2());
		this.di1Factor = sanitizeFactor("DI1", config.di1Factor());
		this.di2Factor = sanitizeFactor("DI2", config.di2Factor());
	}

	@Deactivate
	protected void deactivate() {
		super.deactivate();
	}

	@Override
	public void run() throws OpenemsNamedException {
		var ess = this.getEss();
		if (ess == null) {
			// Without an ESS there is nowhere safe to write the target power. Set this
			// controller's own status channels to an undefined state and stop this cycle.
			this.clearOutput(null, LimitationMode.UNDEFINED);
			return;
		}
		
		var activePowerOpt = ess.getActivePower();
		if (!activePowerOpt.isDefined()) {
			// Undefined values happen in OpenEMS when data is temporarily unavailable. In
			// that case the safe behavior is to avoid writing a calculated setpoint.
			this.logWarn(this.log, "ActivePower is undefined for ESS [" + this.essId + "].");
			this.clearOutput(ess, LimitationMode.UNDEFINED);
			return;
		}
		
		
		var di1 = this.readDigitalInput(this.inputChannelAddressDi1);
		var di2 = this.readDigitalInput(this.inputChannelAddressDi2);
		if (di1 == null || di2 == null) {
			// If either input cannot be read, the controller cannot reliably choose between
			// NONE, DI1, DI2 and BOTH. Fail safely for this cycle.
			this.clearOutput(ess, LimitationMode.UNDEFINED);
			return;
		}
		
		var mode = getLimitationMode(di1, di2);

		var targetPower = PowerLimitCalculator.calculateTargetPower(activePowerOpt.get(), mode, this.di1Factor,
				this.di2Factor);
		
		ess.getSetActivePowerEqualsChannel().setNextWriteValue(targetPower);

		this._setTargetActivePower(targetPower);
		this._setLimitationMode(mode);
		
		
	}
	
	
	private ChannelAddress parseChannelAddress(String name, String value) {
		try {
			return ChannelAddress.fromString(value);
		} catch (OpenemsNamedException e) {
			this.logWarn(this.log, "Invalid " + name + " channel address [" + value + "]: " + e.getMessage());
			return null;
		}
	}
	
	private double sanitizeFactor(String name, double value) {
		if (value < 0) {
			this.logWarn(this.log, "Invalid " + name + " factor [" + (value * 100)  + "%]. Using [0%].");
			return 0;
		}
		if (value > 1) {
			this.logWarn(this.log, "Invalid " + name + " factor [" + (value * 100) + "%]. Using [100%].");
			return 1;
		}
		return value;
	}
	
	private ManagedSymmetricEss getEss() {
		try {
			return this.componentManager.getComponent(this.essId);
		} catch (OpenemsNamedException | IllegalArgumentException e) {
			this.logWarn(this.log, "Unable to resolve ESS [" + this.essId + "]: " + e.getMessage());
			return null;
		}
	}
	
	private Boolean readDigitalInput(ChannelAddress channelAddress) {
		if (channelAddress == null) {
			return null;
		}
		try {
			BooleanReadChannel channel = this.componentManager.getChannel(channelAddress);
			var value = channel.value();
			if (!value.isDefined()) {
				this.logWarn(this.log, "Digital input [" + channelAddress + "] is undefined.");
				return null;
			}
			return value.get();
		} catch (OpenemsNamedException | IllegalArgumentException | ClassCastException e) {
			this.logWarn(this.log, "Unable to read digital input [" + channelAddress + "]: " + e.getMessage());
			return null;
		}
	}
	
	protected static LimitationMode getLimitationMode(boolean di1, boolean di2) {
		if (di1 && di2) {
			return LimitationMode.BOTH;
		}
		if (di1) {
			return LimitationMode.DI1;
		}
		if (di2) {
			return LimitationMode.DI2;
		}
		return LimitationMode.NONE;
	}
	
	
	private void clearOutput(ManagedSymmetricEss ess, LimitationMode mode) throws OpenemsNamedException {
		if (ess != null) {
			ess.getSetActivePowerEqualsChannel().setNextWriteValue(null);
		}
		this._setTargetActivePower(null);
		this._setLimitationMode(mode);
	}
	
	
	
}
