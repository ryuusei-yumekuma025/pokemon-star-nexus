package com.gameplay.uiux.screen.battle.sprite;

import java.awt.image.BufferedImage;

//	Một anim: ảnh sheet (cột = khung, hàng = 8 hướng) và ảnh Offsets. Mỗi khung có một điểm đen trong Offsets là mốc neo (thân/chân)
//	để các anim khác kích thước vẫn đứng đúng một chỗ
public final class SpriteSheet {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int DIRECTIONS = 8;							//	Xuống, xuống-phải, phải, lên-phải, lên, lên-trái, trái, xuống-trái
	public static final int DOWN = 0;
	public static final int UP = 4;

	private static final int ANCHOR_RGB = 0xFF000000;					//	Điểm đen đặc trong ảnh Offsets

	/*------------------------------------------------------------------------------------------------------------------
	.	Frame																											*/

	public record Frame(BufferedImage image, int anchorX, int anchorY) {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final SpriteAnimData.Anim anim;
	private final BufferedImage sheet;
	private final BufferedImage offsets;								//	null thì neo ở giữa khung
	private final BufferedImage shadow;									//	null thì không có bóng riêng; ảnh Shadow: ba vòng elip xanh dương (lớn) / đỏ (vừa) / xanh lá (nhỏ) + một điểm trắng ở tâm
	private final Frame[][] cache;
	private final java.util.Map<Integer, java.util.Optional<ShadowMark>> shadowCache = new java.util.HashMap<>();	//	Bóng đã dựng của từng (hướng, khung, cỡ)

	public SpriteSheet(SpriteAnimData.Anim anim, BufferedImage sheet, BufferedImage offsets) {
		this(anim, sheet, offsets, null);
	}

	public SpriteSheet(SpriteAnimData.Anim anim, BufferedImage sheet, BufferedImage offsets, BufferedImage shadow) {
		this.anim = anim;
		this.sheet = sheet;
		this.offsets = offsets;
		this.shadow = shadow;
		this.cache = new Frame[DIRECTIONS][anim.frameCount()];
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Frame lookup																									*/

	public synchronized Frame frame(int direction, int index) {
		int dir = Math.floorMod(direction, DIRECTIONS);
		int i = Math.max(0, Math.min(index, anim.frameCount() - 1));

		Frame frame = cache[dir][i];
		if (frame == null) {
			frame = build(dir, i);
			cache[dir][i] = frame;
		}
		return frame;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Shadow																											*/

	//	Hình bóng của một khung: mask đen mờ và góc trên-trái của nó trong toạ độ khung (pixel gốc)
	public record ShadowMark(BufferedImage mask, int x, int y) {
	}

	private static final int SHADOW_ALPHA = 90;

	//	Bóng của khung theo cỡ (0 nhỏ: chỉ vòng xanh lá; 1 vừa: thêm vòng đỏ; 2 lớn: thêm vòng xanh dương); null nếu không có ảnh Shadow hoặc khung không có bóng
	public synchronized ShadowMark shadowMark(int direction, int index, int size) {
		if (shadow == null) {
			return null;
		}

		int key = (Math.floorMod(direction, DIRECTIONS) * 1024 + Math.max(0, index)) * 4 + size;
		return shadowCache.computeIfAbsent(key, k -> java.util.Optional.ofNullable(buildShadow(direction, index, size))).orElse(null);
	}

	private ShadowMark buildShadow(int direction, int index, int size) {
		int w = anim.frameWidth();
		int h = anim.frameHeight();
		int x0 = Math.max(0, Math.min(index, anim.frameCount() - 1)) * w;
		int y0 = ((shadow.getHeight() >= DIRECTIONS * h) ? Math.floorMod(direction, DIRECTIONS) : 0) * h;
		if (x0 + w > shadow.getWidth() || y0 + h > shadow.getHeight()) {
			return null;
		}

		int minX = w, minY = h, maxX = -1, maxY = -1;
		boolean[][] covered = new boolean[w][h];
		for (int py = 0; py < h; py++) {
			for (int px = 0; px < w; px++) {
				int argb = shadow.getRGB(x0 + px, y0 + py);
				if ((argb >>> 24) == 0 || !included(argb & 0xFFFFFF, size)) {
					continue;
				}
				covered[px][py] = true;
				minX = Math.min(minX, px);
				minY = Math.min(minY, py);
				maxX = Math.max(maxX, px);
				maxY = Math.max(maxY, py);
			}
		}
		if (maxX < 0) {
			return null;
		}

		BufferedImage mask = new BufferedImage(maxX - minX + 1, maxY - minY + 1, BufferedImage.TYPE_INT_ARGB);
		for (int py = minY; py <= maxY; py++) {
			for (int px = minX; px <= maxX; px++) {
				if (covered[px][py]) {
					mask.setRGB(px - minX, py - minY, (SHADOW_ALPHA << 24));
				}
			}
		}
		return new ShadowMark(mask, minX, minY);
	}

	//	Màu nào thuộc bóng cỡ size: trắng (tâm) và xanh lá luôn có; đỏ từ cỡ 1; xanh dương từ cỡ 2
	private static boolean included(int rgb, int size) {
		return switch (rgb) {
			case 0xFFFFFF, 0x00FF00 -> true;
			case 0xFF0000 -> size >= 1;
			case 0x0000FF -> size >= 2;
			default -> false;
		};
	}

	private Frame build(int dir, int index) {
		int w = anim.frameWidth();
		int h = anim.frameHeight();
		int x = index * w;
		int row = (sheet.getHeight() >= DIRECTIONS * h) ? dir : 0;		//	Sheet một hàng (vd. Sleep) dùng chung cho mọi hướng
		int y = row * h;

		BufferedImage image = (x + w <= sheet.getWidth() && y + h <= sheet.getHeight())
				? sheet.getSubimage(x, y, w, h)
				: new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);			//	Sheet thiếu khung: khung trống

		int anchorX = w / 2;
		int anchorY = h / 2;
		if (offsets != null && x + w <= offsets.getWidth() && y + h <= offsets.getHeight()) {
			for (int py = 0; py < h; py++) {
				for (int px = 0; px < w; px++) {
					if (offsets.getRGB(x + px, y + py) == ANCHOR_RGB) {
						return new Frame(image, px, py);
					}
				}
			}
		}
		return new Frame(image, anchorX, anchorY);
	}
}