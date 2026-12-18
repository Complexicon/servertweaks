package dev.cmplx.servertweaks.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import dev.cmplx.servertweaks.PlaytimeTracker;
import dev.cmplx.servertweaks.utils.Keys;
import dev.cmplx.servertweaks.utils.Persistent;
import dev.cmplx.servertweaks.utils.Util;

public class AfkCommand implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (!(sender instanceof Player p)) {
			sender.sendMessage("Only players can run this command !");
			return false;
		}

		if (args.length == 1 && args[0].equals("toggle")) {
			
			if(Persistent.getBool(p, Keys.STOP_AUTO_AFK)) {
				Persistent.set(p, Keys.STOP_AUTO_AFK, false);
				p.sendMessage(Util.fixColor("&aAuto AFK Enabled"));
			} else {
				p.sendMessage(Util.fixColor("&cAuto AFK Disabled"));
				Persistent.set(p, Keys.STOP_AUTO_AFK, true);
			}

			return true;
		}

		if (PlaytimeTracker.isAFK(p)) {
			PlaytimeTracker.unAFK(p);
		} else {
			PlaytimeTracker.setAFK(p);
		}

		return true;

	}

}
