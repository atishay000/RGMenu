package com.rgmenu;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerCommandPreprocessEvent;
import cn.nukkit.event.player.PlayerFormRespondedEvent;
import cn.nukkit.form.element.ElementButton;
import cn.nukkit.form.element.ElementInput;
import cn.nukkit.form.response.FormResponseCustom;
import cn.nukkit.form.response.FormResponseSimple;
import cn.nukkit.form.window.FormWindowCustom;
import cn.nukkit.form.window.FormWindowSimple;
import cn.nukkit.plugin.PluginBase;

public class Main extends PluginBase implements Listener {

    private static final int FORM_MAIN = 98101;
    private static final int FORM_CLAIM = 98102;
    private static final int FORM_DELETE = 98103;
    private static final int FORM_ADD_MEMBER = 98104;
    private static final int FORM_REMOVE_MEMBER = 98105;

    @Override
    public void onEnable() {
        this.getServer().getPluginManager().registerEvents(this, this);
        this.getLogger().info("RGMenu enabled!");
    }

    @EventHandler
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String msg = event.getMessage().trim();
        if (msg.equalsIgnoreCase("/rg") || msg.equalsIgnoreCase("/region")) {
            event.setCancelled(true);
            openMainMenu(event.getPlayer());
        }
    }

    private void openMainMenu(Player player) {
        FormWindowSimple form = new FormWindowSimple(
                "§l§6Region Protection Menu",
                "§7Apni zameen (region) manage karne ke liye option chunein:"
        );
        form.addButton(new ElementButton("§l§aClaim Region\n§r§8Nayi jagah claim karein"));
        form.addButton(new ElementButton("§l§cDelete Region\n§r§8Apna region hatayein"));
        form.addButton(new ElementButton("§l§bAdd Member\n§r§8Dost ko region mein jodein"));
        form.addButton(new ElementButton("§l§eRemove Member\n§r§8Dost ko region se hatayein"));
        form.addButton(new ElementButton("§l§dRegion Info\n§r§8Is jagah ki details dekhein"));
        form.addButton(new ElementButton("§l§fMy Regions\n§r§8Apne saare regions dekhein"));

        player.showFormWindow(form, FORM_MAIN);
    }

    private void openSingleInputForm(Player player, int formId, String title, String label, String placeholder) {
        FormWindowCustom form = new FormWindowCustom(title);
        form.addElement(new ElementInput(label, placeholder));
        player.showFormWindow(form, formId);
    }

    private void openMemberForm(Player player, int formId, String title) {
        FormWindowCustom form = new FormWindowCustom(title);
        form.addElement(new ElementInput("§7Region ka naam likhein:", "Example: myhouse"));
        form.addElement(new ElementInput("§7Player ka naam likhein:", "Example: Steve"));
        player.showFormWindow(form, formId);
    }

    @EventHandler
    public void onFormResponse(PlayerFormRespondedEvent event) {
        Player player = event.getPlayer();
        int formId = event.getFormID();

        if (event.wasClosed() || event.getResponse() == null) {
            return;
        }

        if (formId == FORM_MAIN && event.getResponse() instanceof FormResponseSimple) {
            int buttonId = ((FormResponseSimple) event.getResponse()).getClickedButtonId();
            switch (buttonId) {
                case 0:
                    openSingleInputForm(player, FORM_CLAIM, "§l§aClaim Region", "§7Naye region ka naam rakhein:", "Example: ghar1");
                    break;
                case 1:
                    openSingleInputForm(player, FORM_DELETE, "§l§cDelete Region", "§7Delete karne wale region ka naam:", "Example: ghar1");
                    break;
                case 2:
                    openMemberForm(player, FORM_ADD_MEMBER, "§l§bAdd Member");
                    break;
                case 3:
                    openMemberForm(player, FORM_REMOVE_MEMBER, "§l§eRemove Member");
                    break;
                case 4:
                    Server.getInstance().dispatchCommand(player, "rg info");
                    break;
                case 5:
                    Server.getInstance().dispatchCommand(player, "rg list");
                    break;
            }
        } else if (event.getResponse() instanceof FormResponseCustom) {
            FormResponseCustom res = (FormResponseCustom) event.getResponse();

            if (formId == FORM_CLAIM) {
                String rgName = res.getInputResponse(0).trim();
                if (!rgName.isEmpty()) {
                    Server.getInstance().dispatchCommand(player, "rg claim " + rgName);
                }
            } else if (formId == FORM_DELETE) {
                String rgName = res.getInputResponse(0).trim();
                if (!rgName.isEmpty()) {
                    Server.getInstance().dispatchCommand(player, "rg delete " + rgName);
                }
            } else if (formId == FORM_ADD_MEMBER) {
                String rgName = res.getInputResponse(0).trim();
                String target = res.getInputResponse(1).trim();
                if (!rgName.isEmpty() && !target.isEmpty()) {
                    Server.getInstance().dispatchCommand(player, "rg addmember " + rgName + " " + target);
                }
            } else if (formId == FORM_REMOVE_MEMBER) {
                String rgName = res.getInputResponse(0).trim();
                String target = res.getInputResponse(1).trim();
                if (!rgName.isEmpty() && !target.isEmpty()) {
                    Server.getInstance().dispatchCommand(player, "rg removemember " + rgName + " " + target);
                }
            }
        }
    }
}
