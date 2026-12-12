package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #145
public class BubbleEffect extends ImpactEffect {

	public BubbleEffect() {
		super(EffectPalette.WATER, 400, 800);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 7; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.09);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y + (k - 3) * 5 * s), Fx.ease(q));
			double r = (5 + (k % 3) * 2) * s;
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(palette.bright(), 0.95));
			g.draw(new Ellipse2D.Double(pt.getX() - r, pt.getY() - r + Math.sin(q * 14 + k) * 4 * s, r * 2, r * 2));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		Random rnd = new Random(145);
		for (int i = 0; i < 8; i++) {
			double q = Fx.clamp(p * 1.8 - rnd.nextDouble() * 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 50 * s;
			double by = y + (rnd.nextDouble() - 0.5) * 36 * s;
			double r = (6 + rnd.nextDouble() * 6) * s;
			if (q < 0.7) {
				g.setStroke(new BasicStroke((float) (1.8 * s)));
				g.setColor(Fx.alpha(palette.bright(), 0.9));
				g.draw(new Ellipse2D.Double(bx - r, by - r, r * 2, r * 2));
				g.setColor(Fx.alpha(palette.core(), 0.5));
				g.fill(new Ellipse2D.Double(bx - r * 0.5, by - r * 0.6, r * 0.5, r * 0.4));
			} else {
				double pq = (q - 0.7) / 0.3;
				Fx.ring(g, bx, by, r * (1 + pq), 1.6 * s, palette.core(), 0.9 * (1 - pq), 1);
				Fx.sparks(g, bx, by, 6, 145 + i, pq, r, 6 * s, 1.2 * s, palette.core());
			}
		}
		Fx.glow(g, x, y, 40 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
