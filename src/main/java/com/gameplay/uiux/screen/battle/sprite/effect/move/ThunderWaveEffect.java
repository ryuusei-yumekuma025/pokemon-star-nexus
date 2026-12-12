package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #86
public class ThunderWaveEffect extends ImpactEffect {

	public ThunderWaveEffect() {
		super(EffectPalette.ELECTRIC, 450, 1100);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(f * 1.2 - k * 0.12);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			double r = (10 + k * 5) * s;
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * (1 - q * 0.5)));
			Path2D.Double arc = new Path2D.Double();
			for (int i = 0; i <= 8; i++) {
				double ang = -0.9 + 1.8 * i / 8.0;
				double rr = r + ((i % 2 == 0) ? 3 : -3) * s;
				double px = pt.getX() + Math.cos(ang) * rr;
				double py = pt.getY() + Math.sin(ang) * rr;
				if (i == 0) {
					arc.moveTo(px, py);
				} else {
					arc.lineTo(px, py);
				}
			}
			g.draw(arc);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y, 50 * s, palette.mid(), palette.mid(), 0.3 * a);
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(p * 1.5 - k * 0.14);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double r = 10 * s + 50 * s * Fx.ease(q);
			Path2D.Double zig = new Path2D.Double();
			for (int i = 0; i <= 28; i++) {
				double ang = Math.PI * 2 * i / 28;
				double rr = r + ((i % 2 == 0) ? 4 : -4) * s;
				double px = x + Math.cos(ang) * rr;
				double py = y + Math.sin(ang) * rr * 0.75;
				if (i == 0) {
					zig.moveTo(px, py);
				} else {
					zig.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (3 * s * (1 - q) + 1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.95 * (1 - q)));
			g.draw(zig);
		}
		Random rnd = new Random(86);
		for (int i = 0; i < 6; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (8 + rnd.nextDouble() * 24) * s;
			double sx = x + Math.cos(ang) * d;
			double sy = y + Math.sin(ang) * d * 0.8;
			Fx.bolt(g, sx, sy, sx + (rnd.nextDouble() - 0.5) * 20 * s, sy + (rnd.nextDouble() - 0.5) * 16 * s, 860 + i + (long) (p * 20), 3, 1.2 * s, palette, 0.9 * a * (Math.sin(p * 36 + i) > 0 ? 1 : 0.2));
		}
	}

}
