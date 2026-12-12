package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #198
public class BoneRushEffect extends ImpactEffect {

	public BoneRushEffect() {
		super(EffectPalette.GROUND, 700, 800);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(f * 1.4 - k * 0.12);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x + (k - 1.5) * 12 * s, y + (k % 2 == 0 ? -8 : 8) * s), Fx.ease(q), 0.22 * (k % 2 == 0 ? 1 : -1));
			AffineTransform old = g.getTransform();
			g.translate(pt.getX(), pt.getY());
			g.rotate(q * 12 + k);
			g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), 1));
			g.draw(new Line2D.Double(-11 * s, 0, 11 * s, 0));
			for (int end = -1; end <= 1; end += 2) {
				for (int j = -1; j <= 1; j += 2) {
					g.fill(new Ellipse2D.Double(end * 12 * s - 3.4 * s, j * 2.6 * s - 3.4 * s, 6.8 * s, 6.8 * s));
				}
			}
			g.setTransform(old);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp((p - k * 0.14) / 0.22);
			if (q <= 0 || q >= 1.6) {
				continue;
			}
			double fa = 1 - Fx.clamp((q - 0.5) / 1.1);
			double hx = x + (k - 1.5) * 12 * s;
			double hy = y + (k % 2 == 0 ? -8 : 8) * s;
			Fx.star(g, hx, hy, 15 * s * (0.4 + Math.min(1, q)), 8, palette.bright(), palette.mid(), 0.9 * fa);
			Fx.ring(g, hx, hy, 24 * s * Fx.ease(Math.min(1, q)), 2.4 * s * (1 - Math.min(1, q)) + 0.8, palette.core(), 0.8 * fa, 0.8);
			Fx.sparks(g, hx, hy, 5, 198 + k, Fx.clamp(q), 16 * s, 8 * s, 1.8 * s, palette.core());
		}
		Fx.glow(g, x, y, 36 * s, palette.core(), palette.mid(), 0.3 * (1 - p));
	}

}
