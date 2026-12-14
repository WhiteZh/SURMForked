import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class WeaponAimTimeModifier {
    private static final Double aimingTimeModificationCoefficient = 0.65;

    private static final Path ammunitionNdfPath = Path.of("GameData", "Generated", "Gameplay", "Gfx", "Ammunition.ndf");
    private static final Path ammunitionMissilesNdfPath = Path.of("GameData", "Generated", "Gameplay", "Gfx", "AmmunitionMissiles.ndf");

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

        var ammunitionNdfContent = Files.readAllLines(modRootPath.resolve(ammunitionNdfPath));
        var ammunitionMissilesNdfContent = Files.readAllLines(modRootPath.resolve(ammunitionMissilesNdfPath));

        modify(ammunitionNdfContent);
        modify(ammunitionMissilesNdfContent);

        Files.write(modRootPath.resolve(ammunitionNdfPath), ammunitionNdfContent);
        Files.write(modRootPath.resolve(ammunitionMissilesNdfPath), ammunitionMissilesNdfContent);
    }

    private static void modify(List<String> content) {
        for (int i = 0; i < content.size(); ++i) {
            var line = content.get(i);

            if (!line.startsWith("    AimingTime")) {
                continue;
            }

            var commentStartIndex = line.indexOf("//");
            if (commentStartIndex == -1) {
                commentStartIndex = line.length();
            }
            var commentLessLine = line.substring(0, commentStartIndex);
            var newLine = commentLessLine + " * " + aimingTimeModificationCoefficient;

            content.set(i, newLine);
        }
    }
}
