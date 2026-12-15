package com.gameplay.data.masterdata.data.master.loader.effect;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gameplay.battle.engine.event.effect.Effect;
import com.gameplay.battle.engine.event.effect.EffectSource;
import com.gameplay.battle.engine.event.effect.EffectSourceGroup;
import com.gameplay.battle.engine.event.effect.json.BattleEffectParsers;
import com.gameplay.battle.engine.event.effect.json.EffectParseException;
import com.gameplay.battle.engine.event.effect.json.EffectParser;
import com.gameplay.data.masterdata.data.master.dto.effect.EffectDTO;
import com.gameplay.data.masterdata.data.master.registry.effect.EffectRegistry;
import com.utils.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

public final class EffectLoader {

	/*------------------------------------------------------------------------------------------------------------------
	1.	Data Loader Config																								*/

	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final String PATH = "data/effect";

	/*------------------------------------------------------------------------------------------------------------------
	2.	Constructor																										*/

	private EffectLoader() {}

	/*------------------------------------------------------------------------------------------------------------------
	3.	Loader																											*/

	//	Nạp mọi file .json trong thư mục resources "data/effect" (kể cả thư mục con). Mỗi file là một effect hoặc một mảng effect
	public static void loadAll() {
		loadFolder(PATH, EffectLoader.class.getClassLoader(), BattleEffectParsers.standard());
	}

	//	Có lỗi ở bất kỳ file nào thì ném EffectLoadException (gom mọi lỗi) và không đăng ký effect nào
	public static void loadFolder(String resourceFolder, ClassLoader loader, EffectParser parser) {
		URL url = loader.getResource(trimSlashes(resourceFolder));
		if (url == null) {
			throw new EffectLoadException(List.of("Không thấy thư mục resources : " + resourceFolder));
		}

		URI uri;
		try {
			uri = url.toURI();
		} catch (URISyntaxException e) {
			throw new EffectLoadException(List.of("Đường dẫn resources không hợp lệ : " + url));
		}

		if (!"jar".equals(uri.getScheme())) {
			loadFromPath(Paths.get(uri), parser);
			return;
		}

		FileSystem jar = null;
		boolean opened = false;
		try {
			try {
				jar = FileSystems.newFileSystem(uri, Map.of());
				opened = true;
			} catch (FileSystemAlreadyExistsException e) {
				jar = FileSystems.getFileSystem(uri);
			}
			loadFromPath(Paths.get(uri), parser);
		} catch (IOException e) {
			throw new EffectLoadException(List.of("Không mở được jar " + uri + " : " + e.getMessage()));
		} finally {
			if (opened) {
				try {
					jar.close();
				} catch (IOException ignored) {
					//	Đóng lỗi không ảnh hưởng dữ liệu đã nạp
				}
			}
		}
	}

	private static void loadFromPath(Path folder, EffectParser parser) {
		List<String> problems = new ArrayList<>();
		List<Effect> loaded = new ArrayList<>();
		Map<String, String> origin = new HashMap<>();

		for (Path file : listJsonFiles(folder)) {
			String name = folder.relativize(file).toString().replace('\\', '/');

			try (InputStream inputStream = Files.newInputStream(file)) {
				JsonNode root = MAPPER.readTree(inputStream);
				List<JsonNode> nodes = new ArrayList<>();
				if (root.isArray()) {
					root.forEach(nodes::add);
				} else {
					nodes.add(root);
				}

				for (int i = 0; i < nodes.size(); ++i) {
					String path = root.isArray() ? name + "[" + i + "]" : name;
					Effect effect = MAPPER.treeToValue(nodes.get(i), EffectDTO.class).create(parser, path);

					try {
						StringUtils.requireUpperSnakeCase(effect.id(), "Effect Id");
					} catch (IllegalArgumentException e) {
						problems.add(path + " : " + e.getMessage());
						continue;
					}

					String first = origin.putIfAbsent(effect.id(), name);
					if (first != null) {
						problems.add(path + " : id \"" + effect.id() + "\" trùng với file " + first);
					} else if (EffectRegistry.has(effect.id())) {
						problems.add(path + " : id \"" + effect.id() + "\" đã có trong EffectRegistry");
					} else {
						loaded.add(effect);
					}
				}
			} catch (EffectParseException | JsonProcessingException e) {
				problems.add(name + " : " + e.getMessage());
			} catch (IOException e) {
				problems.add(name + " : không đọc được (" + e.getMessage() + ")");
			}
		}

		if (!problems.isEmpty()) {
			throw new EffectLoadException(problems);
		}

		for (Effect effect : loaded) {
			EffectRegistry.register(effect);
		}
	}

	private static List<Path> listJsonFiles(Path folder) {
		try (Stream<Path> walk = Files.walk(folder)) {
			return walk.filter(Files::isRegularFile)
					.filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
					.sorted()
					.toList();
		} catch (IOException e) {
			throw new EffectLoadException(List.of("Không duyệt được thư mục " + folder + " : " + e.getMessage()));
		}
	}

	private static String trimSlashes(String path) {
		String result = path.replace('\\', '/');
		while (result.startsWith("/")) {
			result = result.substring(1);
		}
		while (result.endsWith("/")) {
			result = result.substring(0, result.length() - 1);
		}
		return result;
	}

	/*------------------------------------------------------------------------------------------------------------------
	4.	Reference Check																									*/

	//	Gọi SAU KHI nạp xong effect và move: báo mọi id effect mà move (hoặc nguồn khác) ghi nhưng EffectRegistry chưa có
	public static void validateReferences(Collection<? extends EffectSource> sources) {
		List<String> problems = new ArrayList<>();

		for (EffectSource source : sources) {
			List<EffectSource> all = new ArrayList<>();
			all.add(source);
			if (source instanceof EffectSourceGroup group) {
				all.addAll(group.memberSources());
			}

			for (EffectSource each : all) {
				for (String effectId : each.effectIds()) {
					if (!EffectRegistry.has(effectId)) {
						problems.add(each.effectSourceKey() + " : effect \"" + effectId + "\" không tồn tại");
					}
				}
			}
		}

		if (!problems.isEmpty()) {
			throw new EffectLoadException(problems);
		}
	}
}
