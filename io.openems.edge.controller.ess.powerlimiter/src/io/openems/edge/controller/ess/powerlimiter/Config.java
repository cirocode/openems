package io.openems.edge.controller.ess.powerlimiter;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(//
		name = "Controller Ess Power Limiter", //
		description = "Limits ESS active power dynamically based on two digital input channels.")
@interface Config {

	@AttributeDefinition(name = "Component-ID", description = "Unique ID of this Component")
	String id() default "ctrlEssPowerLimiter0";

	@AttributeDefinition(name = "Alias", description = "Human-readable name of this Component; defaults to Component-ID")
	String alias() default "";

	@AttributeDefinition(name = "Is enabled?", description = "Is this Component enabled?")
	boolean enabled() default true;
	
	@AttributeDefinition(name = "Ess-ID", description = "ID of the symmetric ESS.")
	String essId() default "ess0";
	
	@AttributeDefinition(name = "DI1 Channel Address", description = "Digital input channel address for DI1, e.g. io0/InputOutput0.")
	String inputChannelAddressDi1();
	
	@AttributeDefinition(name = "DI2 Channel Address", description = "Digital input channel address for DI2, e.g. io0/InputOutput1.")
	String inputChannelAddressDi2();
	
	@AttributeDefinition(name = "DI1 Factor", description = "Decimal multiplier applied to the current ESS active power if only DI1 is active, e.g. 0.5 for 50%.")
	double di1Factor() default 0.50;
	
	@AttributeDefinition(name = "DI2 Factor", description = "Decimal multiplier applied to the current ESS active power if only DI2 is active, e.g. 0.3 for 30%.")
	double di2Factor() default 0.30;

	String webconsole_configurationFactory_nameHint() default "Controller Ess Power Limiter [{id}]";

}