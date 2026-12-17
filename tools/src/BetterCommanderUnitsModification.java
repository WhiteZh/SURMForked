import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class BetterCommanderUnitsModification {
    private static final Path divisionRulesNdfPath = Path.of("GameData", "Generated", "Gameplay", "Decks", "DivisionRules.ndf");

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    String.format(
                            "expected 1 argument (mod root). provided %d",
                            args.length
                    )
            );
        }

        var modRootPath = Path.of(args[0]);

        var ammunitionNdfContent = Files.readAllLines(modRootPath.resolve(divisionRulesNdfPath));

        modify(ammunitionNdfContent);

        Files.write(modRootPath.resolve(divisionRulesNdfPath), ammunitionNdfContent);
    }

    private static void modify(List<String> content) {
        for (int i = 0; i < content.size(); ++i) {
            var line = content.get(i);

            if (!line.startsWith("            NumberOfUnitInPackXPMultiplier = [0.0, 1.0, 0.0, 0.0]")) {
                continue;
            }

            var prevLine = content.get(i - 1);
            if (!prevLine.startsWith("            NumberOfUnitInPack = 1")) {
                continue;
            }

            content.set(i - 1,
                    "            NumberOfUnitInPack = 2");
            content.set(i,
                    "            NumberOfUnitInPackXPMultiplier = [0.0, 1.0, 0.5, 0.0]");
        }
    }
}
