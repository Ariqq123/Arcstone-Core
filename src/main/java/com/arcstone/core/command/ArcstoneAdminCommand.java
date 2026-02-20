package com.arcstone.core.command;

import com.arcstone.core.ArcstoneCorePlugin;
import com.arcstone.core.config.ToggleOption;
import com.arcstone.core.gui.AdminToggleGui;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class ArcstoneAdminCommand implements CommandExecutor, TabCompleter {
    private final ArcstoneCorePlugin plugin;
    private final AdminToggleGui adminToggleGui;

    public ArcstoneAdminCommand(ArcstoneCorePlugin plugin, AdminToggleGui adminToggleGui) {
        this.plugin = plugin;
        this.adminToggleGui = adminToggleGui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("arcstonecore.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> {
                plugin.reloadPluginSettings();
                sender.sendMessage(ChatColor.GREEN + "ArcstoneCore config reloaded.");
                return true;
            }
            case "gui" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can open the GUI.");
                    return true;
                }
                adminToggleGui.open(player);
                return true;
            }
            case "toggle" -> {
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /" + label + " toggle <protection|sharpness|fire-aspect|mace|villager-mending|fishing-mending> [on|off]");
                    return true;
                }

                ToggleOption option = ToggleOption.fromInput(args[1]);
                if (option == null) {
                    sender.sendMessage(ChatColor.RED + "Unknown option. Use: protection, sharpness, fire-aspect, mace, villager-mending, fishing-mending");
                    return true;
                }

                Boolean targetState = args.length >= 3 ? parseBoolean(args[2]) : null;
                if (args.length >= 3 && targetState == null) {
                    sender.sendMessage(ChatColor.RED + "Use on/off for toggle state.");
                    return true;
                }

                boolean newValue = targetState != null ? targetState : !plugin.isOptionEnabled(option);
                plugin.setOption(option, newValue);

                sender.sendMessage(
                        ChatColor.YELLOW
                                + option.getDisplayName()
                                + ChatColor.GRAY
                                + " is now "
                                + (newValue ? ChatColor.GREEN + "ENABLED" : ChatColor.RED + "DISABLED")
                                + ChatColor.GRAY
                                + "."
                );
                return true;
            }
            default -> {
                sendUsage(sender, label);
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("arcstonecore.admin")) {
            return List.of();
        }

        if (args.length == 1) {
            return filter(List.of("reload", "gui", "toggle"), args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("toggle")) {
            return filter(List.of("protection", "sharpness", "fire-aspect", "mace", "villager-mending", "fishing-mending"), args[1]);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("toggle")) {
            return filter(List.of("on", "off"), args[2]);
        }

        return List.of();
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage(ChatColor.YELLOW + "ArcstoneCore commands:");
        sender.sendMessage(ChatColor.GRAY + "/" + label + " reload");
        sender.sendMessage(ChatColor.GRAY + "/" + label + " gui");
        sender.sendMessage(ChatColor.GRAY + "/" + label + " toggle <protection|sharpness|fire-aspect|mace|villager-mending|fishing-mending> [on|off]");
    }

    private Boolean parseBoolean(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "on", "true", "enable", "enabled" -> Boolean.TRUE;
            case "off", "false", "disable", "disabled" -> Boolean.FALSE;
            default -> null;
        };
    }

    private List<String> filter(List<String> source, String query) {
        String lower = query.toLowerCase(Locale.ROOT);
        return source.stream()
                .filter(entry -> entry.toLowerCase(Locale.ROOT).startsWith(lower))
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
