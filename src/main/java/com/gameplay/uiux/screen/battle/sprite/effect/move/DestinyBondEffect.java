package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #194
public class DestinyBondEffect extends ImpactEffect {

	public DestinyBondEffect() {
		super(EffectPalette.GHOST, 300, 1300);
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
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double e = Fx.ease(Math.min(1, p * 2.2));
		double dx = x - o.getX();
		double dy = y - o.getY();
		double len = Math.hypot(dx, dy);
		double ang = Math.atan2(dy, dx);
		int links = Math.max(4, (int) (len / (14 * s)));
		for (int i = 0; i < links; i++) {
			double q = (i + 0.5) / links;
			if (q > e) {
				break;
			}
			double lx = o.getX() + dx * q;
			double ly = o.getY() + dy * q + Math.sin(q * 6 + p * 8) * 4 * s;
			AffineTransform old = g.getTransform();
			g.translate(lx, ly);
			g.rotate(ang + (i % 2 == 0 ? 0 : Math.PI / 2));
			g.setStroke(new BasicStroke((float) (3 * s)));
			g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
			g.draw(new Ellipse2D.Double(-8 * s, -4 * s, 16 * s, 8 * s));
			g.setStroke(new BasicStroke((float) (1.2 * s)));
			g.setColor(Fx.alpha(palette.core(), a));
			g.draw(new Ellipse2D.Double(-8 * s, -4 * s, 16 * s, 8 * s));
			g.setTransform(old);
		}
		for (int side = 0; side < 2; side++) {
			Point2D end = side == 0 ? o : new Point2D.Double(x, y);
			Fx.glow(g, end.getX(), end.getY(), 30 * s, palette.core(), palette.mid(), 0.5 * a);
			Fx.ring(g, end.getX(), end.getY(), 22 * s + 6 * s * Math.sin(p * 20), 2.4 * s, palette.bright(), 0.8 * a, 0.9);
		}
		Random rnd = new Random(194);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double t2 = rnd.nextDouble();
			Fx.glow(g, o.getX() + dx * t2, o.getY() + dy * t2 - 30 * s * q, 5 * s, palette.core(), palette.bright(), 0.8 * Math.sin(Math.PI * q));
		}
	}

}
