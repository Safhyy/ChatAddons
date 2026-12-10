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

public class CommandAliasArgsScreen extends Screen {
    private static final int ROW_H = 16;
    private static final int LABEL_W = 78;
    private static final int MODE_W = 56;
    private static final int VALUES_W = 160;
    private static final int SMALL = 12;
    private static final int GAP = 4;
    private static final int TITLE_COLOR = 0xFFE8E8F0;
    private static final int LABEL_COLOR = 0xFFC8C8D0;
    private static final int HINT_COLOR = 0xFF8A8A94;
    private static final int WARNING_COLOR = 0xFFFFAA55;

    private final Screen parent;
    private final CommandAlias alias;

    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private int rowsTop;

    public CommandAliasArgsScreen(Screen parent, CommandAlias alias) {
        super(Component.literal("Arguments of /" + alias.name()));
        this.parent = parent;
        this.alias = alias;
    }

    private int rows() {
        return Math.max(2, this.alias.argumentCount());
    }

    @Override
    protected void init() {
        this.panelW = 8 + LABEL_W + GAP + MODE_W + GAP + VALUES_W + 8;
        this.panelH = 20 + rows() * ROW_H + 4 + 10 + 6 + 14 + 8;
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;
        this.rowsTop = this.panelY + 20;

        int count = this.alias.argumentCount();
        for (int i = 0; i < count; i++) {
            addRow(i, this.rowsTop + i * ROW_H);
        }

        FlatButton done = new FlatButton(this.panelX + (this.panelW - 60) / 2, this.rowsTop + rows() * ROW_H + 4 + 10 + 6,
                60, 14, Component.literal("Done"), null, true, this::onClose);
        this.addRenderableWidget(done);
    }

    private void addRow(int index, int y) {
        CommandAlias.Argument argument = this.alias.argument(index);
        int x = this.panelX + 8 + LABEL_W + GAP;

        FlatButton mode = new FlatButton(x, y, MODE_W, SMALL, Component.literal(argument.completion().label()),
                Component.literal("Tab completion: none, online players or your own list"),
                argument.completion() != CommandAlias.Completion.NONE,
                () -> {
                    argument.setCompletion(argument.completion().next());
                    CommandAliases.markDirty();
                    this.rebuildWidgets();
                });
        this.addRenderableWidget(mode);
        x += MODE_W + GAP;

        if (argument.completion() == CommandAlias.Completion.CUSTOM) {
            boolean singleWord = !this.alias.isLastArgument(index);
            EditBox values = new SearchFieldWidget(this.font, x, y, VALUES_W, SMALL, Component.literal("Values"));
            values.setMaxLength(CommandAlias.MAX_VALUES_LENGTH);
            values.setHint(Component.literal(singleWord ? "word1, word2, ..." : "value one, value two, ...")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            values.setValue(argument.values());
            values.setResponder(value -> {
                if (singleWord && CommandAlias.multiWordValues(value) > CommandAlias.multiWordValues(argument.values())) {
                    values.setValue(argument.values());
                    return;
                }
                argument.setValues(value);
                CommandAliases.markDirty();
            });
            this.addRenderableWidget(values);
        }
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

        int count = this.alias.argumentCount();
        if (count == 0) {
            WidgetSkin.text(context, this.font, Component.literal("No arguments. Put {arg1}, {arg2}... in the command."),
                    this.panelX + 8, this.rowsTop + 4, HINT_COLOR, false);
            WidgetSkin.text(context, this.font, Component.literal("The last argument takes all remaining words."),
                    this.panelX + 8, this.rowsTop + 4 + ROW_H, HINT_COLOR, false);
            drawFooter(context, false);
            return;
        }
        boolean ignored = false;
        int valuesX = this.panelX + 8 + LABEL_W + GAP + MODE_W + GAP;
        for (int i = 0; i < count; i++) {
            int y = this.rowsTop + i * ROW_H;
            String label = "{arg" + (i + 1) + "}" + (i == count - 1 ? " (rest)" : "");
            WidgetSkin.text(context, this.font, Component.literal(label), this.panelX + 8, y + 2, LABEL_COLOR, false);
            CommandAlias.Argument argument = this.alias.argument(i);
            CommandAlias.Completion completion = argument.completion();
            if (completion == CommandAlias.Completion.CUSTOM && !this.alias.isLastArgument(i)
                    && CommandAlias.multiWordValues(argument.values()) > 0) {
                context.fill(this.panelX + 4, y, this.panelX + 6, y + SMALL, WARNING_COLOR);
                ignored = true;
            }
            if (completion == CommandAlias.Completion.PLAYERS) {
                WidgetSkin.text(context, this.font, Component.literal("Online player names"),
                        valuesX, y + 2, HINT_COLOR, false);
            } else if (completion == CommandAlias.Completion.NONE) {
                WidgetSkin.text(context, this.font, Component.literal("No suggestions"),
                        valuesX, y + 2, HINT_COLOR, false);
            }
        }
        drawFooter(context, ignored);
    }

    //? if >=26.1 {
    private void drawFooter(GuiGraphicsExtractor context, boolean ignored) {
    //?} else {
    /*private void drawFooter(GuiGraphics context, boolean ignored) {
    *///?}
        int y = this.rowsTop + rows() * ROW_H + 4;
        Component text = ignored
                ? Component.literal("Multi-word values work only in the last argument.")
                : Component.literal(CommandAlias.PLAYER_PLACEHOLDER + " is replaced with your own nick.");
        WidgetSkin.text(context, this.font, text, this.panelX + 8, y, ignored ? WARNING_COLOR : HINT_COLOR, false);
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
