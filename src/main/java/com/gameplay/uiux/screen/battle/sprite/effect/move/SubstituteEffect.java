package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #164
public class SubstituteEffect extends ImpactEffect {

	public SubstituteEffect() {
		super(EffectPalette.NORMAL, 200, 1100);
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
		double pop = Fx.ease(Math.min(1, p * 3));
		double dx = ox + 38 * s * pop;
		double sc = Math.min(1, pop * 1.1);
		g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
		g.fill(new RoundRectangle2D.Double(dx - 16 * s * sc, oy - 22 * s * sc, 32 * s * sc, 44 * s * sc, 14 * s, 14 * s));
		g.setStroke(new BasicStroke((float) (2.2 * s)));
		g.setColor(Fx.alpha(palette.bright(), a));
		g.draw(new RoundRectangle2D.Double(dx - 16 * s * sc, oy - 22 * s * sc, 32 * s * sc, 44 * s * sc, 14 * s, 14 * s));
		g.setColor(Fx.alpha(palette.core(), a));
		g.fill(new Ellipse2D.Double(dx - 8 * s * sc, oy - 9 * s * sc, 4 * s, 4 * s));
		g.fill(new Ellipse2D.Double(dx + 4 * s * sc, oy - 9 * s * sc, 4 * s, 4 * s));
		g.setStroke(new BasicStroke((float) (1.6 * s)));
		g.draw(new Arc2D.Double(dx - 6 * s * sc, oy - 4 * s * sc, 12 * s * sc, 9 * s * sc, 200, 140, Arc2D.OPEN));
		Random rnd = new Random(164);
		for (int i = 0; i < 7; i++) {
			double ang = Math.PI * 2 * i / 7;
			double q = Fx.clamp(p * 2);
			Fx.glow(g, ox + 14 * s + Math.cos(ang) * 28 * s * q, oy + Math.sin(ang) * 22 * s * q, 9 * s, palette.bright(), palette.mid(), 0.5 * (1 - q));
		}
		Fx.glow(g, ox - 6 * s * pop, oy, 30 * s, palette.core(), palette.mid(), 0.25 * a * (1 - pop * 0.5));
	}

}
