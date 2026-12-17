import descriptor.*;
import util.BatchedReplacementManager;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;

public class UnitVisibilityModifier {
    private static final Path tacticalUnitsRelativePath =
            Path.of("GameData", "Generated", "Gameplay", "TacticalUnits.ndf");
    private static final Path baseZipPath = Path.of("base.zip");

    private static final Map<String, String> aliasUnitNames = Map.<String, String>ofEntries(
            // forward observers
            Map.entry("Descriptor_Unit_FO_ESP", "Descriptor_Unit_Scout_ESP"),
            Map.entry("Descriptor_Unit_FO_BCo_M110_UK", "Descriptor_Unit_Scout_UK"),
            Map.entry("Descriptor_Unit_BCo_FO_M110_US", "Descriptor_Unit_Scout_US"),
            Map.entry("Descriptor_Unit_FO_BCO_NL", "Descriptor_Unit_Scout_NL"),
            Map.entry("Descriptor_Unit_FO_122_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_BCo_FO_US", "Descriptor_Unit_Scout_US"),
            Map.entry("Descriptor_Unit_FO_152_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_BCo_M110_RFA", "Descriptor_Unit_Scout_RFA"),
            Map.entry("Descriptor_Unit_FO_110_NL", "Descriptor_Unit_Scout_NL"),
            Map.entry("Descriptor_Unit_FO_BCo_M270_UK", "Descriptor_Unit_Scout_UK"),
            Map.entry("Descriptor_Unit_airborne_FO_FR", "Descriptor_Unit_Scout_FR"),
            Map.entry("Descriptor_Unit_FO_DDR", "Descriptor_Unit_Scout_DDR"),
            Map.entry("Descriptor_Unit_FO_BCo_RFA", "Descriptor_Unit_Scout_RFA"),
            Map.entry("Descriptor_Unit_FO_BM21_DDR", "Descriptor_Unit_Scout_DDR"),
            Map.entry("Descriptor_Unit_FO_152_POL", "Descriptor_Unit_Scout_POL"),
            Map.entry("Descriptor_Unit_FO_BCo_MLRS_RFA", "Descriptor_Unit_Scout_RFA"),
            Map.entry("Descriptor_Unit_FO_105_UK", "Descriptor_Unit_Scout_UK"),
            Map.entry("Descriptor_Unit_FO_122_DDR", "Descriptor_Unit_Scout_DDR"),
            Map.entry("Descriptor_Unit_FO_BCo_Heavy_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_BM21_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_BCo_POL", "Descriptor_Unit_Scout_POL"),
            Map.entry("Descriptor_Unit_FO_BN_ESP", "Descriptor_Unit_Scout_ESP"),
            Map.entry("Descriptor_Unit_FO_BCo_UK", "Descriptor_Unit_Scout_UK"),
            Map.entry("Descriptor_Unit_FO_BCo_FR", "Descriptor_Unit_Scout_FR"),
            Map.entry("Descriptor_Unit_FO_NGF_USMC_US", "Descriptor_Unit_Scout_USMC_US"),
            Map.entry("Descriptor_Unit_FO_NL", "Descriptor_Unit_Scout_NL"),
            Map.entry("Descriptor_Unit_FO_RFA", "Descriptor_Unit_Scout_RFA"),
            Map.entry("Descriptor_Unit_FO_BCo_BM30_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_UK", "Descriptor_Unit_Scout_UK"),
            Map.entry("Descriptor_Unit_FO_BCo_2pz_RFA", "Descriptor_Unit_Scout_RFA"),
            Map.entry("Descriptor_Unit_FO_BCo_AB_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_CCo_FO_US", "Descriptor_Unit_Scout_US"),
            Map.entry("Descriptor_Unit_FO_POL", "Descriptor_Unit_Scout_POL"),
            Map.entry("Descriptor_Unit_airborne_FO_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_152_DDR", "Descriptor_Unit_Scout_DDR"),
            Map.entry("Descriptor_Unit_FO_CAN", "Descriptor_Unit_Scout_CAN"),
            Map.entry("Descriptor_Unit_FO_TCH", "Descriptor_Unit_Scout_TCH"),
            Map.entry("Descriptor_Unit_FO_BCo_BEL", "Descriptor_Unit_Scout_BEL"),
            Map.entry("Descriptor_Unit_FO_BN_CAN", "Descriptor_Unit_Scout_CAN"),
            Map.entry("Descriptor_Unit_FO_BN_TCH", "Descriptor_Unit_Scout_TCH"),
            Map.entry("Descriptor_Unit_FO_krasnopol_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_BCo_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_BCo_203_BEL", "Descriptor_Unit_Scout_BEL"),
            Map.entry("Descriptor_Unit_FO_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_122_POL", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_BCo_DDR", "Descriptor_Unit_Scout_DDR"),
            Map.entry("Descriptor_Unit_FO_130_DDR", "Descriptor_Unit_Scout_DDR"),
            Map.entry("Descriptor_Unit_FO_BCo_203_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_FO_152_TCH", "Descriptor_Unit_Scout_TCH"),
            Map.entry("Descriptor_Unit_FO_BEL", "Descriptor_Unit_Scout_BEL"),
            Map.entry("Descriptor_Unit_BCo_FO_M270_US", "Descriptor_Unit_Scout_US"),
            Map.entry("Descriptor_Unit_FO_BCo_BM27_SOV", "Descriptor_Unit_Scout_SOV"),
            Map.entry("Descriptor_Unit_Airborne_CCo_FO_US", "Descriptor_Unit_Scout_US"),
            Map.entry("Descriptor_Unit_FO_NGF_Naval_SOV", "Descriptor_Unit_Scout_SOV"),

            // transport variants
            Map.entry("Descriptor_Unit_81mm_mortar_US_non_para", "Descriptor_Unit_81mm_mortar_US"),

            // commander variants
            Map.entry("Descriptor_Unit_T72S_CMD_TCH", "Descriptor_Unit_T72M1_CMD_TCH"),
            Map.entry("Descriptor_Unit_FV4201_Chieftain_Mk6_CMD_UK", "Descriptor_Unit_FV4201_Chieftain_Mk11_CMD_UK"),
            Map.entry("Descriptor_Unit_T72S_CMD_DDR", "Descriptor_Unit_T72M1_CMD_DDR"),
            Map.entry("Descriptor_Unit_Challenger_1_Mk3_CMD_UK", "Descriptor_Unit_Challenger_1_Mk1_CMD_UK"),
            Map.entry("Descriptor_Unit_FV101_Scorpion_para_CMD_BEL", "Descriptor_Unit_KanJagdPanzer_BEL"),
            Map.entry("Descriptor_Unit_FV107_Scimitar_para_CMD_BEL", "Descriptor_Unit_KanJagdPanzer_BEL"),
            Map.entry("Descriptor_Unit_M1A1_Abrams_CMD_cav_US", "Descriptor_Unit_M1A1_Abrams_CMD_US"),
            Map.entry("Descriptor_Unit_FV4201_Chieftain_Mk9_CMD_UK", "Descriptor_Unit_FV4201_Chieftain_Mk11_CMD_UK"),
            Map.entry("Descriptor_Unit_T72M1_Wilk_CMD_POL", "Descriptor_Unit_T72M1_CMD_POL"),
            Map.entry("Descriptor_Unit_Leopard_1A1A2_CMD_RFA", "Descriptor_Unit_Leopard_1A1_CMD_RFA"),
            Map.entry("Descriptor_Unit_AMX_13_90mm_CMD_FR", "Descriptor_Unit_AMX_13_75mm_CMD_FR"),

            // unique units
            Map.entry("Descriptor_Unit_Vysadkari_PLT_TCH", "Descriptor_Unit_Vysadkari_TCH"),
            Map.entry("Descriptor_Unit_Naval_Rifle_PltHQ_POL", "Descriptor_Unit_Naval_Rifle_POL"),
            Map.entry("Descriptor_Unit_Plt_HQ_NG_US", "Descriptor_Unit_Airborne_Engineers_US"),
            Map.entry("Descriptor_Unit_Light_Inf_Plt_HQ_US", "Descriptor_Unit_Airborne_Engineers_US"),
            Map.entry("Descriptor_Unit_T80U_K5_SOV", "Descriptor_Unit_T80UD_SOV"),
            Map.entry("Descriptor_Unit_BGS_Gruppe_RFA", "Descriptor_Unit_Feldgendarmerie_RFA"),
            Map.entry("Descriptor_Unit_BGS_Ziel_RFA", "Descriptor_Unit_Feldgendarmerie_RFA"),

            // vanilla override
            Map.entry("Descriptor_Unit_BGS_RFA", "Descriptor_Unit_Feldgendarmerie_RFA")
    );

    private static final Set<String> blacklistedUnits = Set.of(
            "Descriptor_Unit_Commandos_Para_CMD_POL",
            "Descriptor_Unit_Howz_M46_130mm_POL",
            "Descriptor_Unit_M106A1_HOWZ_DK",
            "Descriptor_Unit_Mi_8MT_POL",
            "Descriptor_Unit_OT_65_CMD_POL",
            "Descriptor_Unit_DCA_AZP_S60_Reserve_SOV",
            "Descriptor_Unit_Mi_24P_TCH",
            "Descriptor_Unit_F4F_Phantom_II_RKT1_RFA",
            "Descriptor_Unit_Leopard_2A1_NL",
            "Descriptor_Unit_BTR_60_PA_DDR",
            "Descriptor_Unit_M38A1_MP_NL",
            "Descriptor_Unit_BMP_1P_reco_POL",
            "Descriptor_Unit_BDX_Mortar_81_BEL",
            "Descriptor_Unit_Mi_26_trans_SOV",
            "Descriptor_Unit_Engineers_Geb_RFA_RFA",
            "Descriptor_Unit_Alouette_III_trans_DK",
            "Descriptor_Unit_DCA_ZU_23_2_Reserve_SOV",
            "Descriptor_Unit_HMGteam_AGS17_POL",
            "Descriptor_Unit_F4_Phantom_GR2_NPLM_UK",
            "Descriptor_Unit_F4C_Phantom_II_CLU_ESP",
            "Descriptor_Unit_Mi_6_trans_SOV",
            "Descriptor_Unit_Star_266_trans_POL",
            "Descriptor_Unit_Marder_Roland_2_capture_DDR",
            "Descriptor_Unit_CGage_V150_Commando_US",

            // excluded from FORK version
            "Descriptor_Unit_Chasseurs_Appui_FR"
    );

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
            if (blacklistedUnits.contains(key)) {
                continue;
            }

            var aliasKey = aliasUnitNames.getOrDefault(key, key);
            if (!warnoTacticalUnits.containsKey(aliasKey)) {
                System.out.println("SURM unique unit: " + key);
                continue;
            }

            var surmUnit = surmTacticalUnits.get(key);
            var warnoUnit = warnoTacticalUnits.get(aliasKey);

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
            if (surmUnit.getSubDescriptor(TAirplaneModuleDescriptorView.class).isPresent()) {
                try {
                    surmUnit.getSubDescriptor(TAirplaneModuleDescriptorView.class).get().replaceWith(
                            warnoUnit.getSubDescriptor(TAirplaneModuleDescriptorView.class).get()
                    );
                } catch (UnsupportedOperationException e) {
                    surmUnit.getSubDescriptor(TAirplaneModuleDescriptorView.class).get().registerBatchReplacementWith(
                            warnoUnit.getSubDescriptor(TAirplaneModuleDescriptorView.class).get(),
                            batchedReplacementManager
                    );
                }
            }
//            try {
//                surmUnit.getSubDescriptor(TProductionModuleDescriptorView.class).get().replaceWith(
//                        warnoUnit.getSubDescriptor(TProductionModuleDescriptorView.class).get()
//                );
//            } catch (UnsupportedOperationException e) {
//                surmUnit.getSubDescriptor(TProductionModuleDescriptorView.class).get().registerBatchReplacementWith(
//                        warnoUnit.getSubDescriptor(TProductionModuleDescriptorView.class).get(),
//                        batchedReplacementManager
//                );
//            }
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
