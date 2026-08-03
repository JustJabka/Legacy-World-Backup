package justjabka.legacy_world_backup.util;

import justjabka.legacy_world_backup.LegacyWorldBackup;
import net.minecraft.world.chunk.storage.RegionIo;
import net.modificationstation.stationapi.api.util.Util;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class WorldBackupUtil {
    public static void createBackup(File gameDir, String worldFolder) {
        RegionIo.flush();
        LegacyWorldBackup.LOGGER.info("Creating a backup of world \"{}\"...", worldFolder);

        File savesDir = new File(gameDir, "saves");
        File worldFile = new File(savesDir, worldFolder);
        File backupsDir = getBackupsDir(gameDir);

        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        File zipDestination = new File(backupsDir, worldFolder + "-" + timestamp + ".zip");

        if (zipDestination.exists()) {
            LegacyWorldBackup.LOGGER.warn("Backup with the same timestamp already exists. Skipping backing...");
            return;
        }

        try {
            Util.pack(worldFile.toPath(), zipDestination.toPath());
            LegacyWorldBackup.LOGGER.info("Backup successfully saved to {}", zipDestination.getPath());
        } catch (IOException e) {
            LegacyWorldBackup.LOGGER.error("Failed to create backup for {}", worldFolder, e);
        }
    }

    private static @NotNull File getBackupsDir(File gameDir) {
        File backupsDir = new File(gameDir, "backups");

        if (!backupsDir.exists()) {
            backupsDir.mkdirs();
        }

        return backupsDir;
    }
}
