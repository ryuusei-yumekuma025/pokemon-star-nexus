package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #119
public class MirrorMoveEffect extends ImpactEffect {

	public MirrorMoveEffect() {
		super(EffectPalette.SILVER, 300, 800);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 9 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p));
		double e = Fx.ease(Math.min(1, p * 3));
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
		g.draw(new Line2D.Double(x, y - 46 * s * e, x, y + 46 * s * e));
		Random rnd = new Random(119);
		for (int i = 0; i < 6; i++) {
			double yy = y + (rnd.nextDouble() - 0.5) * 70 * s;
			double reach = (10 + rnd.nextDouble() * 24) * s * Fx.ease(Math.min(1, p * 2));
			double fade = Math.sin(Math.PI * Fx.clamp(p * 1.4 - i * 0.05));
			Fx.streak(g, x - reach, yy, x - 2 * s, yy, 2.6 * s, palette, 0.8 * fade);
			Fx.streak(g, x + 2 * s, yy, x + reach, yy, 2.6 * s, palette, 0.8 * fade);
		}
		Fx.glow(g, x, y, 34 * s, palette.core(), palette.mid(), 0.45 * a);
		Fx.star(g, x, y, 14 * s * e, 4, palette.core(), palette.bright(), a);
	}

}
