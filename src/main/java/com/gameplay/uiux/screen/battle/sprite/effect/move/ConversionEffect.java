package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #160
public class ConversionEffect extends ImpactEffect {

	public ConversionEffect() {
		super(EffectPalette.NORMAL, 200, 1000);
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
		Color[] cols = {EffectPalette.FIRE.mid(), EffectPalette.WATER.mid(), EffectPalette.GRASS.mid(), EffectPalette.ELECTRIC.mid(), EffectPalette.PSYCHIC.mid(), EffectPalette.ICE.mid()};
		double spin = p * 7;
		double r = 44 * s * Fx.ease(Math.min(1, p * 2.5));
		for (int i = 0; i < cols.length; i++) {
			double start = Math.toDegrees(spin) + i * 60;
			g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(cols[i], 0.85 * a));
			g.draw(new Arc2D.Double(ox - r, oy - r * 0.85, r * 2, r * 1.7, start, 52, Arc2D.OPEN));
		}
		Fx.glow(g, ox, oy, 28 * s, palette.core(), palette.mid(), 0.4 * a);
		double fl = Fx.clamp((p - 0.5) / 0.3);
		if (fl > 0 && fl < 1) {
			Fx.ring(g, ox, oy, 20 * s + 40 * s * fl, 3 * s * (1 - fl) + 1, Color.WHITE, 0.9 * (1 - fl), 0.9);
		}
	}

}
