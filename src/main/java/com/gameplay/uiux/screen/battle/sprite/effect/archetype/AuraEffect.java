package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Hào quang quanh chính người dùng (tăng chỉ số, phòng thủ, biến mất...): hạt bay lên (rise = 1) hoặc rơi xuống (rise = -1) và vòng sóng dưới chân
public class AuraEffect extends ArchetypeEffect {

	private static final long FLIGHT_MS = 200;
	private static final long IMPACT_MS = 700;
	private static final int MOTES = 16;

	private final int rise;
	private final double size;

	public AuraEffect(EffectPalette palette, int rise, double size) {
		super(palette);
		this.rise = rise >= 0 ? 1 : -1;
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

	//	Vẽ quanh người dùng, bỏ qua mục tiêu
	@Override
	protected void render(Graphics2D g, EffectScene scene, long elapsedMs) {
		long launch = scene.launchMs();
		if (elapsedMs < launch) {
			paintCharge(g, scene, Fx.clamp(elapsedMs / (double) launch));
			return;
		}

		double s = scene.scale() * size;
		double p = Fx.clamp((elapsedMs - launch) / (double) (FLIGHT_MS + IMPACT_MS));
		double x = scene.origin().getX();
		double y = scene.origin().getY();
		double fade = Math.sin(Math.PI * Math.min(1, p * 1.15));

		Fx.glow(g, x, y, 46 * s, palette.core(), palette.mid(), 0.5 * fade);
		for (int k = 0; k < 2; k++) {
			double q = Fx.clamp(p * 1.5 - k * 0.3);
			Fx.ring(g, x, y + 22 * s, 38 * s * Fx.ease(q) + 8 * s, 4 * s * (1 - q) + 0.8, palette.bright(), 0.9 * (1 - q), 0.35);
		}

		Random rnd = new Random(11);
		for (int i = 0; i < MOTES; i++) {
			double dx = (rnd.nextDouble() - 0.5) * 56 * s;
			double phase = rnd.nextDouble() * 0.5;
			double q = Fx.clamp((p - phase * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double py = y + (rise > 0 ? 30 * s - 78 * s * q : -48 * s + 78 * s * q);
			double r = (2.4 + rnd.nextDouble() * 2.2) * s;
			double a = Math.sin(Math.PI * q);
			Fx.glow(g, x + dx, py, r * 2.4, palette.core(), palette.bright(), 0.8 * a);
			g.setColor(Fx.alpha(palette.core(), a));
			g.fill(new Ellipse2D.Double(x + dx - r * 0.5, py - r * 0.5, r, r));
		}
	}
}
