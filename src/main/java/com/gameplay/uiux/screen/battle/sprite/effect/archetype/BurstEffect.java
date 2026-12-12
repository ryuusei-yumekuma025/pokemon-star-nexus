package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.Point2D;

//	Vụ nổ tại chỗ người dùng (Self-Destruct, Explosion, Flash): loé trắng, vòng xung kích, tia toả ra, khói tan dần
public class BurstEffect extends ArchetypeEffect {

	private static final long FLIGHT_MS = 120;
	private static final long IMPACT_MS = 900;

	private final int rays;
	private final double size;

	public BurstEffect(EffectPalette palette, int rays, double size) {
		super(palette);
		this.rays = Math.max(0, rays);
		this.size = size;
	}

	@Override
	protected long flightMs() {
		return FLIGHT_MS;
	}

	@Override
	protected long impactMs() {
		return IMPACT_MS;
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
	}

	//	Nạp: quầng nén dần vào tâm
	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		double s = scene.scale() * size;
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 30 * s * (1 - 0.5 * p), palette.core(), palette.mid(), 0.3 + 0.6 * p);
	}

	@Override
	protected void render(Graphics2D g, EffectScene scene, long elapsedMs) {
		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, Fx.clamp(elapsedMs / (double) launch));
			return;
		}

		double s = scene.scale() * size;
		double p = Fx.clamp((elapsedMs - launch) / (double) (FLIGHT_MS + IMPACT_MS));
		double e = Fx.ease(Math.min(1, p * 1.6));
		double x = scene.origin().getX();
		double y = scene.origin().getY();

		double flash = Math.max(0, 1 - p * 3.2);
		Fx.glow(g, x, y, 64 * s * (0.4 + e), Color.WHITE, palette.bright(), 0.95 * flash);			//	Loé chớp ban đầu
		Fx.glow(g, x, y, 44 * s * (0.5 + e), palette.core(), palette.mid(), 0.6 * (1 - p));				//	Cầu lửa

		for (int k = 0; k < 3; k++) {																	//	Ba vòng xung kích dẹt, trễ dần
			double q = Fx.clamp(p * 1.7 - k * 0.18);
			Fx.ring(g, x, y + 10 * s, 14 * s + 76 * s * Fx.ease(q), 6 * s * (1 - q) + 0.8, k == 0 ? palette.core() : palette.bright(), 0.9 * (1 - q), 0.45);
		}

		if (rays > 0) {
			Fx.sparks(g, x, y, rays, 71, Fx.clamp(p * 1.3), 50 * s, 32 * s, 3 * s, palette.bright());
			Fx.sparks(g, x, y, rays / 2 + 1, 83, Fx.clamp(p * 1.3), 36 * s, 20 * s, 1.8 * s, palette.core());
		}

		double smoke = Fx.clamp((p - 0.15) / 0.85);														//	Khói bốc lên rồi tan
		for (int i = 0; i < 7; i++) {
			double ang = Math.PI * 2 * i / 7 + 0.4;
			double dist = (22 + 30 * smoke) * s;
			double r = (10 + 9 * smoke) * s;
			Fx.glow(g, x + Math.cos(ang) * dist, y + Math.sin(ang) * dist * 0.6 - 26 * s * smoke, r, palette.mid(), palette.mid(), 0.24 * Math.sin(Math.PI * smoke));
		}
	}
}
