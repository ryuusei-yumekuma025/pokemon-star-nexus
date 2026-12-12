package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;

//	Đòn đánh gần: hiệu ứng nổ ngay trên mục tiêu (đấm, đá, chém, cắn, đè, đâm, siết). hits > 1 thì đánh liên tiếp
public class StrikeEffect extends ArchetypeEffect {

	public enum Blow {PUNCH, KICK, SLASH, BITE, SLAM, PIERCE, CRUSH}

	private static final long WINDUP_MS = 110;
	private static final long HIT_MS = 400;
	private static final long STAGGER_MS = 150;

	private final Blow kind;
	private final double size;
	private final int hits;

	public StrikeEffect(EffectPalette palette, Blow kind, double size, int hits) {
		super(palette);
		this.kind = kind;
		this.size = size;
		this.hits = Math.max(1, hits);
	}

	@Override
	protected long flightMs() {
		return WINDUP_MS;
	}

	@Override
	protected long impactMs() {
		return HIT_MS + (hits - 1) * STAGGER_MS;
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		//	Đòn gần: không cần quầng nạp ở miệng
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double p = Fx.clamp(t / (double) WINDUP_MS);
		Fx.glow(g, target.getX(), target.getY(), 18 * scene.scale() * size * p, palette.core(), palette.mid(), 0.5 * p);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale() * size;
		for (int h = 0; h < hits; h++) {
			long local = t - h * STAGGER_MS;
			if (local < 0 || local > HIT_MS) {
				continue;
			}
			double p = local / (double) HIT_MS;
			double x = target.getX() + (h == 0 ? 0 : (h % 2 == 0 ? -1 : 1) * 9 * scene.scale());
			double y = target.getY() - (h % 3) * 6 * scene.scale();
			paintHit(g, x, y, s, p, h + index * 7L);
		}
	}

