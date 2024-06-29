package de.noviamc.noviaplotaddons.listeners;

import de.noviamc.noviaplotaddons.NoviaPlotAddons;
import de.noviamc.noviaplotaddons.models.PlotComponentType;
import de.noviamc.noviaplotaddons.utils.PlotComponentCategory;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.types.PermissionNode;
import net.luckperms.api.query.Flag;
import net.luckperms.api.query.QueryMode;
import net.luckperms.api.query.QueryOptions;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final NoviaPlotAddons plugin;

    public PlayerJoinListener(NoviaPlotAddons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        User luckPermsUser = this.plugin.getDeveloperAPI().getLuckPerms().getUserManager().getUser(player.getUniqueId());
        if(luckPermsUser != null) {
            for(PlotComponentCategory category : PlotComponentCategory.values()) {
                for(PlotComponentType componentType : this.plugin.getPlotComponentService().getComponentTypes().get(category)) {
                    if(luckPermsUser.getCachedData().permissionData().get(QueryOptions.builder(QueryMode.CONTEXTUAL).flag(Flag.RESOLVE_INHERITANCE, false).build()).checkPermission("noviamc.command.plotcustomizer.border." + componentType.getMaterial().name().toLowerCase()).asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.command.*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.command.plotcustomizer.*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.command.plotcustomizer.border.*").asBoolean()) {
                        this.plugin.getDeveloperAPI().getLuckPerms().getUserManager().modifyUser(player.getUniqueId(), user -> {
                            user.data().remove(PermissionNode.builder("noviamc.command.plotcustomizer.border." + componentType.getMaterial().name().toLowerCase()).build());
                            user.data().add(PermissionNode.builder("noviamc.command.plotaddons.border." + componentType.getMaterial().name().toLowerCase()).value(true).build());
                        });
                    }
                    if(luckPermsUser.getCachedData().permissionData().get(QueryOptions.builder(QueryMode.CONTEXTUAL).flag(Flag.RESOLVE_INHERITANCE, false).build()).checkPermission("noviamc.command.plotcustomizer.wall." + componentType.getMaterial().name().toLowerCase()).asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.command.*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.command.plotcustomizer.*").asBoolean() && !luckPermsUser.getCachedData().getPermissionData().checkPermission("noviamc.command.plotcustomizer.wall.*").asBoolean()) {
                        this.plugin.getDeveloperAPI().getLuckPerms().getUserManager().modifyUser(player.getUniqueId(), user -> {
                            user.data().remove(PermissionNode.builder("noviamc.command.plotcustomizer.wall." + componentType.getMaterial().name().toLowerCase()).build());
                            user.data().add(PermissionNode.builder("noviamc.command.plotaddons.wall." + componentType.getMaterial().name().toLowerCase()).value(true).build()) ;
                        });
                    }
                }
            }
        }
    }
}
