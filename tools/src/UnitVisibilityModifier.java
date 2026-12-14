import descriptor.TEntityDescriptorView;
import descriptor.TScannerConfigurationDescriptorView;
import descriptor.TVisibilityModuleDescriptorView;
import util.BatchedReplacementManager;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.zip.ZipFile;

public class UnitVisibilityModifier {
    private static final Path tacticalUnitsRelativePath =
            Path.of("GameData", "Generated", "Gameplay", "TacticalUnits.ndf");
    private static final Path baseZipPath = Path.of("base.zip");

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

        var surmTacticalUnitsSource = readSurmTacticalUnits(modRootPath);
        var warnoTactiaclUnitsSource = readWarnoTacticalUnits(modRootPath);

        var surmTacticalUnits = parseFile(surmTacticalUnitsSource);
        var warnoTacticalUnits = parseFile(warnoTactiaclUnitsSource);

        var surmSourceBatchedReplacementManager = new BatchedReplacementManager(surmTacticalUnitsSource);

        merge(surmTacticalUnits, warnoTacticalUnits, surmSourceBatchedReplacementManager);

        var output = surmSourceBatchedReplacementManager.make();

        Files.write(modRootPath.resolve(tacticalUnitsRelativePath), output);
    }

    private static void merge(
            HashMap<String, TEntityDescriptorView> surmTacticalUnits,
            HashMap<String, TEntityDescriptorView> warnoTacticalUnits,
            BatchedReplacementManager batchedReplacementManager
    ) {
        for (var key : surmTacticalUnits.keySet()) {
            if (!warnoTacticalUnits.containsKey(key)) {
                System.out.println("SURM unique unit: " + key);
                continue;
            }

            var surmUnit = surmTacticalUnits.get(key);
            var warnoUnit = warnoTacticalUnits.get(key);

            try {
                surmUnit.getSubDescriptor(TScannerConfigurationDescriptorView.class).get().replaceWith(
                        warnoUnit.getSubDescriptor(TScannerConfigurationDescriptorView.class).get()
                );
            } catch (UnsupportedOperationException e) {
                surmUnit.getSubDescriptor(TScannerConfigurationDescriptorView.class).get().registerBatchReplacementWith(
                        warnoUnit.getSubDescriptor(TScannerConfigurationDescriptorView.class).get(),
                        batchedReplacementManager
                );
            }
            try {
                surmUnit.getSubDescriptor(TVisibilityModuleDescriptorView.class).get().replaceWith(
                        warnoUnit.getSubDescriptor(TVisibilityModuleDescriptorView.class).get()
                );
            } catch (UnsupportedOperationException e) {
                surmUnit.getSubDescriptor(TVisibilityModuleDescriptorView.class).get().registerBatchReplacementWith(
                        warnoUnit.getSubDescriptor(TVisibilityModuleDescriptorView.class).get(),
                        batchedReplacementManager
                );
            }
        }
    }

    private static List<String> readAllLines(InputStream inputStream) {
        var bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        return bufferedReader.lines().toList();
    }

    private static List<String> readSurmTacticalUnits(Path modRootPath) throws IOException {
        var file = modRootPath.resolve(tacticalUnitsRelativePath).toFile();
        try (var inputStream = new FileInputStream(file)) {
            return readAllLines(inputStream);
        }
    }

    private static List<String> readWarnoTacticalUnits(Path modRootPath) throws IOException {
        try (var zipFile = new ZipFile(modRootPath.resolve(baseZipPath).toFile())) {
            var inputStream = zipFile.getInputStream(zipFile.getEntry(tacticalUnitsRelativePath.toString().replace('\\', '/')));
            return readAllLines(inputStream);
        }
    }

    private static HashMap<String, TEntityDescriptorView> parseFile(List<String> source) {
        var res = new HashMap<String, TEntityDescriptorView>();

        int unitStartLine = 0;
        String unitName = null;
        for (int i = 0; i < source.size(); ++i) {
            var lineNumber = i + 1;
            var line = source.get(i);

            if (line.startsWith("export")) {
                unitStartLine = lineNumber;
                unitName = line.split("\\s+", 3)[1];
            } else if (line.startsWith(")") && unitStartLine > 0) {
                res.put(unitName, new TEntityDescriptorView(source, unitStartLine, lineNumber, unitName));
                unitStartLine = 0;
                unitName = null;
            }
        }
        if (unitStartLine != 0) {
            throw new AssertionError("unitStartLine is not 0 at the end of file");
        }

        return res;
    }
}
