package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import java.awt.Color;

//	Bộ ba màu của một hiệu ứng: lõi (sáng nhất), viền sáng, thân (đậm nhất). Mỗi hệ (type) một bộ
public record EffectPalette(Color core, Color bright, Color mid) {

	public static final EffectPalette NORMAL = new EffectPalette(new Color(255, 255, 255), new Color(232, 232, 220), new Color(165, 165, 150));
	public static final EffectPalette FIRE = new EffectPalette(new Color(255, 245, 190), new Color(255, 170, 50), new Color(225, 70, 20));
	public static final EffectPalette WATER = new EffectPalette(new Color(225, 245, 255), new Color(110, 190, 255), new Color(40, 100, 220));
	public static final EffectPalette ELECTRIC = new EffectPalette(new Color(255, 255, 215), new Color(255, 232, 70), new Color(230, 170, 20));
	public static final EffectPalette GRASS = new EffectPalette(new Color(235, 255, 200), new Color(140, 235, 80), new Color(50, 165, 55));
	public static final EffectPalette ICE = new EffectPalette(new Color(245, 255, 255), new Color(170, 235, 250), new Color(80, 170, 225));
	public static final EffectPalette FIGHTING = new EffectPalette(new Color(255, 235, 215), new Color(240, 130, 90), new Color(185, 55, 40));
	public static final EffectPalette POISON = new EffectPalette(new Color(245, 215, 255), new Color(200, 110, 235), new Color(135, 55, 170));
	public static final EffectPalette GROUND = new EffectPalette(new Color(250, 235, 190), new Color(215, 175, 100), new Color(150, 110, 55));
	public static final EffectPalette FLYING = new EffectPalette(new Color(245, 248, 255), new Color(190, 205, 250), new Color(125, 145, 225));
	public static final EffectPalette PSYCHIC = new EffectPalette(new Color(255, 225, 245), new Color(255, 120, 190), new Color(205, 55, 140));
	public static final EffectPalette BUG = new EffectPalette(new Color(245, 255, 200), new Color(190, 220, 60), new Color(120, 150, 25));
	public static final EffectPalette ROCK = new EffectPalette(new Color(245, 235, 210), new Color(200, 180, 120), new Color(130, 110, 70));
	public static final EffectPalette GHOST = new EffectPalette(new Color(235, 220, 255), new Color(150, 110, 210), new Color(85, 55, 150));
	public static final EffectPalette DRAGON = new EffectPalette(new Color(225, 230, 255), new Color(110, 125, 255), new Color(70, 45, 200));
	public static final EffectPalette SMOKE = new EffectPalette(new Color(235, 235, 240), new Color(160, 160, 175), new Color(90, 90, 105));
	public static final EffectPalette SILVER = new EffectPalette(new Color(255, 255, 255), new Color(215, 225, 240), new Color(140, 155, 180));
	public static final EffectPalette PINK = new EffectPalette(new Color(255, 240, 245), new Color(255, 170, 205), new Color(235, 100, 155));
	public static final EffectPalette SLUDGE = new EffectPalette(new Color(235, 215, 235), new Color(165, 95, 165), new Color(95, 50, 105));
	public static final EffectPalette DARK = new EffectPalette(new Color(225, 215, 235), new Color(120, 100, 150), new Color(55, 40, 80));
	public static final EffectPalette STEEL = new EffectPalette(new Color(250, 252, 255), new Color(185, 200, 215), new Color(105, 125, 150));
	public static final EffectPalette GOLD = new EffectPalette(new Color(255, 252, 215), new Color(255, 215, 80), new Color(215, 150, 20));
}
