package io.openems.edge.controller.ess.powerlimiter;

import io.openems.common.test.AbstractComponentConfig;

@SuppressWarnings("all")
public class MyConfig extends AbstractComponentConfig implements Config {

	protected static class Builder {
		private String id;
		private String essId = "ess0";
		private String inputChannelAddressDi1 = "io0/InputOutput0";
		private String inputChannelAddressDi2 = "io0/InputOutput1";
		private double di1Factor = 0.50;
		private double di2Factor = 0.30;

		private Builder() {
		}

		public Builder setId(String id) {
			this.id = id;
			return this;
		}
		
		public Builder setEssId(String essId) {
			this.essId = essId;
			return this;
		}
		
		public Builder setInputChannelAddressDi1(String inputChannelAddressDi1) {
			this.inputChannelAddressDi1 = inputChannelAddressDi1;
			return this;
		}
		
		public Builder setInputChannelAddressDi2(String inputChannelAddressDi2) {
			this.inputChannelAddressDi2 = inputChannelAddressDi2;
			return this;
		}
		
		public Builder setDi1Factor(double di1Factor) {
			this.di1Factor = di1Factor;
			return this;
		}
		
		public Builder setDi2Factor(double di2Factor) {
			this.di2Factor = di2Factor;
			return this;
		}
		
		
		public MyConfig build() {
			return new MyConfig(this);
		}
	}

	/**
	 * Create a Config builder.
	 * 
	 * @return a {@link Builder}
	 */
	public static Builder create() {
		return new Builder();
	}

	private final Builder builder;

	private MyConfig(Builder builder) {
		super(Config.class, builder.id);
		this.builder = builder;
	}
	
	@Override
	public String essId() {
		return this.builder.essId;
	}
	
	@Override
	public String inputChannelAddressDi1() {
		return this.builder.inputChannelAddressDi1;
	}
	
	@Override
	public String inputChannelAddressDi2() {
		return this.builder.inputChannelAddressDi2;
	}
	
	@Override
	public double di1Factor() {
		return this.builder.di1Factor;
	}
	
	@Override
	public double di2Factor() {
		return this.builder.di2Factor;
	}

}
