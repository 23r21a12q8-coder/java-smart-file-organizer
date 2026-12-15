import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Smart File Organizer
 *
 * Intermediate Java console project demonstrating file handling, collections,
 * enums, streams, exception handling, and safe file operations.
 *
 * Compile: javac SmartFileOrganizer.java
 * Run:     java SmartFileOrganizer
 */
public class SmartFileOrganizer {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final String OUTPUT_FOLDER = "Organized";

    private enum Category {
        DOCUMENTS("Documents"),
        IMAGES("Images"),
        VIDEOS("Videos"),
        AUDIO("Audio"),
        ARCHIVES("Archives"),
        CODE("Code"),
        OTHERS("Others");

        private final String folderName;

        Category(String folderName) {
            this.folderName = folderName;
        }

        String folderName() {
            return folderName;
        }
    }

    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("       SMART FILE ORGANIZER");
        System.out.println("================================");

        Path source = askForDirectory();
        if (source == null) {
            System.out.println("No valid folder selected. Exiting.");
            return;
        }

        boolean running = true;
        while (running) {
            printMenu(source);
            int choice = readInteger("Choose an option: ");

            switch (choice) {
                case 1 -> preview(source);
                case 2 -> organize(source, false);
                case 3 -> organize(source, true);
                case 4 -> showCategoryRules();
                case 0 -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Please choose one of the listed options.");
            }
        }
        INPUT.close();
    }

    private static Path askForDirectory() {
        while (true) {
            System.out.print("Enter the folder path to organize: ");
            String rawPath = INPUT.nextLine().trim().replace("\"", "");
            if (rawPath.isEmpty()) {
                System.out.println("The path cannot be empty.");
                continue;
            }

            try {
                Path path = Path.of(rawPath).toAbsolutePath().normalize();
                if (Files.isDirectory(path) && Files.isReadable(path)) {
                    return path;
                }
                System.out.println("That folder does not exist or cannot be read. Try again.");
            } catch (InvalidPathException | SecurityException ex) {
                System.out.println("The folder path is not valid. Try again.");
            }
        }
    }

    private static void printMenu(Path source) {
        System.out.println("\nSelected folder: " + source);
        System.out.println("1. Preview how files will be grouped");
        System.out.println("2. Organize files (move into folders)");
        System.out.println("3. Organize files (copy into folders; keep originals)");
        System.out.println("4. View file-category rules");
        System.out.println("0. Exit");
    }

    private static List<Path> getTopLevelFiles(Path source) throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(source)) {
            for (Path item : stream) {
                if (Files.isRegularFile(item) && Files.isReadable(item)) {
                    files.add(item);
                }
            }
        }
        files.sort(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)));
        return files;
    }

    private static void preview(Path source) {
        try {
            List<Path> files = getTopLevelFiles(source);
            if (files.isEmpty()) {
                System.out.println("No readable files found directly inside this folder.");
                return;
            }

            System.out.println("\nPreview (no files will be changed):");
            for (Path file : files) {
                Category category = categoryFor(file);
                System.out.printf("%-32s -> %s%n",
                        shorten(file.getFileName().toString(), 32), category.folderName());
            }
            System.out.println("Total files: " + files.size());
        } catch (IOException ex) {
            System.out.println("Could not read the folder: " + ex.getMessage());
        }
    }

    private static void organize(Path source, boolean copyInsteadOfMove) {
        try {
            List<Path> files = getTopLevelFiles(source);
            if (files.isEmpty()) {
                System.out.println("No readable files found to organize.");
                return;
            }

            String operation = copyInsteadOfMove ? "copy" : "move";
            System.out.printf("This will %s %d file(s) into category folders.%n", operation, files.size());
            System.out.print("Continue? (Y/N): ");
            String confirmation = INPUT.nextLine().trim();

            if (!confirmation.equalsIgnoreCase("Y")) {
                System.out.println("Operation cancelled. No files were changed.");
                return;
            }

            int completed = 0;
            int failed = 0;

            for (Path file : files) {
                try {
                    Category category = categoryFor(file);
                    Path destinationDirectory = source.resolve(OUTPUT_FOLDER).resolve(category.folderName());
                    Files.createDirectories(destinationDirectory);

                    Path destination = uniqueDestination(destinationDirectory, file.getFileName().toString());

                    if (copyInsteadOfMove) {
                        Files.copy(file, destination, StandardCopyOption.COPY_ATTRIBUTES);
                    } else {
                        Files.move(file, destination);
                    }

                    System.out.println("Done: " + file.getFileName() + " -> "
                            + OUTPUT_FOLDER + "/" + category.folderName());
                    completed++;
                } catch (IOException | SecurityException ex) {
                    System.out.println("Skipped " + file.getFileName() + ": " + ex.getMessage());
                    failed++;
                }
            }

            System.out.printf("%nFinished. Successful: %d | Failed: %d%n", completed, failed);
            if (copyInsteadOfMove) {
                System.out.println("Original files were kept in the selected folder.");
            } else {
                System.out.println("Files were moved from the selected folder.");
            }
        } catch (IOException ex) {
            System.out.println("Could not access the selected folder: " + ex.getMessage());
        }
    }

    private static Path uniqueDestination(Path directory, String fileName) {
        Path candidate = directory.resolve(fileName);
        if (!Files.exists(candidate)) {
            return candidate;
        }

        String extension = "";
        String baseName = fileName;
        int dot = fileName.lastIndexOf('.');
        if (dot > 0) {
            baseName = fileName.substring(0, dot);
            extension = fileName.substring(dot);
        }

        int counter = 1;
        do {
            candidate = directory.resolve(baseName + " (" + counter + ")" + extension);
            counter++;
        } while (Files.exists(candidate));

        return candidate;
    }

    private static Category categoryFor(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String extension = dot >= 0 ? name.substring(dot + 1).toLowerCase(Locale.ROOT) : "";

        return switch (extension) {
            case "pdf", "doc", "docx", "txt", "rtf", "odt", "xls", "xlsx",
                 "ppt", "pptx", "csv" -> Category.DOCUMENTS;
            case "jpg", "jpeg", "png", "gif", "bmp", "svg", "webp", "tif", "tiff" -> Category.IMAGES;
            case "mp4", "mkv", "mov", "avi", "wmv", "webm" -> Category.VIDEOS;
            case "mp3", "wav", "aac", "flac", "m4a", "ogg" -> Category.AUDIO;
            case "zip", "rar", "7z", "tar", "gz" -> Category.ARCHIVES;
            case "java", "py", "js", "ts", "html", "css", "cpp", "c", "h",
                 "sql", "json", "xml", "yml", "yaml", "php" -> Category.CODE;
            default -> Category.OTHERS;
        };
    }

    private static void showCategoryRules() {
        System.out.println("\nFile categories:");
        System.out.println("Documents: PDF, Word, text, Excel, PowerPoint and CSV files");
        System.out.println("Images: JPG, PNG, GIF, SVG, WEBP and related image files");
        System.out.println("Videos: MP4, MKV, MOV, AVI and related video files");
        System.out.println("Audio: MP3, WAV, AAC, FLAC and related audio files");
        System.out.println("Archives: ZIP, RAR, 7Z, TAR and GZ files");
        System.out.println("Code: Java, Python, JavaScript, HTML, CSS, SQL, JSON and more");
        System.out.println("Others: files with extensions not included above");
    }

    private static int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private static String shorten(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }

}
