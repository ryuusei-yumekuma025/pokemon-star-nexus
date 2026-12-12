package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #66
public class SubmissionEffect extends ImpactEffect {

	public SubmissionEffect() {
		super(EffectPalette.FIGHTING, 150, 1000);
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
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double spin = Fx.ease(Math.min(1, p * 1.6)) * 5;
		for (int k = 0; k < 3; k++) {
			double r = (40 - k * 9) * s;
			double st = Math.toDegrees(spin) * (k % 2 == 0 ? 1 : -1) + k * 90;
			g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.6 * a));
			g.draw(new Arc2D.Double(x - r, y - r * 0.8, r * 2, r * 1.6, st, 200, Arc2D.OPEN));
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(new Arc2D.Double(x - r, y - r * 0.8, r * 2, r * 1.6, st, 200, Arc2D.OPEN));
		}
		double slam = Fx.clamp((p - 0.55) / 0.2);
		if (slam > 0) {
			double q = Fx.clamp((p - 0.55) / 0.45);
			Fx.star(g, x, y + 10 * s, 38 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, q * 2))), 10, palette.bright(), palette.mid(), 1 - q);
			Fx.ring(g, x, y + 14 * s, 14 * s + 60 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.35);
			Fx.sparks(g, x, y + 10 * s, 10, 66, q, 36 * s, 14 * s, 2.4 * s, palette.core());
		}
		Fx.glow(g, x, y, 30 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
