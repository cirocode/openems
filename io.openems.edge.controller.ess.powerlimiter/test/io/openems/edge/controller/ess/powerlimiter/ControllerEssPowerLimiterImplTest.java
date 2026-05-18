package io.openems.edge.controller.ess.powerlimiter;

import static io.openems.edge.controller.ess.powerlimiter.ControllerEssPowerLimiter.ChannelId.TARGET_ACTIVE_POWER;
import static io.openems.edge.ess.api.ManagedSymmetricEss.ChannelId.SET_ACTIVE_POWER_EQUALS;
import static io.openems.edge.ess.api.SymmetricEss.ChannelId.ACTIVE_POWER;
import static io.openems.edge.io.test.DummyInputOutput.ChannelId.INPUT_OUTPUT0;
import static io.openems.edge.io.test.DummyInputOutput.ChannelId.INPUT_OUTPUT1;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import io.openems.edge.common.test.AbstractComponentTest.TestCase;
import io.openems.edge.common.test.DummyComponentManager;
import io.openems.edge.controller.test.ControllerTest;
import io.openems.edge.ess.test.DummyManagedSymmetricEss;
import io.openems.edge.io.test.DummyInputOutput;

public class ControllerEssPowerLimiterImplTest {

	@Test
	public void testGetLimitationMode() {
		assertEquals(LimitationMode.NONE, ControllerEssPowerLimiterImpl.getLimitationMode(false, false));
		assertEquals(LimitationMode.DI1, ControllerEssPowerLimiterImpl.getLimitationMode(true, false));
		assertEquals(LimitationMode.DI2, ControllerEssPowerLimiterImpl.getLimitationMode(false, true));
		assertEquals(LimitationMode.BOTH, ControllerEssPowerLimiterImpl.getLimitationMode(true, true));
	}

	@Test
	public void testCalculateTargetPower() {
		assertEquals(-5000, PowerLimitCalculator.calculateTargetPower(-10_000, LimitationMode.DI1, 0.5, 0.3));
		assertEquals(-2400, PowerLimitCalculator.calculateTargetPower(-8_000, LimitationMode.DI2, 0.5, 0.3));
		assertEquals(0, PowerLimitCalculator.calculateTargetPower(5_000, LimitationMode.BOTH, 0.5, 0.3));
		assertEquals(4_000, PowerLimitCalculator.calculateTargetPower(4_000, LimitationMode.NONE, 0.5, 0.3));
		assertEquals(4_000, PowerLimitCalculator.calculateTargetPower(4_000, LimitationMode.UNDEFINED, 0.5, 0.3));
	}

