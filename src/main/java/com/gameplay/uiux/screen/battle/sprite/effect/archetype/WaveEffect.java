package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Point2D;

//	Sóng lan toả (âm thanh, tinh thần, sét tê liệt): các cung sóng bay về phía mục tiêu rồi toả vòng ở đó
public class WaveEffect extends ArchetypeEffect {

	private static final long FLIGHT_MS = 360;
	private static final long IMPACT_MS = 420;
	private static final double LAG = 0.2;										//	Mỗi cung sóng trễ bấy nhiêu phần so với cung trước

	private final int rings;
	private final double size;

	public WaveEffect(EffectPalette palette, int rings, double size) {
		super(palette);
		this.rings = Math.max(1, rings);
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
		double s = scene.scale();
		Point2D o = scene.origin();
		double ang = Math.atan2(target.getY() - o.getY(), target.getX() - o.getX());
		AffineTransform old = g.getTransform();
		for (int k = 0; k < rings; k++) {
			double p = (t / (double) FLIGHT_MS - k * LAG) / (1 - (rings - 1) * LAG);
			if (p <= 0 || p >= 1) {
				continue;
			}
			Point2D pos = Fx.lerp(o, target, p);
			double r = (9 + 15 * p) * s * size;
			double a = Math.sin(Math.PI * p);
			g.setTransform(old);
			g.translate(pos.getX(), pos.getY());
			g.rotate(ang);
			g.setStroke(new BasicStroke((float) (4.5 * s * (1 - 0.4 * p)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.5 * a));
			g.draw(new Arc2D.Double(-r, -r, 2 * r, 2 * r, -55, 110, Arc2D.OPEN));
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), a));
			g.draw(new Arc2D.Double(-r, -r, 2 * r, 2 * r, -55, 110, Arc2D.OPEN));
		}
		g.setTransform(old);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = Fx.clamp(t / (double) IMPACT_MS);
		double x = target.getX();
		double y = target.getY();
		for (int k = 0; k < 2; k++) {
			double q = Fx.clamp(p * 1.4 - k * 0.3);
			Fx.ring(g, x, y, 42 * s * size * Fx.ease(q), 4 * s * (1 - q) + 0.8, k == 0 ? palette.bright() : palette.core(), 0.9 * (1 - q), 0.5);
		}
		Fx.glow(g, x, y, 26 * s * size, palette.core(), palette.mid(), 0.55 * (1 - p));
	}
}
