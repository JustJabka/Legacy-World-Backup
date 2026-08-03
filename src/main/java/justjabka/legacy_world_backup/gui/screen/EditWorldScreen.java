package justjabka.legacy_world_backup.gui.screen;

import justjabka.legacy_world_backup.util.WorldBackupUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.modificationstation.stationapi.api.client.event.gui.screen.EditWorldScreenEvent;
import net.modificationstation.stationapi.api.client.gui.widget.ButtonWidgetDetachedContext;
import net.modificationstation.stationapi.api.event.mod.InitEvent;
import net.modificationstation.stationapi.api.mod.entrypoint.Entrypoint;
import net.modificationstation.stationapi.api.mod.entrypoint.EntrypointManager;
import net.modificationstation.stationapi.api.mod.entrypoint.EventBusPolicy;
import net.modificationstation.stationapi.mixin.vanillafix.client.ScreenAccessor;

import java.lang.invoke.MethodHandles;

import static net.mine_diver.unsafeevents.listener.ListenerPriority.LOW;

@Environment(EnvType.CLIENT)
@Entrypoint(eventBus = @EventBusPolicy(registerInstance = false))
@EventListener(phase = InitEvent.PRE_INIT_PHASE)
public final class EditWorldScreen {
    static {
        EntrypointManager.registerLookup(MethodHandles.lookup());
    }

    private static final String TITLE_BACKUP_KEY = "title.legacy_world_backup.backup";
    private static final String PROGRESS_CREATING_KEY = "progress.legacy_world_backup.creating";
    private static final String PROGRESS_SUBTEXT_KEY = "progress.legacy_world_backup.subtext";

    @EventListener(priority = LOW)
    private static void registerBackupButton(EditWorldScreenEvent.ScrollableButtonContextRegister event) {
        event.contexts.add(screen -> new ButtonWidgetDetachedContext(
                id -> new ButtonWidget(id, 0, 0, I18n.getTranslation(TITLE_BACKUP_KEY)),
                button -> {
                    Minecraft mc = ((ScreenAccessor) screen).getMinecraft();

                    String saveName = screen.worldData.getSaveName();

                    mc.progressRenderer.progressStart(I18n.getTranslation(PROGRESS_CREATING_KEY, saveName));
                    mc.progressRenderer.progressStage(I18n.getTranslation(PROGRESS_SUBTEXT_KEY));

                    WorldBackupUtil.createBackup(Minecraft.getRunDirectory(), saveName);
                }
        ));
    }
}
