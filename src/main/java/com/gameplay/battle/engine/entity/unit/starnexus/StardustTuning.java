package com.gameplay.battle.engine.entity.unit.starnexus;

public class StardustTuning {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int STARDUST_PER_NOVA = 7;
	public static final int NOVA_PER_CONSTELLATION = 7;
	public static final int PHASES = 3;
	private static final int[] PHASE_COST = {1, 3, 7};
	private static final String[] PHASE_LABEL = {"Nova", "Asterism", "Constellation"};
	public static final int MAX_STARDUST = STARDUST_PER_NOVA * NOVA_PER_CONSTELLATION;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private int stardust;
	private boolean chargeLocked;
	private boolean useLocked;

	/*------------------------------------------------------------------------------------------------------------------
	.	Accessors																										*/

	public int getStardust() {
		return stardust;
	}

	public int getNova() {
		return stardust / STARDUST_PER_NOVA;
	}

	public int getConstellation() {
		return stardust / MAX_STARDUST;
	}

	public boolean isFull() {
		return stardust >= MAX_STARDUST;
	}

	public boolean isChargeLocked() {
		return chargeLocked;
	}

	public void setChargeLocked(boolean chargeLocked) {
		this.chargeLocked = chargeLocked;
	}

	public boolean isUseLocked() {
		return useLocked;
	}

	public void setUseLocked(boolean useLocked) {
		this.useLocked = useLocked;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Charging																										*/

	public int addStardust(int amount) {
		if (amount <= 0) {
			return 0;
		}
		int added = Math.min(amount, MAX_STARDUST - stardust);
		stardust += added;
		return added;
	}

	public static int costOf(int phase) {
		return (phase >= 1 && phase <= PHASES) ? PHASE_COST[phase - 1] : 0;
	}

	public static String labelOf(int phase) {
		return (phase >= 1 && phase <= PHASES) ? PHASE_LABEL[phase - 1] : "";
	}

	public boolean canUse(int phase) {
		return phase >= 1 && phase <= PHASES && getNova() >= costOf(phase);
	}

	public boolean consume(int phase) {
		if (!canUse(phase)) {
			return false;
		}
		stardust -= costOf(phase) * STARDUST_PER_NOVA;
		return true;
	}
}