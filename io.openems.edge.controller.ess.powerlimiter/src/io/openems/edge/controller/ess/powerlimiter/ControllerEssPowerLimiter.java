package io.openems.edge.controller.ess.powerlimiter;

import static io.openems.common.channel.PersistencePriority.HIGH;
import static io.openems.common.types.OpenemsType.INTEGER;
import static io.openems.common.types.OpenemsType.STRING;

import io.openems.common.channel.Unit;
import io.openems.edge.common.channel.Channel;
import io.openems.edge.common.channel.Doc;
import io.openems.edge.common.channel.IntegerReadChannel;
import io.openems.edge.common.channel.value.Value;
import io.openems.edge.common.component.OpenemsComponent;
import io.openems.edge.controller.api.Controller;

public interface ControllerEssPowerLimiter extends Controller, OpenemsComponent {

	public enum ChannelId implements io.openems.edge.common.channel.ChannelId {
		LIMITATION_MODE(Doc.of(STRING) //
				.persistencePriority(HIGH)), //
		TARGET_ACTIVE_POWER(Doc.of(INTEGER) //
				.unit(Unit.WATT) //
				.persistencePriority(HIGH));

		private final Doc doc;

		private ChannelId(Doc doc) {
			this.doc = doc;
		}

		@Override
		public Doc doc() {
			return this.doc;
		}
		
	}
	
	public default Channel<String> getLimitationModeChannel() {
		return this.channel(ChannelId.LIMITATION_MODE);
	}

	public default Value<String> getLimitationMode() {
		return this.getLimitationModeChannel().value();
	}

	public default void _setLimitationMode(LimitationMode value) {
		this.getLimitationModeChannel().setNextValue(value.name());
	}

	public default IntegerReadChannel getTargetActivePowerChannel() {
		return this.channel(ChannelId.TARGET_ACTIVE_POWER);
	}

	public default Value<Integer> getTargetActivePower() {
		return this.getTargetActivePowerChannel().value();
	}

	public default void _setTargetActivePower(Integer value) {
		this.getTargetActivePowerChannel().setNextValue(value);
	}

}
