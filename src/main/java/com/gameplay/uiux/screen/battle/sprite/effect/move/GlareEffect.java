package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #137
public class GlareEffect extends ImpactEffect {

	public GlareEffect() {
		super(EffectPalette.GOLD, 300, 900);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.8);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double open = Fx.ease(Math.min(1, p * 3));
		for (int i = 0; i < 12; i++) {
			double ang = Math.PI * 2 * i / 12 + p * 1.2;
			double l = (24 + 22 * Math.sin(p * 9 + i)) * s;
			Fx.streak(g, x + Math.cos(ang) * 14 * s, y + Math.sin(ang) * 14 * s, x + Math.cos(ang) * (14 * s + l), y + Math.sin(ang) * (14 * s + l), 2.4 * s, palette, 0.6 * a);
		}
		Fx.glow(g, x, y, 46 * s, palette.core(), palette.mid(), 0.5 * a);
		for (int side = -1; side <= 1; side += 2) {
			double ex = x + side * 14 * s;
			double h = 9 * s * open;
			g.setColor(Fx.alpha(palette.core(), 0.95 * a));
			g.fill(new Ellipse2D.Double(ex - 11 * s, y - h, 22 * s, h * 2));
			g.setColor(Fx.alpha(Color.BLACK, 0.9 * a));
			g.fill(new RoundRectangle2D.Double(ex - 2 * s, y - h, 4 * s, h * 2, 3 * s, 3 * s));
			g.setStroke(new BasicStroke((float) (1.8 * s)));
			g.setColor(Fx.alpha(palette.mid(), a));
			g.draw(new Ellipse2D.Double(ex - 11 * s, y - h, 22 * s, h * 2));
		}
		Fx.bolt(g, x - 30 * s, y - 34 * s, x + 30 * s, y + 30 * s, 137 + (long) (p * 8), 5 * s, 2 * s, palette, 0.6 * a * Math.min(1, p * 4));
	}

}
