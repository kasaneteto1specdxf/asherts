package com.example.auratrainer;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class FriendsCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "friends";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/friends <add|remove|list|clear> [name]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "add", "remove", "list", "clear") : null;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        // Имена мобов могут содержать пробелы: Armor Stand
        String name = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();

        if (action.equals("add") && !name.isEmpty()) {
            reply(sender, FriendManager.add(name) ? "Added: " + name : "Already a friend: " + name);
        } else if (action.equals("remove") && !name.isEmpty()) {
            reply(sender, FriendManager.remove(name) ? "Removed: " + name : "Not found: " + name);
        } else if (action.equals("list")) {
            reply(sender, "Friends (" + FriendManager.getFriends().size() + "): "
                    + String.join(", ", FriendManager.getFriends()));
        } else if (action.equals("clear")) {
            FriendManager.clear();
            reply(sender, "Friend list cleared");
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static void reply(ICommandSender sender, String text) {
        sender.addChatMessage(new ChatComponentText(text));
    }
}
