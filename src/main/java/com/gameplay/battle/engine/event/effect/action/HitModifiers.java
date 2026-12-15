package com.gameplay.battle.engine.event.effect.action;

//	Hệ số effect áp lên MỘT hit khi sự kiện BEFORE_HIT / BEFORE_DAMAGED được bắn qua EffectManager.fire.
//	Engine đọc damageMultiplier() sau khi bắn rồi nhân vào sát thương. Nhiều effect thì hệ số nhân với nhau
public class HitModifiers {

	private double damageMultiplier = 1.0;

	public double damageMultiplier() {
		return damageMultiplier;
	}

	public void multiplyDamage(double factor) {
		if (factor < 0) {
			throw new IllegalArgumentException("Hệ số sát thương không được âm: " + factor);
		}
		damageMultiplier *= factor;
	}
}
