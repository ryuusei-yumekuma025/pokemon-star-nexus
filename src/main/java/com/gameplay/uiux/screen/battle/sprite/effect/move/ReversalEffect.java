package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #179
public class ReversalEffect extends ImpactEffect {

	public ReversalEffect() {
		super(EffectPalette.FIGHTING, 150, 900);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p / 0.25));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double fy = y + 70 * s * (1 - e);
		if (p < 0.5) {
			for (int k = 0; k < 4; k++) {
				double ty = fy + (k + 1) * 14 * s;
				Fx.streak(g, x - 12 * s + k * 8 * s, ty, x - 12 * s + k * 8 * s, ty + 18 * s, 2.4 * s, palette, 0.6 * (1 - k * 0.2));
			}
			Fx.fist(g, x, fy, 1.4 * s, palette, 1 - Math.max(0, (p - 0.3) / 0.2), Math.PI / 2);
			for (int i = 0; i < 3; i++) {
				double ay = y + 40 * s - i * 24 * s * e;
				g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(palette.bright(), 0.7 * (1 - p * 2)));
				g.draw(new Line2D.Double(x + 30 * s, ay, x + 36 * s, ay - 8 * s));
				g.draw(new Line2D.Double(x + 42 * s, ay, x + 36 * s, ay - 8 * s));
			}
		}
		if (p > 0.2) {
			double q = (p - 0.2) / 0.8;
			Fx.star(g, x, y, 40 * s * (0.5 + 0.7 * Fx.ease(q)), 10, palette.bright(), palette.mid(), a);
			Fx.ring(g, x, y, 54 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
			Fx.sparks(g, x, y, 10, 179, q, 34 * s, 16 * s, 2.4 * s, palette.core());
		}
	}

}
