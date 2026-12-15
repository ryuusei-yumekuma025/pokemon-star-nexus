package com.gameplay.battle.engine.event.effect.condition.type;

//	Khoảng số đếm [min, max]. "Ít nhất N" = atLeast(N); "đúng N" = exactly(N)
public record CountRange(int min, int max) {

	public CountRange {
		if (min < 0 || max < min) {
			throw new IllegalArgumentException("Khoảng không hợp lệ: [" + min + ", " + max + "]");
		}
	}

	public static CountRange atLeast(int min) {
		return new CountRange(min, Integer.MAX_VALUE);
	}

	public static CountRange exactly(int value) {
		return new CountRange(value, value);
	}

	public boolean contains(int value) {
		return value >= min && value <= max;
	}
}