	@Test
	public void testControllerScenarios() throws Exception {
		new ControllerTest(new ControllerEssPowerLimiterImpl()) //
				.addReference("componentManager", new DummyComponentManager()) //
				.addComponent(new DummyManagedSymmetricEss("ess0")) //
				.addComponent(new DummyInputOutput("io0")) //
				.activate(MyConfig.create() //
						.setId("ctrl0") //
						.setEssId("ess0") //
						.setInputChannelAddressDi1("io0/InputOutput0") //
						.setInputChannelAddressDi2("io0/InputOutput1") //
						.setDi1Factor(0.5) //
						.setDi2Factor(0.3) //
						.build()) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, 4_000) //
						.input("io0", INPUT_OUTPUT0, false) //
						.input("io0", INPUT_OUTPUT1, false) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, 4_000) //
						.output(TARGET_ACTIVE_POWER, 4_000)) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, -10_000) //
						.input("io0", INPUT_OUTPUT0, true) //
						.input("io0", INPUT_OUTPUT1, false) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, -5_000) //
						.output(TARGET_ACTIVE_POWER, -5_000)) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, -8_000) //
						.input("io0", INPUT_OUTPUT0, false) //
						.input("io0", INPUT_OUTPUT1, true) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, -2_400) //
						.output(TARGET_ACTIVE_POWER, -2_400)) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, 5_000) //
						.input("io0", INPUT_OUTPUT0, true) //
						.input("io0", INPUT_OUTPUT1, true) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, 0) //
						.output(TARGET_ACTIVE_POWER, 0)) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, 12_000) //
						.input("io0", INPUT_OUTPUT0, null) //
						.input("io0", INPUT_OUTPUT1, false) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, null) //
						.output(TARGET_ACTIVE_POWER, null)) //
				.deactivate();
	}

	@Test
	public void testUnavailableEssFailsSafely() throws Exception {
		new ControllerTest(new ControllerEssPowerLimiterImpl()) //
				.addReference("componentManager", new DummyComponentManager()) //
				.addComponent(new DummyInputOutput("io0")) //
				.activate(MyConfig.create() //
						.setId("ctrl0") //
						.setEssId("essDoesNotExist") //
						.setInputChannelAddressDi1("io0/InputOutput0") //
						.setInputChannelAddressDi2("io0/InputOutput1") //
						.build()) //
				.next(new TestCase() //
						.input("io0", INPUT_OUTPUT0, true) //
						.input("io0", INPUT_OUTPUT1, false) //
						.output(TARGET_ACTIVE_POWER, null)) //
				.deactivate();
	}

	@Test
	public void testInvalidChannelAddressFailsSafely() throws Exception {
		new ControllerTest(new ControllerEssPowerLimiterImpl()) //
				.addReference("componentManager", new DummyComponentManager()) //
				.addComponent(new DummyManagedSymmetricEss("ess0")) //
				.addComponent(new DummyInputOutput("io0")) //
				.activate(MyConfig.create() //
						.setId("ctrl0") //
						.setEssId("ess0") //
						.setInputChannelAddressDi1("invalid-channel-address") //
						.setInputChannelAddressDi2("io0/InputOutput1") //
						.build()) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, 8_000) //
						.input("io0", INPUT_OUTPUT1, true) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, null) //
						.output(TARGET_ACTIVE_POWER, null)) //
				.deactivate();
	}

	@Test
	public void testUnavailableDigitalInputChannelFailsSafely() throws Exception {
		new ControllerTest(new ControllerEssPowerLimiterImpl()) //
				.addReference("componentManager", new DummyComponentManager()) //
				.addComponent(new DummyManagedSymmetricEss("ess0")) //
				.addComponent(new DummyInputOutput("io0")) //
				.activate(MyConfig.create() //
						.setId("ctrl0") //
						.setEssId("ess0") //
						.setInputChannelAddressDi1("missingIo/InputOutput0") //
						.setInputChannelAddressDi2("io0/InputOutput1") //
						.build()) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, 8_000) //
						.input("io0", INPUT_OUTPUT1, true) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, null) //
						.output(TARGET_ACTIVE_POWER, null)) //
				.deactivate();
	}

	@Test
	public void testUndefinedEssActivePowerFailsSafely() throws Exception {
		new ControllerTest(new ControllerEssPowerLimiterImpl()) //
				.addReference("componentManager", new DummyComponentManager()) //
				.addComponent(new DummyManagedSymmetricEss("ess0")) //
				.addComponent(new DummyInputOutput("io0")) //
				.activate(MyConfig.create() //
						.setId("ctrl0") //
						.setEssId("ess0") //
						.setInputChannelAddressDi1("io0/InputOutput0") //
						.setInputChannelAddressDi2("io0/InputOutput1") //
						.build()) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, null) //
						.input("io0", INPUT_OUTPUT0, true) //
						.input("io0", INPUT_OUTPUT1, false) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, null) //
						.output(TARGET_ACTIVE_POWER, null)) //
				.deactivate();
	}

	@Test
	public void testInvalidFactorsAreClamped() throws Exception {
		new ControllerTest(new ControllerEssPowerLimiterImpl()) //
				.addReference("componentManager", new DummyComponentManager()) //
				.addComponent(new DummyManagedSymmetricEss("ess0")) //
				.addComponent(new DummyInputOutput("io0")) //
				.activate(MyConfig.create() //
						.setId("ctrl0") //
						.setEssId("ess0") //
						.setInputChannelAddressDi1("io0/InputOutput0") //
						.setInputChannelAddressDi2("io0/InputOutput1") //
						.setDi1Factor(2.0) // clamped to 1.0
						.setDi2Factor(-0.1) // clamped to 0.0
						.build()) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, 8_000) //
						.input("io0", INPUT_OUTPUT0, true) //
						.input("io0", INPUT_OUTPUT1, false) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, 8_000) //
						.output(TARGET_ACTIVE_POWER, 8_000)) //
				.next(new TestCase() //
						.input("ess0", ACTIVE_POWER, 8_000) //
						.input("io0", INPUT_OUTPUT0, false) //
						.input("io0", INPUT_OUTPUT1, true) //
						.output("ess0", SET_ACTIVE_POWER_EQUALS, 0) //
						.output(TARGET_ACTIVE_POWER, 0)) //
				.deactivate();
	}
}
