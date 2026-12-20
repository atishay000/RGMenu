package com.rgmenu;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.EventPriority;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerCommandPreprocessEvent;
import cn.nukkit.event.player.PlayerFormRespondedEvent;
import cn.nukkit.form.element.ElementButton;
import cn.nukkit.form.element.ElementDropdown;
import cn.nukkit.form.element.ElementInput;
import cn.nukkit.form.response.FormResponseCustom;
import cn.nukkit.form.response.FormResponseSimple;
import cn.nukkit.form.window.FormWindowCustom;
import cn.nukkit.form.window.FormWindowSimple;
import cn.nukkit.plugin.PluginBase;

import java.util.Arrays;

public class Main extends PluginBase implements Listener {

    private static final int MAIN_MENU = 77401;
    private static final int CREATE_MENU = 77402;
    private static final int ADD_MEMBER_MENU = 77403;
    private static final int REMOVE_MEMBER_MENU = 77404;
    private static final int FLAG_MENU = 77405;
    private static final int DELETE_MENU = 77406;

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(this, this);
        this.getLogger().info("§aRGMenu (ModsCraft Style) Enabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player && command.getName().equalsIgnoreCase("rgmenu")) {
            openMainMenu((Player) sender);
            return true;
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String msg = event.getMessage().trim().toLowerCase();
        if (msg.equals("/rg") || msg.equals("/region")) {
            event.setCancelled(true);
            openMainMenu(event.getPlayer());
        }
    }

    public void openMainMenu(Player player) {
        FormWindowSimple form = new FormWindowSimple(
                "§l§6Region Protection Menu",
                "§7Apne ghar aur area ko protect karne ke liye neeche option chunein:"
        );
        form.addButton(new ElementButton("§a§lSet Pos 1\n§r§8Pehla corner select karein"));
        form.addButton(new ElementButton("§a§lSet Pos 2\n§r§8Doosra corner select karein"));
        form.addButton(new ElementButton("§2§lCreate Region\n§r§8Naya region banayein"));
        form.addButton(new ElementButton("§b§lAdd Member\n§r§8Friend ko access dein"));
        form.addButton(new ElementButton("§6§lRemove Member\n§r§8Player ka access hatayein"));
        form.addButton(new ElementButton("§d§lRegion Flags\n§r§8PvP, Chest, Use settings"));
        form.addButton(new ElementButton("§e§lMy Regions\n§r§8Apne regions ki list dekhein"));
        form.addButton(new ElementButton("§c§lDelete Region\n§r§8Region hatayein"));
        player.showFormWindow(form, MAIN_MENU);
    }

    private void openCreateMenu(Player player) {
        FormWindowCustom form = new FormWindowCustom("§l§2Create New Region");
        form.addElement(new ElementInput("§fRegion ka naam likhein:", "example: myhouse"));
        player.showFormWindow(form, CREATE_MENU);
    }

    private void openAddMemberMenu(Player player) {
        FormWindowCustom form = new FormWindowCustom("§l§bAdd Member to Region");
        form.addElement(new ElementInput("§fRegion ka naam:", "myhouse"));
        form.addElement(new ElementInput("§fPlayer ka naam:", "Steve"));
        player.showFormWindow(form, ADD_MEMBER_MENU);
    }

    private void openRemoveMemberMenu(Player player) {
        FormWindowCustom form = new FormWindowCustom("§l§6Remove Member from Region");
        form.addElement(new ElementInput("§fRegion ka naam:", "myhouse"));
        form.addElement(new ElementInput("§fPlayer ka naam:", "Steve"));
        player.showFormWindow(form, REMOVE_MEMBER_MENU);
    }

    private void openFlagMenu(Player player) {
        FormWindowCustom form = new FormWindowCustom("§l§dRegion Flags");
        form.addElement(new ElementInput("§fRegion ka naam:", "myhouse"));
        form.addElement(new ElementDropdown("§fFlag chunein:", Arrays.asList("pvp", "chest-access", "use", "mob-damage", "item-drop")));
        form.addElement(new ElementDropdown("§fValue chunein:", Arrays.asList("deny", "allow")));
        player.showFormWindow(form, FLAG_MENU);
    }

    private void openDeleteMenu(Player player) {
        FormWindowCustom form = new FormWindowCustom("§l§cDelete Region");
        form.addElement(new ElementInput("§fDelete karne ke liye Region ka naam likhein:", "myhouse"));
        player.showFormWindow(form, DELETE_MENU);
    }

    @EventHandler
    public void onFormResponse(PlayerFormRespondedEvent event) {
        Player player = event.getPlayer();
        int id = event.getFormID();

        if (event.wasClosed() || event.getResponse() == null) {
            return;
        }

        if (id == MAIN_MENU && event.getResponse() instanceof FormResponseSimple) {
            int btn = ((FormResponseSimple) event.getResponse()).getClickedButtonId();
            switch (btn) {
                case 0:
                    player.getServer().dispatchCommand(player, "rg pos1");
                    break;
                case 1:
                    player.getServer().dispatchCommand(player, "rg pos2");
                    break;
                case 2:
                    openCreateMenu(player);
                    break;
                case 3:
                    openAddMemberMenu(player);
                    break;
                case 4:
                    openRemoveMemberMenu(player);
                    break;
                case 5:
                    openFlagMenu(player);
                    break;
                case 6:
                    player.getServer().dispatchCommand(player, "rg list");
                    break;
                case 7:
                    openDeleteMenu(player);
                    break;
            }
        } else if (id == CREATE_MENU && event.getResponse() instanceof FormResponseCustom) {
            FormResponseCustom res = (FormResponseCustom) event.getResponse();
            String rgName = res.getInputResponse(0).trim();
            if (rgName.isEmpty()) {
                player.sendMessage("§cRegion ka naam khali nahi ho sakta!");
                return;
            }
            player.getServer().dispatchCommand(player, "rg create " + rgName);
        } else if (id == ADD_MEMBER_MENU && event.getResponse() instanceof FormResponseCustom) {
            FormResponseCustom res = (FormResponseCustom) event.getResponse();
            String rgName = res.getInputResponse(0).trim();
            String target = res.getInputResponse(1).trim();
            if (!rgName.isEmpty() && !target.isEmpty()) {
                player.getServer().dispatchCommand(player, "rg addmember " + rgName + " " + target);
            }
        } else if (id == REMOVE_MEMBER_MENU && event.getResponse() instanceof FormResponseCustom) {
            FormResponseCustom res = (FormResponseCustom) event.getResponse();
            String rgName = res.getInputResponse(0).trim();
            String target = res.getInputResponse(1).trim();
            if (!rgName.isEmpty() && !target.isEmpty()) {
                player.getServer().dispatchCommand(player, "rg removemember " + rgName + " " + target);
            }
        } else if (id == FLAG_MENU && event.getResponse() instanceof FormResponseCustom) {
            FormResponseCustom res = (FormResponseCustom) event.getResponse();
            String rgName = res.getInputResponse(0).trim();
            String flag = res.getDropdownResponse(1).getElementContent();
            String state = res.getDropdownResponse(2).getElementContent();
            if (!rgName.isEmpty()) {
                player.getServer().dispatchCommand(player, "rg flag " + rgName + " " + flag + " " + state);
            }
        } else if (id == DELETE_MENU && event.getResponse() instanceof FormResponseCustom) {
            FormResponseCustom res = (FormResponseCustom) event.getResponse();
            String rgName = res.getInputResponse(0).trim();
            if (!rgName.isEmpty()) {
                player.getServer().dispatchCommand(player, "rg remove " + rgName);
            }
        }
    }
}
