package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #69
public class SeismicTossEffect extends ImpactEffect {

	public SeismicTossEffect() {
		super(EffectPalette.FIGHTING, 150, 1200);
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
		double up = Fx.ease(Math.min(1, p / 0.4));
		double down = Fx.ease(Fx.clamp((p - 0.45) / 0.15));
		double a = 1 - Fx.clamp((p - 0.7) / 0.3);
		if (p < 0.6) {
			double ty = y - 80 * s * up + 80 * s * down;
			for (int k = 0; k < 4; k++) {
				double ang = (p * 8 + k * Math.PI / 2);
				double rr = 22 * s;
				Fx.streak(g, x + Math.cos(ang) * rr, ty + Math.sin(ang) * rr * 0.5, x + Math.cos(ang + 0.7) * rr, ty + Math.sin(ang + 0.7) * rr * 0.5, 3 * s, palette, 0.8);
			}
			Fx.glow(g, x, ty, 24 * s, palette.core(), palette.mid(), 0.5);
		}
		if (p > 0.55) {
			double q = (p - 0.55) / 0.45;
			Fx.star(g, x, y + 8 * s, 46 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, q * 2))), 12, palette.bright(), palette.mid(), a);
			for (int k = 0; k < 3; k++) {
				double r = Fx.clamp(q * 1.6 - k * 0.14);
				Fx.ring(g, x, y + 14 * s, 14 * s + 70 * s * Fx.ease(r), 6 * s * (1 - r) + 1, palette.bright(), 0.9 * (1 - r), 0.35);
			}
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), 0.9 * a));
			Random rnd = new Random(69);
			for (int i = 0; i < 6; i++) {
				double ang = Math.PI * (0.05 + 0.9 * rnd.nextDouble());
				double l = (20 + rnd.nextDouble() * 36) * s * Fx.ease(Math.min(1, q * 2));
				g.draw(new Line2D.Double(x, y + 14 * s, x + Math.cos(ang) * l * (rnd.nextBoolean() ? 1 : -1), y + 14 * s + Math.sin(ang) * l * 0.35));
			}
		}
	}

}
