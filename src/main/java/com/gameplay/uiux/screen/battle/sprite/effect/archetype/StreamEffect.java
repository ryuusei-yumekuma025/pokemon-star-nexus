package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

//	Luồng hạt phun từ miệng tới mục tiêu (lửa, nước, axit, bụi, bào tử, tơ, gió). soft = hạt mềm to dần như đám khói/bột
public class StreamEffect extends ArchetypeEffect {

	private static final long FLIGHT_MS = 380;
	private static final long IMPACT_MS = 440;
	private static final double SPREAD_START = 0.55;							//	Hạt cuối cùng xuất phát khi đã qua bấy nhiêu phần thời gian bay

	private final int count;
	private final double spread;
	private final double size;
	private final double rise;
	private final boolean soft;

	public StreamEffect(EffectPalette palette, int count, double spread, double size, double rise, boolean soft) {
		super(palette);
		this.count = count;
		this.spread = spread;
		this.size = size;
		this.rise = rise;
		this.soft = soft;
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
		double s = scene.scale();
		Point2D o = scene.origin();
		double dx = target.getX() - o.getX();
		double dy = target.getY() - o.getY();
		double len = Math.max(1, Math.hypot(dx, dy));
		double nx = -dy / len;
		double ny = dx / len;
		Random rnd = new Random(41 + index);

		for (int i = 0; i < count; i++) {
			double delay = SPREAD_START * i / count;
			double lateral = (rnd.nextDouble() - 0.5) * 2 * spread * s;
			double lift = rnd.nextDouble();
			double p = (t / (double) FLIGHT_MS - delay) / (1 - SPREAD_START);
			if (p <= 0 || p >= 1) {
				continue;
			}
			double bell = Math.sin(Math.PI * p);
			Point2D base = Fx.lerp(o, target, Fx.ease(p * 0.8 + 0.2 * p));
			double px = base.getX() + nx * lateral * bell;
			double py = base.getY() + ny * lateral * bell - rise * s * bell * (0.5 + lift);
			double r = (soft ? 9 : 4.5) * s * size * (0.55 + (soft ? 1.1 : 0.7) * p);
			if (soft) {
				Fx.glow(g, px, py, r * 1.6, palette.bright(), palette.mid(), 0.5 * bell);
			} else {
				g.setColor(Fx.alpha(palette.mid(), 0.95 * bell));
				g.fill(new Ellipse2D.Double(px - r, py - r, 2 * r, 2 * r));
				Fx.glow(g, px, py, r * 1.2, palette.core(), palette.bright(), 0.9 * bell);
			}
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = Fx.clamp(t / (double) IMPACT_MS);
		double e = Fx.ease(p);
		double x = target.getX();
		double y = target.getY();
		if (soft) {
			Random rnd = new Random(77 + index);
			for (int i = 0; i < 6; i++) {
				double ang = Math.PI * 2 * i / 6 + rnd.nextDouble();
				double d = 22 * s * size * e * (0.5 + rnd.nextDouble() * 0.6);
				Fx.glow(g, x + Math.cos(ang) * d, y + Math.sin(ang) * d * 0.7, 20 * s * size * (0.6 + 0.5 * e), palette.bright(), palette.mid(), 0.55 * (1 - p));
			}
		} else {
			Fx.glow(g, x, y, 32 * s * size * (0.5 + 0.7 * e), palette.core(), palette.bright(), 0.85 * (1 - p));
			Fx.sparks(g, x, y, 12, 53 + index, p, 28 * s * size, 12 * s, 2.2 * s, palette.core());
		}
		Fx.ring(g, x, y, 34 * s * size * e, 3 * s * (1 - p) + 0.8, palette.bright(), 0.7 * (1 - p), 0.45);
	}
}
