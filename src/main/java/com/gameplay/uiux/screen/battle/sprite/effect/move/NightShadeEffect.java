package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #101
public class NightShadeEffect extends ImpactEffect {

	public NightShadeEffect() {
		super(EffectPalette.GHOST, 300, 760);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 11 * s, palette.core(), palette.mid(), 0.85);
		Fx.sparks(g, pt.getX(), pt.getY(), 6, 11, f, 8 * s, 10 * s, 1.5 * s, palette.bright());
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p));
		Fx.glow(g, x, y, 56 * s, palette.mid(), palette.mid(), 0.5 * a);
		double open = Math.min(1, p * 4) * (p > 0.8 ? (1 - p) / 0.2 : 1);
		double w = 36 * s;
		double h = 15 * s * open;
		if (h > 0.5) {
			g.setColor(Fx.alpha(palette.core(), 0.92 * a));
			g.fill(new Ellipse2D.Double(x - w, y - h, w * 2, h * 2));
			double pr = Math.min(h, 10 * s);
			g.setColor(Fx.alpha(palette.mid(), a));
			g.fill(new Ellipse2D.Double(x - 10 * s, y - pr, 20 * s, pr * 2));
			g.setColor(Fx.alpha(Color.BLACK, 0.8 * a));
			g.fill(new Ellipse2D.Double(x - 4 * s, y - Math.min(h, 4 * s), 8 * s, Math.min(h, 4 * s) * 2));
			g.setStroke(new BasicStroke((float) (2.2 * s)));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(new Ellipse2D.Double(x - w, y - h, w * 2, h * 2));
		}
		for (int i = 0; i < 7; i++) {
			double ang = Math.PI * 2 * i / 7 + p * 1.5;
			double len = (22 + 18 * Math.sin(p * 6 + i)) * s * Math.min(1, p * 3);
			Fx.streak(g, x + Math.cos(ang) * 40 * s, y + Math.sin(ang) * 30 * s, x + Math.cos(ang) * (40 * s + len), y + Math.sin(ang) * (30 * s + len * 0.7), 3 * s, palette, 0.5 * a);
		}
	}

}
