package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;

//	Nền cho hiệu ứng riêng của từng chiêu: chỉ cần khai thời gian bay / chạm và vẽ pha chạm (và pha bay nếu muốn khác mặc định)
public abstract class ImpactEffect extends ArchetypeEffect {

	private final long flightMs;
	private final long impactMs;

	protected ImpactEffect(EffectPalette palette, long flightMs, long impactMs) {
		super(palette);
		this.flightMs = flightMs;
		this.impactMs = impactMs;
	}

	@Override
	protected long flightMs() {
		return flightMs;
	}

	@Override
	protected long impactMs() {
		return impactMs;
	}

	//	Tiến độ pha chạm 0..1
	protected double progress(long t) {
		return Fx.clamp(t / (double) impactMs);
	}

	//	Tiến độ pha bay 0..1
	protected double flight(long t) {
		return Fx.clamp(t / (double) flightMs);
	}

	//	Mặc định: quầng sáng tụ dần trên mục tiêu (đòn gần chỉ có khoảnh khắc báo trước)
	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double p = flight(t);
		Fx.glow(g, target.getX(), target.getY(), 16 * scene.scale() * p, palette.core(), palette.mid(), 0.45 * p);
	}

	//	Đòn gần không cần quầng nạp ở miệng
	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
	}
}
