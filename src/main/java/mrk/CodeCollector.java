package mrk;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;

public class CodeCollector {
    private Set<String> extensions = new HashSet<>();
    private Set<String> excludedDirectories = new HashSet<>();
    private Consumer<String> logCallback;

    public CodeCollector() {
        // Пустая реализация callback по умолчанию
        logCallback = message -> {};
    }

    public void addExtension(String extension) {
        extensions.add(extension.toLowerCase());
    }

    public void excludeDirectory(String directory) {
        excludedDirectories.add(directory.toLowerCase());
    }

    public void setLogCallback(Consumer<String> callback) {
        this.logCallback = callback;
    }

    public void collectCode(String sourceDir, String outputFile) throws IOException {
        log("Начало сбора кода из: " + sourceDir);

        Path sourcePath = Paths.get(sourceDir);
        if (!Files.exists(sourcePath) || !Files.isDirectory(sourcePath)) {
            throw new IOException("Папка не существует: " + sourceDir);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputFile))) {
            // Записываем заголовок
            writer.write("=".repeat(80) + "\n");
            writer.write("СБОРНИК ИСХОДНОГО КОДА\n");
            writer.write("Проект: " + sourceDir + "\n");
            writer.write("Создан: " + new Date() + "\n");
            writer.write("=".repeat(80) + "\n\n");

            // Собираем файлы
            List<Path> files = collectFiles(sourcePath);
            log("Найдено файлов: " + files.size());

            int processed = 0;
            for (Path file : files) {
                processFile(file, sourcePath, writer);
                processed++;

                if (processed % 10 == 0) {
                    log("Обработано файлов: " + processed + "/" + files.size());
                }
            }

            writer.write("\n" + "=".repeat(80) + "\n");
            writer.write("ВСЕГО ФАЙЛОВ: " + files.size() + "\n");
            writer.write("=".repeat(80) + "\n");

            log("Сбор кода завершен. Обработано файлов: " + files.size());
        }
    }

    private List<Path> collectFiles(Path sourcePath) throws IOException {
        List<Path> files = new ArrayList<>();

        Files.walk(sourcePath)
                .filter(Files::isRegularFile)
                .filter(this::isIncludedFile)
                .filter(this::isNotExcludedDirectory)
                .sorted()
                .forEach(files::add);

        return files;
    }

    private boolean isIncludedFile(Path file) {
        if (extensions.isEmpty()) {
            return true; // Если не указаны расширения, берем все файлы
        }

        String fileName = file.getFileName().toString().toLowerCase();
        return extensions.stream().anyMatch(fileName::endsWith);
    }

    private boolean isNotExcludedDirectory(Path file) {
        for (String excludedDir : excludedDirectories) {
            if (file.toString().toLowerCase().contains(excludedDir)) {
                return false;
            }
        }
        return true;
    }

    private void processFile(Path file, Path sourcePath, BufferedWriter writer) {
        try {
            String relativePath = sourcePath.relativize(file).toString();
            log("Обрабатывается: " + relativePath);

            writer.write("\n" + "=".repeat(80) + "\n");
            writer.write("ФАЙЛ: " + relativePath + "\n");
            writer.write("ПУТЬ: " + file.toAbsolutePath() + "\n");
            writer.write("=".repeat(80) + "\n\n");

            List<String> lines = Files.readAllLines(file);
            for (int i = 0; i < lines.size(); i++) {
                writer.write(String.format("%-6d | %s\n", i + 1, lines.get(i)));
            }

        } catch (IOException e) {
            log("Ошибка чтения файла: " + file + " - " + e.getMessage());
        }
    }

    private void log(String message) {
        logCallback.accept(message);
    }
}