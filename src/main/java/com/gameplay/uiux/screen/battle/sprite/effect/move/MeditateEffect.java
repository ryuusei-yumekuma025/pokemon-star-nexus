package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #96
public class MeditateEffect extends ImpactEffect {

	public MeditateEffect() {
		super(EffectPalette.PSYCHIC, 200, 1400);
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
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		double gy = oy + 22 * s;
		Fx.glow(g, ox, oy, 56 * s, palette.core(), palette.mid(), 0.38 * a);
		for (int i = 0; i < 8; i++) {
			double ang = Math.PI * 2 * i / 8 + p * 1.2;
			double bx = ox + Math.cos(ang) * 38 * s;
			double by = gy + Math.sin(ang) * 11 * s;
			double q = Fx.clamp((p - i * 0.03) / 0.3);
			AffineTransform old = g.getTransform();
			g.translate(bx, by);
			g.rotate(ang + Math.PI / 2);
			g.setColor(Fx.alpha(palette.bright(), 0.85 * a * q));
			g.fill(new Ellipse2D.Double(-3.4 * s, -10 * s * q, 6.8 * s, 13 * s * q));
			g.setColor(Fx.alpha(palette.core(), 0.9 * a * q));
			g.fill(new Ellipse2D.Double(-1.4 * s, -7 * s * q, 2.8 * s, 8 * s * q));
			g.setTransform(old);
		}
		Fx.ring(g, ox, gy, 38 * s, 3 * s, palette.bright(), 0.7 * a, 0.29);
		double halo = Fx.ease(Math.min(1, p * 2));
		g.setStroke(new BasicStroke((float) (2.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.85 * a));
		g.draw(new Ellipse2D.Double(ox - 12 * s * halo, oy - 46 * s - 5 * s * halo, 24 * s * halo, 10 * s * halo));
		Random rnd = new Random(96);
		for (int i = 0; i < 7; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.glow(g, ox + (rnd.nextDouble() - 0.5) * 50 * s, gy - 66 * s * q, 3.6 * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
	}

}
