package com.gameplay.uiux.widget.font;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

//	Ba font dùng chung của các màn hình (cùng nguồn với StarPartnerCollectionScreen)
public final class ScreenFonts {

	/*------------------------------------------------------------------------------------------------------------------
	.	Fonts																											*/

	public static final Font TITLE = load("fonts/PhantomGuardians-Bold.ttf", "Phantom Guardians");
	public static final Font BODY = load("fonts/Tektur.ttf", "Tektur");
	public static final Font BUTTON = load("fonts/ChakraPetch.ttf", "Chakra Petch");
	public static final Font HP_PERCENTAGE = new Font("Roboto Slab", Font.BOLD, 15);
	public static final Font MOVE = load("fonts/Quicksand-Bold.ttf", "Quicksand");

	private ScreenFonts() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Loading																											*/

	private static Font load(String file, String... families) {
		try {
			URL url = ScreenFonts.class.getResource("/assets/" + file);
			if (url == null) {
				Path path = Path.of("resources", "assets", file);
				if (Files.exists(path)) {
					url = path.toUri().toURL();
				}
			}
			if (url != null) {
				try (InputStream in = url.openStream()) {
					return Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(12f);
				}
			}
		} catch (IOException | FontFormatException ignored) {
			//	rơi xuống font cài sẵn
		}

		String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		for (String want : families) {
			for (String have : installed) {
				if (have.equalsIgnoreCase(want)) {
					return new Font(have, Font.BOLD, 12);
				}
			}
		}
		return new Font(Font.SANS_SERIF, Font.BOLD, 12);
	}
}
