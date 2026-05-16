package io.openems.edge.controller.ess.powerlimiter;

import org.junit.Test;

import io.openems.edge.common.test.AbstractComponentTest.TestCase;
import io.openems.edge.controller.test.ControllerTest;

public class ControllerEssPowerLimiterImplTest {

	@Test
	public void test() throws Exception {
		new ControllerTest(new ControllerEssPowerLimiterImpl()) //
				.activate(MyConfig.create() //
						.setId("ctrl0") //
						.build()) //
				.next(new TestCase()) //
				.deactivate();
	}

}
