package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #163
public class SlashEffect extends ImpactEffect {

	public SlashEffect() {
		super(EffectPalette.NORMAL, 120, 620);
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
		double e = Fx.ease(Math.min(1, p / 0.3));
		double a = 1 - Fx.clamp((p - 0.4) / 0.6);
		AffineTransform old = g.getTransform();
		g.translate(x, y);
		g.rotate(-0.6);
		for (int pass = 0; pass < 3; pass++) {
			double w = (pass == 0 ? 14 : pass == 1 ? 7 : 2.4) * s;
			g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(pass == 0 ? palette.mid() : pass == 1 ? palette.bright() : palette.core(), (pass == 0 ? 0.6 : 0.95) * a));
			g.draw(new Arc2D.Double(-54 * s, -34 * s, 108 * s, 90 * s, 70, -140 * e, Arc2D.OPEN));
		}
		g.setTransform(old);
		if (p > 0.22) {
			double q = (p - 0.22) / 0.78;
			Fx.sparks(g, x, y, 10, 163, q, 36 * s, 16 * s, 2.2 * s, palette.core());
			Fx.glow(g, x, y, 30 * s, palette.core(), palette.mid(), 0.5 * (1 - q));
		}
	}

}
