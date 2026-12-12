package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #53
public class FlamethrowerEffect extends ImpactEffect {

	public FlamethrowerEffect() {
		super(EffectPalette.FIRE, 550, 1000);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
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
		double ang = Math.atan2(dy, dx);
		double len = Math.hypot(dx, dy);
		Random rnd = new Random(530);
		for (int i = 0; i < 26; i++) {
			double q = Fx.clamp(f * 1.3 - rnd.nextDouble() * 0.45);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double spread = (rnd.nextDouble() - 0.5) * 40 * s * q;
			double px = o.getX() + Math.cos(ang) * len * q - Math.sin(ang) * spread;
			double py = o.getY() + Math.sin(ang) * len * q + Math.cos(ang) * spread;
			double r = (6 + 12 * q) * s;
			Fx.glow(g, px, py, r, q < 0.5 ? palette.core() : palette.bright(), palette.mid(), 0.7 * (1 - q * 0.4));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 2.5));
		Fx.glow(g, x, y, 70 * s * e, palette.core(), palette.mid(), 0.7 * a);
		Random rnd = new Random(53);
		for (int i = 0; i < 9; i++) {
			double fx = x + (i - 4) * 9 * s;
			double h = (22 + rnd.nextDouble() * 22) * s * e * (0.7 + 0.3 * Math.sin(p * 20 + i));
			Path2D.Double fl = new Path2D.Double();
			fl.moveTo(fx - 7 * s, y + 14 * s);
			fl.quadTo(fx - 8 * s, y + 14 * s - h * 0.6, fx, y + 14 * s - h);
			fl.quadTo(fx + 8 * s, y + 14 * s - h * 0.6, fx + 7 * s, y + 14 * s);
			fl.closePath();
			g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
			g.fill(fl);
			g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
			g.fill(new Ellipse2D.Double(fx - 4 * s, y + 14 * s - h * 0.6, 8 * s, h * 0.6));
		}
		Fx.sparks(g, x, y, 12, 53, p, 44 * s, 26 * s, 2.2 * s, palette.bright());
	}

}
