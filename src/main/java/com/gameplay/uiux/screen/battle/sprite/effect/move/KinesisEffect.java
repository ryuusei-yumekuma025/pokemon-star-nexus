package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #134
public class KinesisEffect extends ImpactEffect {

	public KinesisEffect() {
		super(EffectPalette.PSYCHIC, 300, 900);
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
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double bend = Math.sin(Math.min(1, p * 1.6) * Math.PI) * 26 * s;
		Path2D.Double rod = new Path2D.Double();
		rod.moveTo(x - 36 * s, y + 20 * s);
		rod.quadTo(x + bend * 0.3, y - bend, x + 36 * s, y + 20 * s - bend * 0.2);
		g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.8 * a));
		g.draw(rod);
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), a));
		g.draw(rod);
		for (int k = 0; k < 2; k++) {
			double q = Fx.clamp(p * 1.5 - k * 0.2);
			Fx.ring(g, x, y - bend * 0.5, 14 * s + 40 * s * Fx.ease(q), 2.6 * s * (1 - q) + 1, palette.bright(), 0.8 * (1 - q), 0.6);
		}
		Fx.glow(g, x, y - bend * 0.5, 28 * s, palette.core(), palette.mid(), 0.4 * a);
		Fx.star(g, x + 30 * s, y - 24 * s, 7 * s, 4, palette.core(), palette.bright(), a);
	}

}
