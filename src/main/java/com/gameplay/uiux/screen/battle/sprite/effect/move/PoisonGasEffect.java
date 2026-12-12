package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #139
public class PoisonGasEffect extends ImpactEffect {

	public PoisonGasEffect() {
		super(EffectPalette.POISON, 300, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Fx.glow(g, o.getX() + (x - o.getX()) * f, o.getY() + (y - o.getY()) * f, 14 * s * (0.4 + f), palette.bright(), palette.mid(), 0.55);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Random rnd = new Random(139);
		for (int i = 0; i < 11; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double dist = (6 + rnd.nextDouble() * 34) * s * Fx.ease(Math.min(1, p * 1.6));
			double r = (14 + rnd.nextDouble() * 13) * s;
			Fx.glow(g, x + Math.cos(ang) * dist, y + Math.sin(ang) * dist * 0.65 - 14 * s * p, r, palette.bright(), palette.mid(), 0.5 * a);
		}
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 50 * s;
			double by = y + 10 * s - 46 * s * q;
			double r = (3 + rnd.nextDouble() * 4) * s;
			g.setStroke(new BasicStroke((float) (1.4 * s)));
			g.setColor(Fx.alpha(palette.core(), Math.sin(Math.PI * q)));
			g.draw(new Ellipse2D.Double(bx - r, by - r, r * 2, r * 2));
		}
		double sk = Fx.clamp((p - 0.15) / 0.5);
		if (sk > 0) {
			double ka = Math.sin(Math.PI * Math.min(1, sk)) * 0.7;
			g.setColor(Fx.alpha(palette.core(), ka));
			g.fill(new Ellipse2D.Double(x - 9 * s, y - 24 * s, 18 * s, 16 * s));
			g.setColor(Fx.alpha(palette.mid(), ka));
			g.fill(new Ellipse2D.Double(x - 5 * s, y - 20 * s, 4 * s, 5 * s));
			g.fill(new Ellipse2D.Double(x + 1 * s, y - 20 * s, 4 * s, 5 * s));
		}
	}

}
