package com.gameplay.data.masterdata.template.effect;

import com.gameplay.battle.engine.event.effect.Effect;
import com.gameplay.battle.engine.event.effect.json.EffectLibrary;
import com.gameplay.battle.engine.event.effect.json.EffectParseException;
import com.gameplay.battle.engine.event.effect.json.JsonSyntaxException;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

//	Nạp dữ liệu effect từ một THƯ MỤC trên ổ đĩa (loadFolder) hoặc trong RESOURCES của game (loadResources, chạy được cả khi đã đóng jar) chứa các file .json (kể cả thư mục con) vào EffectLibrary.
//	Mỗi file là một effect, một mảng effect hoặc {"effects":[...]} (xem EffectParser). Chia file theo ý: theo hệ, theo chiêu, theo item...
//	- Duyệt theo thứ tự tên đường dẫn, nên kết quả và thông báo lỗi luôn giống nhau mỗi lần chạy
//	- Gom lỗi của mọi file rồi mới báo một lần (EffectLoadException). Có lỗi thì kho KHÔNG bị đổi
//	- Id trùng giữa hai file: báo cả hai file
public class EffectMasterData {

	private static final String EXTENSION = ".json";

	private final EffectLibrary library;

	public EffectMasterData(EffectLibrary library) {
		this.library = library;
	}

	public EffectLibrary library() {
		return library;
	}

	//	Nạp thư mục trong resources, vd. loadResources("data/effects") ứng với src/main/resources/data/effects.
	//	Chạy được cả khi chạy từ IDE (thư mục thật) lẫn khi đã đóng thành jar. Trả số effect đã nạp
	public int loadResources(String resourceFolder) {
		return loadResources(resourceFolder, EffectMasterData.class.getClassLoader());
	}

	public int loadResources(String resourceFolder, ClassLoader loader) {
		String name = resourceFolder.replace('\\', '/');
		while (name.startsWith("/")) {
			name = name.substring(1);
		}
		while (name.endsWith("/")) {
			name = name.substring(0, name.length() - 1);
		}
		URL url = loader.getResource(name);
		if (url == null) {
			throw new EffectLoadException(List.of("Không thấy thư mục resources: " + name));
		}
		URI uri;
		try {
			uri = url.toURI();
		} catch (URISyntaxException e) {
			throw new EffectLoadException(List.of("Đường dẫn resources không hợp lệ: " + url));
		}
		if (!"jar".equals(uri.getScheme())) {
			return loadFolder(Paths.get(uri));						//	Chạy từ IDE: là thư mục thật
		}
		FileSystem jar = null;
		boolean opened = false;
		try {
			try {
				jar = FileSystems.newFileSystem(uri, java.util.Map.of());
				opened = true;
			} catch (FileSystemAlreadyExistsException e) {
				jar = FileSystems.getFileSystem(uri);				//	Đã có ai mở: dùng chung, không đóng
			}
			return loadFolder(Paths.get(uri));
		} catch (IOException e) {
			throw new EffectLoadException(List.of("Không mở được jar " + uri + ": " + e.getMessage()));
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

	//	Trả số effect đã nạp
	public int loadFolder(Path folder) {
		if (!Files.isDirectory(folder)) {
			throw new EffectLoadException(List.of("Không phải thư mục: " + folder));
		}
		List<Path> files = listJsonFiles(folder);
		List<String> problems = new ArrayList<>();
		List<Effect> loaded = new ArrayList<>();
		Map<String, Path> origin = new HashMap<>();

		for (Path file : files) {
			String name = folder.relativize(file).toString().replace('\\', '/');
			try {
				for (Effect effect : library.parser().parseAll(Files.readString(file, StandardCharsets.UTF_8))) {
					Path first = origin.putIfAbsent(effect.id(), file);
					if (first != null) {
						problems.add(name + ": id \"" + effect.id() + "\" trùng với file " + folder.relativize(first).toString().replace('\\', '/'));
					} else if (library.has(effect.id())) {
						problems.add(name + ": id \"" + effect.id() + "\" đã có trong kho");
					} else {
						loaded.add(effect);
					}
				}
			} catch (JsonSyntaxException | EffectParseException e) {
				problems.add(name + ": " + e.getMessage());
			} catch (IOException e) {
				problems.add(name + ": không đọc được (" + e.getMessage() + ")");
			}
		}
		if (!problems.isEmpty()) {
			throw new EffectLoadException(problems);
		}
		library.addAll(loaded);
		return loaded.size();
	}

	private static List<Path> listJsonFiles(Path folder) {
		try (Stream<Path> walk = Files.walk(folder)) {
			return walk.filter(Files::isRegularFile)
					.filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(EXTENSION))
					.sorted()
					.toList();
		} catch (IOException e) {
			throw new EffectLoadException(List.of("Không duyệt được thư mục " + folder + ": " + e.getMessage()));
		}
	}
}