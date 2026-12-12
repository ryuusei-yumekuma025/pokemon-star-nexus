package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #161
public class TriAttackEffect extends ImpactEffect {

	public TriAttackEffect() {
		super(EffectPalette.GOLD, 450, 950);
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
		Color[] cols = {EffectPalette.FIRE.bright(), EffectPalette.ICE.bright(), EffectPalette.ELECTRIC.bright()};
		for (int i = 0; i < 3; i++) {
			double k = i - 1;
			double conv = 1 - Fx.ease(f);
			Point2D base = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
			double bx = base.getX();
			double by = base.getY() + k * 24 * s * conv + Math.sin(f * 14 + i) * 4 * s * conv;
			Fx.glow(g, bx, by, 13 * s, Color.WHITE, cols[i], 0.95);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		double e = Fx.ease(Math.min(1, p * 3));
		Color[] cols = {EffectPalette.FIRE.bright(), EffectPalette.ICE.bright(), EffectPalette.ELECTRIC.bright()};
		Fx.glow(g, x, y, 60 * s * e, Color.WHITE, palette.bright(), 0.85 * Math.max(0, 1 - p * 2));
		for (int i = 0; i < 3; i++) {
			double ang = -Math.PI / 2 + i * Math.PI * 2 / 3 + p * 1.2;
			double d = 36 * s * e;
			Fx.streak(g, x, y, x + Math.cos(ang) * d * 1.6, y + Math.sin(ang) * d * 1.6, 7 * s, palette, 0.0);
			g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(cols[i], 0.9 * a));
			g.draw(new Line2D.Double(x, y, x + Math.cos(ang) * d * 1.5, y + Math.sin(ang) * d * 1.5));
			Fx.glow(g, x + Math.cos(ang) * d * 1.5, y + Math.sin(ang) * d * 1.5, 12 * s, Color.WHITE, cols[i], 0.9 * a);
		}
		Fx.star(g, x, y, 24 * s * e, 6, Color.WHITE, palette.bright(), a);
		Fx.ring(g, x, y, 56 * s * Fx.ease(p), 4 * s * (1 - p) + 1, palette.bright(), 0.8 * (1 - p), 0.6);
	}

}
