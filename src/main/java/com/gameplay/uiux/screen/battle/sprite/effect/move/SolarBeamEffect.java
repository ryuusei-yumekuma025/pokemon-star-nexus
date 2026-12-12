package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #76
public class SolarBeamEffect extends ImpactEffect {

	public SolarBeamEffect() {
		super(EffectPalette.GOLD, 900, 1400);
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
		double ch = f < 0.55 ? f / 0.55 : 1;
		double shoot = f < 0.55 ? 0 : Fx.ease((f - 0.55) / 0.45);
		double ox = o.getX();
		double oy = o.getY();
		Fx.glow(g, ox, oy, 54 * s * (0.3 + ch), Color.WHITE, palette.bright(), 0.9 * ch);
		Random rnd = new Random(76);
		for (int i = 0; i < 14; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double q = Fx.clamp((ch * 1.4 - rnd.nextDouble() * 0.4));
			double d = 90 * s * (1 - q);
			Fx.glow(g, ox + Math.cos(ang) * d, oy + Math.sin(ang) * d * 0.8, 4 * s, Color.WHITE, palette.bright(), 0.9 * q * (1 - shoot));
		}
		if (shoot > 0) {
			Point2D hd = Fx.lerp(o, new Point2D.Double(x, y), shoot);
			for (int pass = 0; pass < 3; pass++) {
				double w = (pass == 0 ? 30 : pass == 1 ? 18 : 7) * s;
				g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(pass == 0 ? palette.mid() : pass == 1 ? palette.bright() : Color.WHITE, pass == 0 ? 0.45 : 0.92));
				g.draw(new Line2D.Double(ox, oy, hd.getX(), hd.getY()));
			}
			Fx.glow(g, hd.getX(), hd.getY(), 30 * s, Color.WHITE, palette.bright(), 0.9);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 2));
		Fx.glow(g, x, y, 120 * s * (0.4 + e), Color.WHITE, palette.bright(), 0.95 * Math.max(0, 1 - p * 1.8));
		Fx.star(g, x, y, 66 * s * e, 16, Color.WHITE, palette.bright(), 0.8 * a);
		for (int i = 0; i < 12; i++) {
			double ang = Math.PI * 2 * i / 12 + p;
			Fx.streak(g, x + Math.cos(ang) * 12 * s, y + Math.sin(ang) * 12 * s, x + Math.cos(ang) * (12 + 60 * e) * s, y + Math.sin(ang) * (12 + 60 * e) * s * 0.8, 3 * s, palette, 0.8 * a);
		}
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.14);
			Fx.ring(g, x, y + 8 * s, 14 * s + 90 * s * Fx.ease(q), 6 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.45);
		}
	}

}
