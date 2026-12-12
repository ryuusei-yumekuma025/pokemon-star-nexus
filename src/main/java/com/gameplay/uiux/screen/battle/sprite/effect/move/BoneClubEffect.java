package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #125
public class BoneClubEffect extends ImpactEffect {

	public BoneClubEffect() {
		super(EffectPalette.GROUND, 150, 620);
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
		double e = Fx.ease(Math.min(1, p / 0.3));
		AffineTransform old = g.getTransform();
		g.translate(x + 30 * s * (1 - e), y - 50 * s * (1 - e));
		g.rotate(-0.8 + 1.6 * e);
		double fade = p < 0.5 ? 1 : 1 - (p - 0.5) / 0.3;
		if (fade > 0) {
			g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), fade));
			g.draw(new Line2D.Double(-24 * s, 0, 24 * s, 0));
			for (int end = -1; end <= 1; end += 2) {
				for (int k = -1; k <= 1; k += 2) {
					g.fill(new Ellipse2D.Double(end * 25 * s - 5 * s, k * 4 * s - 5 * s, 10 * s, 10 * s));
				}
			}
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(palette.mid(), fade));
			g.draw(new Line2D.Double(-24 * s, 0, 24 * s, 0));
		}
		g.setTransform(old);
		if (p > 0.26) {
			double q = (p - 0.26) / 0.74;
			Fx.star(g, x, y, 30 * s * (0.5 + 0.6 * Fx.ease(q)), 8, palette.bright(), palette.mid(), 1 - q);
			Fx.ring(g, x, y + 6 * s, 40 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.4);
			Fx.sparks(g, x, y, 8, 125, q, 26 * s, 12 * s, 2 * s, palette.core());
		}
	}

}
