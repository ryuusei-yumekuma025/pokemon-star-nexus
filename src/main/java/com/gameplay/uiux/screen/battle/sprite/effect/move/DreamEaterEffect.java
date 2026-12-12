package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #138
public class DreamEaterEffect extends ImpactEffect {

	public DreamEaterEffect() {
		super(EffectPalette.PINK, 250, 1200);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.6);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Point2D o = scene.origin();
		Fx.glow(g, x, y, 40 * s, palette.mid(), palette.mid(), 0.35 * a);
		double mx = x;
		double my = y - 34 * s;
		g.setColor(Fx.alpha(palette.core(), 0.9 * a));
		g.fill(new Ellipse2D.Double(mx - 10 * s, my - 10 * s, 20 * s, 20 * s));
		g.setColor(Fx.alpha(palette.mid(), 0.95 * a));
		g.fill(new Ellipse2D.Double(mx - 5 * s, my - 11 * s, 18 * s, 20 * s));
		Random rnd = new Random(138);
		for (int i = 0; i < 9; i++) {
			double q = Fx.clamp((p - 0.12 - rnd.nextDouble() * 0.35) / 0.55);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D from = new Point2D.Double(x + (rnd.nextDouble() - 0.5) * 24 * s, y + (rnd.nextDouble() - 0.5) * 20 * s);
			Point2D pt = Fx.arcPoint(from, o, Fx.ease(q), 0.3);
			Fx.glow(g, pt.getX(), pt.getY(), (7 - 3 * q) * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
		Fx.star(g, x + 26 * s, y - 20 * s, 6 * s, 4, palette.core(), palette.bright(), a);
	}

}