	private void paintHit(Graphics2D g, double x, double y, double s, double p, long seed) {
		double e = Fx.ease(p);
		double fade = 1 - p;
		switch (kind) {
			case PUNCH -> {
				star(g, x, y, 26 * s * (0.55 + 0.65 * e), 8, fade);
				Fx.ring(g, x, y, 34 * s * e, 3 * s * fade + 0.8, palette.bright(), 0.8 * fade, 0.5);
				Fx.sparks(g, x, y, 8, seed + 3, p, 28 * s, 12 * s, 2 * s, palette.core());
			}
			case KICK -> {
				g.setStroke(new BasicStroke((float) (7 * s * fade + 1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(palette.bright(), 0.9 * fade));
				g.draw(new Arc2D.Double(x - 30 * s, y - 30 * s, 60 * s, 60 * s, 40 - 20 * e, 150 * e, Arc2D.OPEN));
				g.setStroke(new BasicStroke((float) (3 * s * fade + 0.5), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(palette.core(), fade));
				g.draw(new Arc2D.Double(x - 30 * s, y - 30 * s, 60 * s, 60 * s, 40 - 20 * e, 150 * e, Arc2D.OPEN));
				star(g, x, y, 18 * s * (0.5 + 0.6 * e), 6, fade);
			}
			case SLASH -> {
				int n = 3;
				for (int k = 0; k < n; k++) {
					double prog = Fx.clamp(p * 2.4 - k * 0.22);
					if (prog <= 0) {
						continue;
					}
					double ox = (k - 1) * 12 * s;
					double x0 = x - 24 * s + ox;
					double y0 = y - 28 * s;
					double x1 = x0 + 48 * s * Fx.ease(prog);
					double y1 = y0 + 56 * s * Fx.ease(prog);
					double a = fade * fade + (prog < 1 ? 0.3 : 0);
					g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
					g.setColor(Fx.alpha(palette.mid(), 0.6 * a));
					g.draw(new Line2D.Double(x0, y0, x1, y1));
					g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
					g.setColor(Fx.alpha(palette.core(), a));
					g.draw(new Line2D.Double(x0, y0, x1, y1));
				}
				Fx.glow(g, x, y, 22 * s, palette.core(), palette.bright(), 0.5 * fade);
			}
			case BITE -> {
				double c = Fx.ease(Math.min(1, p * 2.5));
				double gap = 34 * s * (1 - c);
				for (int dir = -1; dir <= 1; dir += 2) {
					int[] xs = new int[7];
					int[] ys = new int[7];
					double base = y + dir * (gap + 26 * s);
					double tip = y + dir * gap;
					for (int i = 0; i < 7; i++) {
						xs[i] = (int) (x - 24 * s + i * 8 * s);
						ys[i] = (int) ((i % 2 == 0) ? base : tip);
					}
					g.setColor(Fx.alpha(palette.core(), 0.95 * fade + 0.05));
					g.fillPolygon(xs, ys, 7);
					g.setStroke(new BasicStroke((float) (1.8 * s)));
					g.setColor(Fx.alpha(palette.mid(), 0.9 * fade + 0.1));
					g.drawPolygon(xs, ys, 7);
				}
				if (c >= 1) {
					star(g, x, y, 20 * s * (0.5 + e * 0.5), 8, fade);
				}
			}
			case SLAM -> {
				Fx.ring(g, x, y + 10 * s, 46 * s * e, 6 * s * fade + 1, palette.bright(), 0.9 * fade, 0.38);
				Fx.ring(g, x, y + 10 * s, 28 * s * e, 4 * s * fade + 1, palette.core(), 0.9 * fade, 0.38);
				star(g, x, y, 22 * s * (0.5 + 0.7 * e), 8, fade);
				Fx.sparks(g, x, y + 8 * s, 9, seed + 5, p, 32 * s, 14 * s, 2.4 * s, palette.bright());
			}
			case PIERCE -> {
				double prog = Fx.ease(Math.min(1, p * 3.2));
				double x0 = x + 34 * s;
				double y0 = y - 34 * s;
				double x1 = x0 + (x - x0) * prog;
				double y1 = y0 + (y - y0) * prog;
				g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(palette.mid(), 0.7 * (p < 0.5 ? 1 : fade * 2)));
				g.draw(new Line2D.Double(x0, y0, x1, y1));
				g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(palette.core(), p < 0.5 ? 1 : fade * 2));
				g.draw(new Line2D.Double(x0, y0, x1, y1));
				if (p > 0.25) {
					double q = (p - 0.25) / 0.75;
					Fx.ring(g, x, y, 26 * s * Fx.ease(q), 3 * s * (1 - q) + 0.8, palette.bright(), 0.9 * (1 - q), 0.5);
					Fx.sparks(g, x, y, 7, seed + 9, q, 22 * s, 10 * s, 2 * s, palette.core());
				}
			}
			case CRUSH -> {
				double r = 40 * s * (1 - 0.65 * e);
				Fx.ring(g, x, y, r, 7 * s * fade + 1, palette.bright(), 0.9 * fade + 0.1, 0.55);
				Fx.ring(g, x, y, r * 0.7, 3 * s * fade + 1, palette.core(), 0.9 * fade + 0.1, 0.55);
				Fx.glow(g, x, y, 24 * s * e, palette.core(), palette.mid(), 0.6 * fade);
			}
		}
	}

	//	Sao nhọn kiểu "bụp" của truyện tranh
	private void star(Graphics2D g, double x, double y, double r, int points, double a) {
		int n = points * 2;
		int[] xs = new int[n];
		int[] ys = new int[n];
		for (int i = 0; i < n; i++) {
			double ang = Math.PI * 2 * i / n - Math.PI / 2;
			double rad = (i % 2 == 0) ? r : r * 0.45;
			xs[i] = (int) Math.round(x + Math.cos(ang) * rad);
			ys[i] = (int) Math.round(y + Math.sin(ang) * rad * 0.9);
		}
		g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
		g.fillPolygon(xs, ys, n);
		g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), a));
		g.drawPolygon(xs, ys, n);
		Fx.glow(g, x, y, r * 0.7, palette.core(), palette.bright(), 0.9 * a);
	}
}
