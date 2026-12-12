package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #121
public class EggBombEffect extends ImpactEffect {

	public EggBombEffect() {
		super(EffectPalette.NORMAL, 420, 900);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y), Fx.ease(f), 0.45);
		AffineTransform old = g.getTransform();
		g.translate(pt.getX(), pt.getY());
		g.rotate(f * 10);
		g.setColor(Fx.alpha(palette.core(), 1));
		g.fill(new Ellipse2D.Double(-6 * s, -8 * s, 12 * s, 16 * s));
		g.setStroke(new BasicStroke((float) (1.4 * s)));
		g.setColor(Fx.alpha(palette.mid(), 1));
		g.draw(new Ellipse2D.Double(-6 * s, -8 * s, 12 * s, 16 * s));
		g.setTransform(old);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 3));
		Fx.glow(g, x, y, 54 * s * e, palette.core(), palette.bright(), 0.8 * Math.max(0, 1 - p * 2));
		Fx.star(g, x, y, 36 * s * e, 10, palette.bright(), palette.mid(), 0.8 * (1 - p));
		Fx.ring(g, x, y, 54 * s * Fx.ease(p), 5 * s * (1 - p) + 1, palette.bright(), 0.9 * (1 - p), 0.55);
		Random rnd = new Random(121);
		for (int i = 0; i < 9; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double sp = (24 + rnd.nextDouble() * 40) * s;
			double px = x + Math.cos(ang) * sp * Fx.ease(p);
			double py = y + Math.sin(ang) * sp * 0.7 * Fx.ease(p) + 40 * s * p * p;
			AffineTransform old = g.getTransform();
			g.translate(px, py);
			g.rotate(p * 8 + i);
			g.setColor(Fx.alpha(palette.core(), 1 - p));
			g.fill(new Arc2D.Double(-5 * s, -4 * s, 10 * s, 8 * s, 0, 180, Arc2D.CHORD));
			g.setTransform(old);
		}
	}

}
