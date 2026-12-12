package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #62
public class AuroraBeamEffect extends ImpactEffect {

	public AuroraBeamEffect() {
		super(EffectPalette.ICE, 520, 1200);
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
		Color[] band = {EffectPalette.GRASS.bright(), palette.bright(), EffectPalette.PSYCHIC.bright(), EffectPalette.FIRE.bright()};
		Point2D tgt = new Point2D.Double(x, y);
		double head = Fx.ease(f);
		double bdx = x - o.getX();
		double bdy = y - o.getY();
		double blen = Math.max(1, Math.hypot(bdx, bdy));
		for (int b = 0; b < 4; b++) {
			Path2D.Double bm = new Path2D.Double();
			for (int i = 0; i <= 26; i++) {
				double q = head * i / 26.0;
				Point2D bp = Fx.lerp(o, tgt, q);
				double off = (b - 1.5) * 6 * s + Math.sin(q * 12 - f * 14 + b) * 3 * s;
				double px = bp.getX() - bdy / blen * off;
				double py = bp.getY() + bdx / blen * off;
				if (i == 0) {
					bm.moveTo(px, py);
				} else {
					bm.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(band[b], 0.55));
			g.draw(bm);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Color[] band = {EffectPalette.GRASS.bright(), palette.bright(), EffectPalette.PSYCHIC.bright(), EffectPalette.FIRE.bright()};
		double rise = Fx.ease(Math.min(1, p * 2));
		for (int b = 0; b < 4; b++) {
			Path2D.Double cur = new Path2D.Double();
			for (int i = 0; i <= 22; i++) {
				double q = i / 22.0;
				double cx = x - 40 * s + 80 * s * q + b * 5 * s;
				double cy = y + 22 * s - rise * (46 + 10 * Math.sin(q * 6 + p * 8 + b)) * s * Math.sin(Math.PI * q) ;
				if (i == 0) {
					cur.moveTo(cx, cy);
				} else {
					cur.lineTo(cx, cy);
				}
			}
			g.setStroke(new BasicStroke((float) (7 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(band[b], 0.4 * a));
			g.draw(cur);
			g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(band[b], 0.95 * a));
			g.draw(cur);
		}
		Fx.glow(g, x, y, 56 * s, palette.core(), palette.mid(), 0.3 * a);
		Random rnd = new Random(62);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			Fx.star(g, x + (rnd.nextDouble() - 0.5) * 70 * s, y - 20 * s - 26 * s * q, 3 * s, 4, Color.WHITE, palette.bright(), Math.sin(Math.PI * Math.min(1, q)));
		}
	}

}
