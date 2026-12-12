package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #6
public class PayDayEffect extends ImpactEffect {

	public PayDayEffect() {
		super(EffectPalette.GOLD, 380, 560);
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
		for (int k = 0; k < 5; k++) {
			double pk = (f - k * 0.1) / 0.6;
			if (pk <= 0 || pk >= 1) {
				continue;
			}
			Point2D pos = Fx.arcPoint(o, target, pk, 36 * s);
			coin(g, pos.getX() + (k - 2) * 4 * s, pos.getY() + (k % 2) * 6 * s, 7 * s, t * 0.02 + k, 1);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		Random rnd = new Random(60 + index);
		for (int k = 0; k < 8; k++) {
			double ang = Math.PI * 2 * k / 8 + rnd.nextDouble();
			double d = (24 + rnd.nextDouble() * 26) * s * Fx.ease(p);
			double cx = x + Math.cos(ang) * d;
			double cy = y + Math.sin(ang) * d * 0.5 + 40 * s * p * p;
			coin(g, cx, cy, 6 * s, p * 14 + k, 1 - p);
		}
		Fx.glow(g, x, y, 34 * s * (0.5 + 0.6 * Fx.ease(p)), palette.core(), palette.bright(), 0.8 * (1 - p));
		Fx.ring(g, x, y, 38 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.8 * (1 - p), 0.45);
	}


	//	Đồng xu: hình elip dẹt dần theo góc xoay (như đang lật)
	private void coin(Graphics2D g, double x, double y, double r, double spin, double a) {
		double w = Math.max(1.2, r * Math.abs(Math.cos(spin)));
		g.setColor(Fx.alpha(palette.mid(), a));
		g.fill(new Ellipse2D.Double(x - w, y - r, 2 * w, 2 * r));
		g.setStroke(new BasicStroke(1.6f));
		g.setColor(Fx.alpha(palette.bright(), a));
		g.draw(new Ellipse2D.Double(x - w, y - r, 2 * w, 2 * r));
		g.setColor(Fx.alpha(palette.core(), 0.8 * a));
		g.fill(new Ellipse2D.Double(x - w * 0.4, y - r * 0.7, w * 0.5, r * 0.5));
	}

}
