package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #187
public class BellyDrumEffect extends ImpactEffect {

	public BellyDrumEffect() {
		super(EffectPalette.FIGHTING, 200, 1100);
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
		double beat = (p * 5) % 1;
		double hit = Math.exp(-beat * 5);
		Fx.glow(g, ox, oy + 6 * s, (48 + 14 * hit) * s, palette.core(), palette.mid(), (0.35 + 0.35 * hit) * a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(beat * 1.4 - k * 0.2);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.ring(g, ox, oy + 6 * s, 10 * s + 52 * s * Fx.ease(q), 5 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q) * a, 0.9);
		}
		for (int i = 0; i < 12; i++) {
			double ang = Math.PI * 2 * i / 12;
			double l0 = (32 + 4 * hit) * s;
			double l1 = l0 + (10 + 14 * hit) * s;
			Fx.streak(g, ox + Math.cos(ang) * l0, oy + 6 * s + Math.sin(ang) * l0, ox + Math.cos(ang) * l1, oy + 6 * s + Math.sin(ang) * l1, 2.6 * s, palette, 0.8 * a * hit);
		}
		double drumY = oy + 6 * s;
		g.setColor(Fx.alpha(palette.mid(), 0.5 * a));
		g.fill(new Ellipse2D.Double(ox - 20 * s, drumY - 7 * s * (0.8 + 0.4 * hit), 40 * s, 14 * s * (0.8 + 0.4 * hit)));
		g.setStroke(new BasicStroke((float) (2 * s)));
		g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
		g.draw(new Ellipse2D.Double(ox - 20 * s, drumY - 7 * s * (0.8 + 0.4 * hit), 40 * s, 14 * s * (0.8 + 0.4 * hit)));
	}

}
