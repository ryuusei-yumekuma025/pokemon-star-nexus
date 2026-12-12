package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #61
public class BubbleBeamEffect extends ImpactEffect {

	public BubbleBeamEffect() {
		super(EffectPalette.WATER, 500, 900);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double dx = x - o.getX();
		double dy = y - o.getY();
		double len = Math.max(1, Math.hypot(dx, dy));
		Color[] tint = {palette.bright(), EffectPalette.PSYCHIC.bright(), EffectPalette.GRASS.bright()};
		for (int k = 0; k < 14; k++) {
			double q = Fx.clamp(f * 1.35 - k * 0.045);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			double off = Math.sin(q * 10 + k) * 9 * s;
			double r = (3 + 5 * q + (k % 3)) * s;
			double px = pt.getX() - dy / len * off;
			double py = pt.getY() + dx / len * off;
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(tint[k % 3], 0.9));
			g.draw(new Ellipse2D.Double(px - r, py - r, r * 2, r * 2));
			g.setColor(Fx.alpha(Color.WHITE, 0.5));
			g.fill(new Ellipse2D.Double(px - r * 0.5, py - r * 0.6, r * 0.5, r * 0.4));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		Random rnd = new Random(61);
		Color[] tint = {palette.bright(), EffectPalette.PSYCHIC.bright(), EffectPalette.GRASS.bright()};
		for (int i = 0; i < 9; i++) {
			double q = Fx.clamp(p * 1.7 - rnd.nextDouble() * 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 56 * s;
			double by = y + (rnd.nextDouble() - 0.5) * 40 * s;
			double r = (6 + rnd.nextDouble() * 6) * s;
			if (q < 0.65) {
				g.setStroke(new BasicStroke((float) (1.8 * s)));
				g.setColor(Fx.alpha(tint[i % 3], 0.9));
				g.draw(new Ellipse2D.Double(bx - r, by - r, r * 2, r * 2));
				g.setColor(Fx.alpha(Color.WHITE, 0.6));
				g.fill(new Ellipse2D.Double(bx - r * 0.55, by - r * 0.65, r * 0.5, r * 0.4));
			} else {
				double pq = (q - 0.65) / 0.35;
				Fx.ring(g, bx, by, r * (1 + pq * 1.2), 1.8 * s, tint[i % 3], 0.9 * (1 - pq), 1);
				Fx.sparks(g, bx, by, 6, 61 + i, pq, r * 1.5, 7 * s, 1.4 * s, Color.WHITE);
			}
		}
		Fx.glow(g, x, y, 44 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
