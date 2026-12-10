package com.safhy.chataddons;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class CommandAliasesScreen extends Screen {
    private static final int ROW_H = 16;
    private static final int MAX_VISIBLE = 6;
    private static final int NAME_W = 64;
    private static final int COMMAND_W = 170;
    private static final int ARGS_W = 44;
    private static final int SMALL = 12;
    private static final int GAP = 4;
    private static final int TITLE_COLOR = 0xFFE8E8F0;
    private static final int HINT_COLOR = 0xFF8A8A94;
    private static final int BROKEN_COLOR = 0xFFFF5555;
    private static final int LIMIT_COLOR = 0xFFFFAA55;

    private final Screen parent;

    private int scroll;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private int addY;

    public CommandAliasesScreen(Screen parent) {
        super(Component.literal("Command aliases"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.panelW = 8 + NAME_W + GAP + COMMAND_W + GAP + ARGS_W + GAP + SMALL + 8;
        this.panelH = 20 + MAX_VISIBLE * ROW_H + 6 + SMALL + 6 + 14 + 8;
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;

        List<CommandAlias> aliases = CommandAliases.aliases();
        this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, aliases.size() - MAX_VISIBLE)));

        int rowsTop = this.panelY + 20;
        int shown = Math.min(MAX_VISIBLE, aliases.size() - this.scroll);
        for (int i = 0; i < shown; i++) {
            addRow(aliases.get(this.scroll + i), rowsTop + i * ROW_H);
        }

        this.addY = rowsTop + MAX_VISIBLE * ROW_H + 6;
        boolean full = isFull();
        FlatButton addButton = new FlatButton(this.panelX + 8, this.addY, SMALL, SMALL, Icons.PLUS,
                Component.literal("Add an alias"),
                full ? limitMessage() : Component.literal("Add an alias"), true, this::addAlias);
        addButton.active = !full;
        this.addRenderableWidget(addButton);

        FlatButton done = new FlatButton(this.panelX + (this.panelW - 60) / 2, this.addY + SMALL + 6, 60, 14,
                Component.literal("Done"), null, true, this::onClose);
        this.addRenderableWidget(done);
    }

    private void addRow(CommandAlias alias, int y) {
        int x = this.panelX + 8;

        EditBox name = new SearchFieldWidget(this.font, x, y, NAME_W, SMALL, Component.literal("Alias"));
        name.setMaxLength(CommandAlias.MAX_NAME_LENGTH);
        name.setHint(Component.literal("/alias").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        name.setValue(alias.name());
        name.setResponder(value -> {
            alias.setName(value);
            CommandAliases.markDirty();
        });
        this.addRenderableWidget(name);
        x += NAME_W + GAP;

        EditBox command = new SearchFieldWidget(this.font, x, y, COMMAND_W, SMALL, Component.literal("Command"));
        command.setMaxLength(CommandAliases.MAX_COMMAND_LENGTH);
        command.setHint(Component.literal("/command {arg1} {arg2}")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        command.setValue(alias.command());
        command.setResponder(value -> {
            alias.setCommand(value);
            CommandAliases.markDirty();
        });
        this.addRenderableWidget(command);
        x += COMMAND_W + GAP;

        FlatButton args = new FlatButton(x, y, ARGS_W, SMALL, Component.literal("Args"),
                Component.literal("Tab completion for {arg1}, {arg2}..."), false,
                () -> {
                    if (this.minecraft != null) {
                        ChatAddons.setScreen(this.minecraft, new CommandAliasArgsScreen(this, alias));
                    }
                });
        this.addRenderableWidget(args);
        x += ARGS_W + GAP;

        FlatButton delete = new FlatButton(x, y, SMALL, SMALL, Icons.CLOSE,
                Component.literal("Remove"), Component.literal("Remove"), false,
                () -> removeAlias(alias));
        this.addRenderableWidget(delete);
    }

    private static boolean isFull() {
        return CommandAliases.aliases().size() >= CommandAliases.MAX_ALIASES;
    }

    private static Component limitMessage() {
        return Component.literal("Alias limit reached (" + CommandAliases.MAX_ALIASES + ")");
    }

    private static boolean isBroken(CommandAlias alias) {
        if (alias.name().isEmpty()) {
            return false;
        }
        return !alias.hasValidName() || CommandAliases.isDuplicate(alias);
    }

    private void addAlias() {
        if (isFull()) {
            return;
        }
        CommandAliases.add();
        this.scroll = Math.max(0, CommandAliases.aliases().size() - MAX_VISIBLE);
        this.rebuildWidgets();
    }

    private void removeAlias(CommandAlias alias) {
        CommandAliases.remove(alias);
        CommandAliases.save();
        this.rebuildWidgets();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amountX, double amountY) {
        int max = Math.max(0, CommandAliases.aliases().size() - MAX_VISIBLE);
        int updated = Math.max(0, Math.min(this.scroll - (int) Math.signum(amountY), max));
        if (updated != this.scroll) {
            this.scroll = updated;
            this.rebuildWidgets();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amountX, amountY);
    }

    @Override
    //? if >=26.4 {
    public void extractBackground(GuiGraphicsExtractor context) {
    //?} else if >=26.1 {
    /*public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
    *///?} else {
    /*public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
    *///?}
        context.fill(0, 0, this.width, this.height, 0x88000000);
        WidgetSkin.drawPanel(context, this.panelX, this.panelY,
                this.panelX + this.panelW, this.panelY + this.panelH, 0xF4111116, WidgetSkin.BORDER_HOVER);
        WidgetSkin.text(context, this.font, this.title, this.panelX + 8, this.panelY + 6, TITLE_COLOR, false);
        if (isFull()) {
            WidgetSkin.text(context, this.font, limitMessage(),
                    this.panelX + 8 + SMALL + GAP, this.addY + 2, LIMIT_COLOR, false);
        }

        List<CommandAlias> aliases = CommandAliases.aliases();
        int rowsTop = this.panelY + 20;
        if (aliases.isEmpty()) {
            WidgetSkin.text(context, this.font, Component.literal("No aliases yet - press + to add one."),
                    this.panelX + 8, rowsTop + 4, HINT_COLOR, false);
            WidgetSkin.text(context, this.font, Component.literal("Example: /gd  ->  /give {player} diamond {arg1}"),
                    this.panelX + 8, rowsTop + 4 + ROW_H, HINT_COLOR, false);
            return;
        }

        int shown = Math.min(MAX_VISIBLE, aliases.size() - this.scroll);
        for (int i = 0; i < shown; i++) {
            if (isBroken(aliases.get(this.scroll + i))) {
                int y = rowsTop + i * ROW_H;
                context.fill(this.panelX + 4, y, this.panelX + 6, y + SMALL, BROKEN_COLOR);
            }
        }

        int max = Math.max(0, aliases.size() - MAX_VISIBLE);
        if (max > 0) {
            int trackHeight = MAX_VISIBLE * ROW_H;
            int thumb = Math.max(8, trackHeight * MAX_VISIBLE / aliases.size());
            int thumbTop = rowsTop + Math.round((trackHeight - thumb) * (this.scroll / (float) max));
            int barX = this.panelX + this.panelW - 5;
            context.fill(barX, rowsTop, barX + 2, rowsTop + trackHeight, 0x40FFFFFF);
            WidgetSkin.fillRounded(context, barX, thumbTop, barX + 2, thumbTop + thumb, WidgetSkin.ACCENT);
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            ChatAddons.setScreen(this.minecraft, this.parent);
        }
    }

    @Override
    public void removed() {
        CommandAliases.save();
    }
}
