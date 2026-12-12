package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #162
public class SuperFangEffect extends ImpactEffect {

	public SuperFangEffect() {
		super(EffectPalette.NORMAL, 150, 900);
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
		double e = Fx.ease(Math.min(1, p / 0.2));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double top = y - 90 * s * (1 - e);
		if (p < 0.55) {
			Path2D.Double fang = new Path2D.Double();
			fang.moveTo(x - 16 * s, top - 40 * s);
			fang.lineTo(x + 16 * s, top - 40 * s);
			fang.lineTo(x, top + 18 * s);
			fang.closePath();
			g.setColor(Fx.alpha(palette.core(), 0.95));
			g.fill(fang);
			g.setStroke(new BasicStroke((float) (2.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 1));
			g.draw(fang);
		}
		if (p > 0.17) {
			double q = (p - 0.17) / 0.83;
			Fx.star(g, x, y, 40 * s * (0.5 + 0.7 * Fx.ease(q)), 8, palette.bright(), palette.mid(), a);
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - q)));
			Random rnd = new Random(162);
			for (int i = 0; i < 7; i++) {
				double ang = Math.PI * (0.1 + 0.8 * rnd.nextDouble());
				double l = (14 + rnd.nextDouble() * 40) * s * Fx.ease(Math.min(1, q * 2));
				g.draw(new Line2D.Double(x, y + 4 * s, x + Math.cos(ang) * l * (rnd.nextBoolean() ? 1 : -1), y + 4 * s + Math.sin(ang) * l * 0.5));
			}
			Fx.ring(g, x, y + 6 * s, 56 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.4);
		}
	}

}
