package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #124
public class SludgeEffect extends ImpactEffect {

	public SludgeEffect() {
		super(EffectPalette.SLUDGE, 380, 860);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 12 * s, palette.core(), palette.mid(), 0.9);
		g.setColor(Fx.alpha(palette.mid(), 0.95));
		g.fill(new Ellipse2D.Double(pt.getX() - 6 * s, pt.getY() - 6 * s, 12 * s, 12 * s));
		g.setColor(Fx.alpha(palette.bright(), 0.9));
		g.fill(new Ellipse2D.Double(pt.getX() - 3 * s, pt.getY() - 3 * s, 5 * s, 5 * s));
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 3));
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		Fx.glow(g, x, y, 44 * s * e, palette.bright(), palette.mid(), 0.55 * a);
		Random rnd = new Random(124);
		for (int i = 0; i < 9; i++) {
			double ang = Math.PI * 2 * i / 9 + rnd.nextDouble() * 0.4;
			double d = (14 + rnd.nextDouble() * 26) * s * e;
			double r = (5 + rnd.nextDouble() * 6) * s * (1 - 0.3 * p);
			g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
			g.fill(new Ellipse2D.Double(x + Math.cos(ang) * d - r, y + Math.sin(ang) * d * 0.8 - r, r * 2, r * 2));
			g.setColor(Fx.alpha(palette.bright(), 0.8 * a));
			g.fill(new Ellipse2D.Double(x + Math.cos(ang) * d - r * 0.5, y + Math.sin(ang) * d * 0.8 - r * 0.5, r, r));
		}
		for (int i = 0; i < 5; i++) {
			double dx = (rnd.nextDouble() - 0.5) * 40 * s;
			double q = Fx.clamp((p - 0.3) / 0.7);
			g.setColor(Fx.alpha(palette.mid(), 0.85 * (1 - q)));
			g.fill(new RoundRectangle2D.Double(x + dx - 2 * s, y + 6 * s + q * 26 * s, 4 * s, 10 * s * (1 - 0.4 * q), 4 * s, 4 * s));
		}
	}

}
