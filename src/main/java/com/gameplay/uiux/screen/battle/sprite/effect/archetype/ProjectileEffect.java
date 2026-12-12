package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

//	Vật thể bay từ miệng tới mục tiêu (cầu năng lượng, kim, lá, bong bóng, đá); count > 1 thì bắn nhiều viên nối đuôi nhau
public class ProjectileEffect extends ArchetypeEffect {

	public enum Shape {ORB, NEEDLE, LEAF, BUBBLE, ROCK}

	private static final long FLIGHT_MS = 420;
	private static final long IMPACT_MS = 420;
	private static final long STAGGER_MS = 55;									//	Khoảng cách giữa các viên
	private static final double ARC = 30;										//	Độ vồng đường bay (scale 1)
	private static final int TRAIL = 8;

	private final Shape kind;
	private final double size;
	private final int count;

	public ProjectileEffect(EffectPalette palette, Shape kind, double size, int count) {
		super(palette);
		this.kind = kind;
		this.size = size;
		this.count = Math.max(1, count);
	}

	@Override
	protected long flightMs() {
		return FLIGHT_MS;
	}

	@Override
	protected long impactMs() {
		return IMPACT_MS;
	}

	private Point2D position(EffectScene scene, Point2D target, int k, double p) {
		double s = scene.scale();
		Point2D base = Fx.lerp(scene.origin(), target, p);
		double lateral = (k - (count - 1) / 2.0) * 9 * s * Math.sin(Math.PI * p);
		return new Point2D.Double(base.getX() + lateral, base.getY() - Math.sin(Math.PI * p) * ARC * s);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		long span = FLIGHT_MS - (count - 1) * STAGGER_MS;
		for (int k = 0; k < count; k++) {
			double p = (t - k * STAGGER_MS) / (double) span;
			if (p <= 0 || p >= 1) {
				continue;
			}
			for (int j = TRAIL; j >= 1; j--) {
				double q = p - j * 0.028;
				if (q > 0) {
					Point2D pos = position(scene, target, k, q);
					double a = 0.5 * (1 - j / (double) (TRAIL + 1));
					Fx.glow(g, pos.getX(), pos.getY(), 7 * s * size * (1 - j / (double) (TRAIL + 2)), palette.bright(), palette.mid(), a);
				}
			}
			Point2D now = position(scene, target, k, p);
			Point2D ahead = position(scene, target, k, Math.min(1, p + 0.02));
			double ang = Math.atan2(ahead.getY() - now.getY(), ahead.getX() - now.getX());
			drawHead(g, now.getX(), now.getY(), ang, s * size, t * 0.02 + k);
		}
	}

	private void drawHead(Graphics2D g, double x, double y, double ang, double u, double spin) {
		AffineTransform old = g.getTransform();
		switch (kind) {
			case ORB -> {
				Fx.glow(g, x, y, 17 * u, palette.bright(), palette.mid(), 0.9);
				Fx.glow(g, x, y, 8 * u, palette.core(), palette.bright(), 1);
			}
			case NEEDLE -> {
				g.translate(x, y);
				g.rotate(ang);
				g.setStroke(new BasicStroke((float) (4 * u), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(palette.mid());
				g.drawLine((int) (-9 * u), 0, (int) (9 * u), 0);
				g.setStroke(new BasicStroke((float) (2 * u), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(palette.core());
				g.drawLine((int) (-8 * u), 0, (int) (10 * u), 0);
			}
			case LEAF -> {
				g.translate(x, y);
				g.rotate(ang + spin);
				g.setColor(palette.mid());
				g.fill(new Ellipse2D.Double(-9 * u, -4.5 * u, 18 * u, 9 * u));
				g.setStroke(new BasicStroke((float) (1.4 * u)));
				g.setColor(palette.core());
				g.drawLine((int) (-8 * u), 0, (int) (8 * u), 0);
			}
			case BUBBLE -> {
				double r = 9 * u;
				g.setColor(Fx.alpha(palette.bright(), 0.28));
				g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
				g.setStroke(new BasicStroke((float) (1.8 * u)));
				g.setColor(Fx.alpha(palette.core(), 0.95));
				g.draw(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
				g.setColor(Fx.alpha(Color.WHITE, 0.9));
				g.fill(new Ellipse2D.Double(x - r * 0.5, y - r * 0.6, r * 0.45, r * 0.3));
			}
			case ROCK -> {
				g.translate(x, y);
				g.rotate(spin * 1.5);
				int[] xs = {(int) (-9 * u), (int) (-2 * u), (int) (9 * u), (int) (7 * u), (int) (-4 * u)};
				int[] ys = {(int) (-3 * u), (int) (-9 * u), (int) (-4 * u), (int) (8 * u), (int) (7 * u)};
				g.setColor(palette.mid());
				g.fillPolygon(xs, ys, 5);
				g.setStroke(new BasicStroke((float) (1.6 * u)));
				g.setColor(palette.bright());
				g.drawPolygon(xs, ys, 5);
			}
		}
		g.setTransform(old);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = Fx.clamp(t / (double) IMPACT_MS);
		double e = Fx.ease(p);
		double x = target.getX();
		double y = target.getY();
		Fx.glow(g, x, y, 34 * s * size * (0.5 + 0.7 * e), palette.core(), palette.bright(), 0.9 * (1 - p));
		Fx.ring(g, x, y, 40 * s * size * e, 4 * s * (1 - p) + 1, palette.bright(), 0.9 * (1 - p), 0.45);
		Fx.sparks(g, x, y, 10, 17 + index, p, 30 * s * size, 12 * s, 2.2 * s, palette.core());
	}
}
