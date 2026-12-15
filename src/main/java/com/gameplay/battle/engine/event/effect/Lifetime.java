package com.gameplay.battle.engine.event.effect;

//	Effect sống bao lâu kể từ lúc gắn vào unit. Hết hạn thì tự gỡ khỏi bus
//	BATTLE: tới hết trận.  TURNS n: n lượt của chính chủ effect (đếm ở cuối lượt chủ).  USES n: n lần kích hoạt rồi gỡ
public record Lifetime(Type type, int amount) {

	public enum Type {
		BATTLE,
		TURNS,
		USES
	}

	public static final Lifetime BATTLE = new Lifetime(Type.BATTLE, 0);

	public Lifetime {
		if (type == null) {
			throw new IllegalArgumentException("Lifetime thiếu type");
		}
		if (type != Type.BATTLE && amount < 1) {
			throw new IllegalArgumentException("Lifetime " + type + " cần amount >= 1: " + amount);
		}
	}

	public static Lifetime turns(int amount) {
		return new Lifetime(Type.TURNS, amount);
	}

	public static Lifetime uses(int amount) {
		return new Lifetime(Type.USES, amount);
	}
}
