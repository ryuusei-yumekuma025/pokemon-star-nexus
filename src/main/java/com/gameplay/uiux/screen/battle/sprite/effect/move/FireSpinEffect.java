package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #83
public class FireSpinEffect extends ImpactEffect {

	public FireSpinEffect() {
		super(EffectPalette.FIRE, 300, 1500);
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
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y + 10 * s), Fx.ease(f));
		for (int i = 0; i < 6; i++) {
			double ang = f * 20 + i * Math.PI / 3;
			Fx.glow(g, pt.getX() + Math.cos(ang) * 10 * s, pt.getY() + Math.sin(ang) * 6 * s, 7 * s, palette.core(), palette.mid(), 0.85);
		}
		Fx.glow(g, pt.getX(), pt.getY(), 16 * s, palette.core(), palette.mid(), 0.5);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.03));
		double grow = Fx.ease(Math.min(1, p * 2));
		Fx.glow(g, x, y, 60 * s, palette.core(), palette.mid(), 0.4 * a);
		for (int layer = 0; layer < 7; layer++) {
			double q = layer / 6.0;
			double ly = y + 22 * s - q * 62 * s * grow;
			double r = (14 + 22 * q) * s * grow;
			double sp = p * 14 + layer * 0.8;
			for (int k = 0; k < 4; k++) {
				double ang = sp + k * Math.PI / 2;
				double px = x + Math.cos(ang) * r;
				double py = ly + Math.sin(ang) * r * 0.32;
				double vis = Math.sin(ang) > -0.3 ? 1 : 0.55;
				double fh = (10 + 6 * Math.sin(p * 20 + k + layer)) * s;
				Path2D.Double fl = new Path2D.Double();
				fl.moveTo(px - 5 * s, py + 3 * s);
				fl.quadTo(px - 5 * s, py - fh * 0.5, px, py - fh);
				fl.quadTo(px + 5 * s, py - fh * 0.5, px + 5 * s, py + 3 * s);
				fl.closePath();
				g.setColor(Fx.alpha(palette.mid(), 0.85 * a * vis));
				g.fill(fl);
				g.setColor(Fx.alpha(palette.bright(), 0.9 * a * vis));
				g.fill(new Ellipse2D.Double(px - 2.6 * s, py - fh * 0.5, 5.2 * s, fh * 0.5));
			}
		}
		Fx.ring(g, x, y + 22 * s, 36 * s * grow, 3 * s, palette.bright(), 0.6 * a, 0.3);
	}

}
