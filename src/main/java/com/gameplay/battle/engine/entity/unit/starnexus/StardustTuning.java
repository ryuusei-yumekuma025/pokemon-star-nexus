package com.gameplay.battle.engine.entity.unit.starnexus;

//	Thanh nạp của Star Nexus move (phase 1 / 2 / 3 tiêu 1 / 3 / 7 nova): 7 stardust = 1 nova, 7 nova = 1 constellation, tối đa 1 constellation (49 stardust)
public class StardustTuning {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int STARDUST_PER_NOVA = 7;
	public static final int NOVA_PER_CONSTELLATION = 7;
	public static final int PHASES = 3;													//	Nova / Asterism / Constellation (khớp phase 1..3 của StarNexusMove)
	private static final int[] PHASE_COST = {1, 3, 7};
	private static final String[] PHASE_LABEL = {"Nova", "Asterism", "Constellation"};
	public static final int MAX_STARDUST = STARDUST_PER_NOVA * NOVA_PER_CONSTELLATION;		//	1 constellation là giới hạn

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private int stardust;
	private boolean chargeLocked;													//	true: không nhận stardust do đồng đội nạp (chỉ tự mình nạp được)
	private boolean useLocked;														//	true: không dùng chung với đồng đội (mình dùng thì không trừ ai, đồng đội dùng thì không trừ mình)

	/*------------------------------------------------------------------------------------------------------------------
	.	Accessors																										*/

	public int getStardust() {
		return stardust;
	}

	//	Số nova đã đủ (stardust lẻ chưa tính)
	public int getNova() {
		return stardust / STARDUST_PER_NOVA;
	}

	//	0 hoặc 1 (đầy thanh)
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

	//	Nạp thêm stardust (tối đa tới MAX_STARDUST); trả về số stardust thực sự nhận được
	public int addStardust(int amount) {
		if (amount <= 0) {
			return 0;
		}
		int added = Math.min(amount, MAX_STARDUST - stardust);
		stardust += added;
		return added;
	}

	//	Số nova mỗi phase tiêu: phase 1 (Nova) = 1, phase 2 (Asterism) = 3, phase 3 (Constellation) = 7; phase lạ trả 0
	public static int costOf(int phase) {
		return (phase >= 1 && phase <= PHASES) ? PHASE_COST[phase - 1] : 0;
	}

	//	Tên phase (hiển thị): 1 Nova, 2 Asterism, 3 Constellation
	public static String labelOf(int phase) {
		return (phase >= 1 && phase <= PHASES) ? PHASE_LABEL[phase - 1] : "";
	}

	public boolean canUse(int phase) {
		return phase >= 1 && phase <= PHASES && getNova() >= costOf(phase);
	}

	//	Tiêu số nova của phase này; false (không đổi gì) nếu không đủ
	public boolean consume(int phase) {
		if (!canUse(phase)) {
			return false;
		}
		stardust -= costOf(phase) * STARDUST_PER_NOVA;
		return true;
	}
}