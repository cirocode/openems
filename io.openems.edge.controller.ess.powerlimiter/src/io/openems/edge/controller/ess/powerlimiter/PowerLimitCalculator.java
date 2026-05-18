package io.openems.edge.controller.ess.powerlimiter;

final class PowerLimitCalculator {
	
    static int calculateTargetPower(int activePower, LimitationMode mode, double di1Factor, double di2Factor) {
        return switch (mode) {
        case NONE -> activePower;
        case DI1 -> applyFactor(activePower, di1Factor);
        case DI2 -> applyFactor(activePower, di2Factor);
        case BOTH -> 0;
        case UNDEFINED -> activePower; // defensive fallback: do not apply limitation
        };
    }

    private static int applyFactor(int activePower, double factor) {
        return Math.toIntExact(Math.round(activePower * factor));
    }

}
