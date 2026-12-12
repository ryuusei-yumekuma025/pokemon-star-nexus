package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #63
public class HyperBeamEffect extends ImpactEffect {

	public HyperBeamEffect() {
		super(EffectPalette.NORMAL, 650, 1400);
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
		double ch = f < 0.35 ? f / 0.35 : 1;
		double shoot = f < 0.35 ? 0 : Fx.ease((f - 0.35) / 0.65);
		Fx.glow(g, o.getX(), o.getY(), 44 * s * (0.4 + ch), Color.WHITE, EffectPalette.FIRE.mid(), 0.9 * ch);
		if (shoot > 0) {
			Point2D tgt = new Point2D.Double(x, y);
			Point2D hd = Fx.lerp(o, tgt, shoot);
			for (int pass = 0; pass < 3; pass++) {
				double w = (pass == 0 ? 34 : pass == 1 ? 20 : 8) * s;
				g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(pass == 0 ? EffectPalette.FIRE.mid() : pass == 1 ? EffectPalette.FIRE.bright() : Color.WHITE, pass == 0 ? 0.45 : 0.9));
				g.draw(new Line2D.Double(o.getX(), o.getY(), hd.getX(), hd.getY()));
			}
			Fx.glow(g, hd.getX(), hd.getY(), 36 * s, Color.WHITE, EffectPalette.FIRE.bright(), 0.9);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.45) / 0.55);
		double e = Fx.ease(Math.min(1, p * 2));
		Fx.glow(g, x, y, 130 * s * (0.4 + e), Color.WHITE, palette.bright(), 0.95 * Math.max(0, 1 - p * 1.8));
		Fx.glow(g, x, y, 76 * s * e, EffectPalette.FIRE.core(), EffectPalette.FIRE.mid(), 0.7 * a);
		Fx.star(g, x, y, 74 * s * e, 14, Color.WHITE, EffectPalette.FIRE.bright(), 0.85 * a);
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.14);
			Fx.ring(g, x, y + 8 * s, 14 * s + 130 * s * Fx.ease(q), 8 * s * (1 - q) + 1, k % 2 == 0 ? Color.WHITE : EffectPalette.FIRE.bright(), 0.9 * (1 - q), 0.45);
		}
		for (int i = 0; i < 18; i++) {
			double ang = Math.PI * 2 * i / 18;
			Fx.streak(g, x + Math.cos(ang) * 16 * s, y + Math.sin(ang) * 16 * s, x + Math.cos(ang) * (16 + 60 * e) * s, y + Math.sin(ang) * (16 + 60 * e) * s * 0.8, 3.4 * s, palette, 0.85 * a);
		}
		Fx.sparks(g, x, y, 22, 63, Fx.clamp(p * 1.2), 100 * s, 50 * s, 3 * s, EffectPalette.FIRE.bright());
	}

}
