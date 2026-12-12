package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #152
public class CrabhammerEffect extends ImpactEffect {

	public CrabhammerEffect() {
		super(EffectPalette.WATER, 200, 950);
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
		double fall = Fx.ease(Math.min(1, p / 0.25));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double cy = y - 70 * s * (1 - fall);
		if (p < 0.6) {
			double open = 20 * s * (1 - fall) + 4 * s;
			for (int side = -1; side <= 1; side += 2) {
				AffineTransform old = g.getTransform();
				g.translate(x, cy);
				g.rotate(side * (0.5 * (1 - fall)));
				g.setColor(Fx.alpha(palette.mid(), 0.95));
				g.fill(new Arc2D.Double(side * open - 18 * s + side * 10 * s, -26 * s, 36 * s, 52 * s, side < 0 ? 270 : 90, 180, Arc2D.CHORD));
				g.setStroke(new BasicStroke((float) (2.4 * s)));
				g.setColor(Fx.alpha(palette.bright(), 1));
				g.draw(new Arc2D.Double(side * open - 18 * s + side * 10 * s, -26 * s, 36 * s, 52 * s, side < 0 ? 270 : 90, 180, Arc2D.CHORD));
				g.setTransform(old);
			}
		}
		if (p > 0.22) {
			double q = (p - 0.22) / 0.78;
			Fx.star(g, x, y, 34 * s * (0.5 + 0.6 * Fx.ease(q)), 10, palette.bright(), palette.mid(), a);
			Fx.ring(g, x, y + 6 * s, 20 * s + 56 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.4);
			Random rnd = new Random(152);
			for (int i = 0; i < 10; i++) {
				double ang = Math.PI * (1 + rnd.nextDouble());
				double sp = (16 + rnd.nextDouble() * 34) * s;
				g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - q)));
				g.fill(new Ellipse2D.Double(x + Math.cos(ang) * sp * q - 2.4 * s, y + Math.sin(ang) * sp * q * 1.3 + 22 * s * q * q - 2.4 * s, 4.8 * s, 4.8 * s));
			}
		}
	}

}
