package ImageEX.ImageModel.cli;

import java.io.File;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import ImageEX.ImageModel.Controller.ProcessingMode;
import ImageEX.ImageModel.service.ImageService;

@Component
public class CommandLineRunnerImpl implements CommandLineRunner {

    private final ImageService imageService;

    public CommandLineRunnerImpl(ImageService imageService) {
        this.imageService = imageService;
    }

    @Override
    public void run(String... args) throws Exception {

        System.out.println("CLI started. Type 'exit' to quit.");

        Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .build();

        LineReader reader = LineReaderBuilder.builder()
                .terminal(terminal)
                .build();

        while (true) {
            String input = reader.readLine("::-:: ");

            if (input == null || input.trim().equalsIgnoreCase("exit")) break;

            try {
                String[] parts = input.split(" ", 4);

                if (parts.length == 0 || parts[0].isBlank()) {
                    System.out.println("Enter a command");
                    continue;
                }

                if (parts[0].equalsIgnoreCase("upload")) {

                    if (parts.length < 4) {
                        System.out.println("Usage: upload <path> <filter1,filter2,...> <individual|chain>");
                        continue;
                    }

                    String path = parts[1];
                    String[] filters = parts[2].split(",");

                    ProcessingMode mode;
                    try {
                        mode = ProcessingMode.from(parts[3]);
                    } catch (Exception e) {
                        System.out.println("Invalid mode. Use: individual or chain");
                        continue;
                    }

                    imageService.processAndUpload(new File(path), filters, mode);

                }
                else if (parts[0].equalsIgnoreCase("list")) {

                    imageService.listImages();

                }
                else if (parts[0].equalsIgnoreCase("delete")) {

                    if (parts.length < 2) {
                        System.out.println("Usage: delete <imageId>");
                        continue;
                    }

                    imageService.delete(parts[1]);

                }
                else if (parts[0].equalsIgnoreCase("filters")) {

                    System.out.println("Available: grayscale, invert, blur, sharpen");

                }
                else if (parts[0].equalsIgnoreCase("help")) {

                    System.out.println("""
            Commands:
            upload <path> <filters> <individual|chain>
            list
            delete <imageId>
            filters
            help
            """);

                }
                else {

                    System.out.println("Unknown command. Type 'help'");

                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}