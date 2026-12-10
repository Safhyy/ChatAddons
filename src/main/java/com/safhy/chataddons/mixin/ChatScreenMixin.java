package com.safhy.chataddons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.safhy.chataddons.ChatAnimator;
import com.safhy.chataddons.ChatAddons;
import com.safhy.chataddons.ChatAddonsSettingsScreen;
import com.safhy.chataddons.ChatMessageCopier;
import com.safhy.chataddons.ChatScrollbarWidget;
import com.safhy.chataddons.FlatButton;
import com.safhy.chataddons.HighlightRenderer;
import com.safhy.chataddons.Icons;
import com.safhy.chataddons.JumpToContext;
import com.safhy.chataddons.MathPreview;
import com.safhy.chataddons.SearchFieldWidget;
import com.safhy.chataddons.ToggleButton;
import com.safhy.chataddons.WidgetSkin;
import net.minecraft.ChatFormatting;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChatScreen.class, priority = 900)
public abstract class ChatScreenMixin extends Screen {
    @Unique
    private static final int SEARCH_FIELD_WIDTH = 130;

    @Unique
    private static final int TEXT_COLOR_NO_MATCH = 0xFFFF5555;

    @Shadow
    protected EditBox input;

    @Unique
    private EditBox chataddons$searchField;
    @Unique
    private FlatButton chataddons$settingsButton;
    @Unique
    private ChatScrollbarWidget chataddons$scrollbar;
    @Unique
    private GuiEventListener chataddons$focusBeforeClick;

    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void chataddons$addSearchField(CallbackInfo ci) {
        if (this.minecraft != null) {
            ChatAnimator.onChatScreenOpened(this.minecraft);
        }
        EditBox field = new SearchFieldWidget(this.font, 4, this.height - 30,
                SEARCH_FIELD_WIDTH, 12, Component.literal("Chat search"));
        field.setMaxLength(256);
        field.setHint(Component.literal("Search...")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        field.setValue(ChatAddons.getQuery());
        field.setResponder(ChatAddons::setQuery);
        this.chataddons$searchField = field;
        this.addRenderableWidget(field);

        int buttonY = this.height - 30;
        ToggleButton regexButton = new ToggleButton(field.getX() + field.getWidth() + 4, buttonY,
                Component.literal(".*"), Component.literal("Regex mode"), false,
                ChatAddons::isRegexMode, () -> ChatAddons.setRegexMode(!ChatAddons.isRegexMode()));
        int nextX = regexButton.getX() + ToggleButton.SIZE + 4;
        ToggleButton invertButton = null;
        if (ChatAddons.isInvertButtonVisible()) {
            invertButton = new ToggleButton(nextX, buttonY,
                    Icons.INVERT, Component.literal("Inverted search (hide matches)"),
                    Component.literal("Inverted search (hide matches)"), false,
                    ChatAddons::isInvertSearch, () -> ChatAddons.setInvertSearch(!ChatAddons.isInvertSearch()));
            nextX += ToggleButton.SIZE + 4;
        }
        ToggleButton highlightButton = new ToggleButton(nextX, buttonY,
                Icons.HIGHLIGHT, Component.literal("Highlight matches in chat"),
                Component.literal("Highlight matches in chat"), true,
                ChatAddons::isHighlightEnabled, () -> ChatAddons.setHighlightEnabled(!ChatAddons.isHighlightEnabled()));
        FlatButton settingsButton = new FlatButton(highlightButton.getX() + ToggleButton.SIZE + 4, buttonY,
                ToggleButton.SIZE, ToggleButton.SIZE,
                Icons.GEAR, Component.literal("ChatAddons Settings"),
                Component.literal("ChatAddons settings"), false,
                () -> {
                    if (this.minecraft != null) {
                        ChatAddons.setScreen(this.minecraft,
                                new ChatAddonsSettingsScreen((ChatScreen) (Object) this));
                    }
                });
        this.chataddons$settingsButton = settingsButton;
        this.addRenderableWidget(regexButton);
        if (invertButton != null) {
            this.addRenderableWidget(invertButton);
        }
        this.addRenderableWidget(highlightButton);
        this.addRenderableWidget(settingsButton);

        if (this.minecraft != null) {
            ChatScrollbarWidget scrollbar = new ChatScrollbarWidget(this.minecraft, () -> this.setFocused(this.input));
            this.chataddons$scrollbar = scrollbar;
            this.addRenderableWidget(scrollbar);
        }
    }

    //? if >=26.4 {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chataddons$renderOverlays(GuiGraphicsExtractor context, CallbackInfo ci) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
    //?} else if >=26.1 {
    /*@Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chataddons$renderOverlays(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    *///?} else {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void chataddons$renderOverlays(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    *///?}
        if (this.minecraft == null) {
            return;
        }
        ChatAddons.tickPendingRefresh();
        EditBox field = this.chataddons$searchField;
        if (field != null) {
            int counterX = this.chataddons$settingsButton != null
                    ? this.chataddons$settingsButton.getX() + ToggleButton.SIZE + 6
                    : field.getX() + field.getWidth() + 6;
            int counterY = field.getY() + 2;
            if (ChatAddons.isFiltering() && ChatAddons.isQueryInvalid()) {
                field.setTextColor(TEXT_COLOR_NO_MATCH);
                WidgetSkin.text(context, this.font,
                        Component.literal("invalid regex"), counterX, counterY, TEXT_COLOR_NO_MATCH, true);
            } else if (ChatAddons.isFiltering()) {
                ChatComponent chatHud = ChatAddons.getChat(this.minecraft);
                int matched = ChatAddons.getMatchedCount(chatHud);
                int total = ChatAddons.getTotalCount(chatHud);

                field.setTextColor(matched > 0 ? EditBox.DEFAULT_TEXT_COLOR : TEXT_COLOR_NO_MATCH);

                Component counter = Component.literal(matched + "/" + total);
                WidgetSkin.text(context, this.font, counter, counterX, counterY, matched > 0 ? 0xFFA0FFA0 : TEXT_COLOR_NO_MATCH, true);

                ChatAnimator.clipOverlays(context, chatHud, () -> {
                    if (ChatAddons.isHighlightEnabled()) {
                        HighlightRenderer.render(context, this.font, this.minecraft, this.height);
                    }
                    JumpToContext.render(context, this.minecraft, this.height, mouseX, mouseY);
                });
            } else {
                field.setTextColor(EditBox.DEFAULT_TEXT_COLOR);
            }
        }

        ChatAnimator.clipOverlays(context, ChatAddons.getChat(this.minecraft),
                () -> ChatMessageCopier.renderAnchor(context, this.minecraft, this.height));
        MathPreview.render(context, this.font, this.width, this.input);
        if (this.chataddons$scrollbar != null) {
            this.chataddons$scrollbar.updateBounds();
        }
        ChatMessageCopier.renderHint(context, this.minecraft, this.font, mouseX, mouseY, this.height);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    //? if >=1.21.9 {
    private void chataddons$handleSearchKeys(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> cir) {
        int key = keyEvent.key();
    //?} else {
    /*private void chataddons$handleSearchKeys(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        int key = keyCode;
    *///?}
        if (this.minecraft != null) {
            ChatAnimator.beginUserScroll(ChatAddons.getChat(this.minecraft));
        }
        EditBox field = this.chataddons$searchField;
        if (key == InputConstants.KEY_TAB && (field == null || !field.isFocused())
                && MathPreview.applyResult(this.input)) {
            cir.setReturnValue(true);
            return;
        }
        if (field == null || !field.isFocused()) {
            return;
        }
        switch (key) {
            case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> {
                this.setFocused(this.input);
                cir.setReturnValue(true);
            }
            case InputConstants.KEY_UP, InputConstants.KEY_DOWN -> cir.setReturnValue(true);
            case InputConstants.KEY_ESCAPE -> {
                if (!field.getValue().isEmpty()) {
                    field.setValue("");
                } else {
                    this.setFocused(this.input);
                }
                cir.setReturnValue(true);
            }
            default -> {
            }
        }
    }

    @Inject(method = "keyPressed", at = @At("RETURN"))
    //? if >=1.21.9 {
    private void chataddons$finishKeyScroll(KeyEvent keyEvent, CallbackInfoReturnable<Boolean> cir) {
    //?} else {
    /*private void chataddons$finishKeyScroll(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
    *///?}
        if (this.minecraft != null) {
            ChatAnimator.endUserScroll(ChatAddons.getChat(this.minecraft));
        }
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"))
    private void chataddons$beginWheelScroll(double mouseX, double mouseY, double amountX, double amountY,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (this.minecraft != null) {
            ChatAnimator.beginUserScroll(ChatAddons.getChat(this.minecraft));
        }
    }

    @Inject(method = "mouseScrolled", at = @At("RETURN"))
    private void chataddons$finishWheelScroll(double mouseX, double mouseY, double amountX, double amountY,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (this.minecraft != null) {
            ChatAnimator.endUserScroll(ChatAddons.getChat(this.minecraft));
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    //? if >=1.21.9 {
    private void chataddons$copyOnCtrlClick(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        this.chataddons$focusBeforeClick = this.getFocused();
        if (this.minecraft == null || click.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return;
        }
        double mouseX = click.x();
        double mouseY = click.y();
        boolean control = click.hasControlDownWithQuirk();
        boolean extend = click.hasShiftDown();
    //?} else {
    /*private void chataddons$copyOnCtrlClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        this.chataddons$focusBeforeClick = this.getFocused();
        if (this.minecraft == null || button != InputConstants.MOUSE_BUTTON_LEFT) {
            return;
        }
        boolean control = Screen.hasControlDown();
        boolean extend = Screen.hasShiftDown();
    *///?}
        int windowHeight = this.minecraft.getWindow().getGuiScaledHeight();
        if (!control && JumpToContext.click(this.minecraft, mouseX, mouseY, windowHeight,
                this.chataddons$searchField)) {
            cir.setReturnValue(true);
            return;
        }
        if (control && ChatMessageCopier.copyMessageAt(this.minecraft, mouseX, mouseY, windowHeight, extend)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    //? if >=1.21.9 {
    private void chataddons$keepTypingFocus(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (this.getFocused() instanceof ToggleButton) {
            this.setFocused(this.chataddons$focusBeforeClick);
        }
    }
    //?} else {
    /*private void chataddons$keepTypingFocus(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (this.getFocused() instanceof ToggleButton) {
            this.setFocused(this.chataddons$focusBeforeClick);
        } else if (mouseY >= this.height - 14) {
            this.setFocused(this.input);
        }
    }
    *///?}

    @Inject(method = "removed", at = @At("TAIL"))
    private void chataddons$clearFilterOnClose(CallbackInfo ci) {
        ChatAddons.setQuery("");
        ChatAddons.flushPendingRefresh();
        ChatMessageCopier.clearAnchor();
        ChatAnimator.onChatScreenClosed();
    }

    //? if >=26.1 {
    @WrapOperation(method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"))
    private void chataddons$animateBackground(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        ChatAnimator.wrapField(graphics, this.minecraft, () -> original.call(graphics, x0, y0, x1, y1, color));
    }
    //?}

    //? if >=26.4 {
    @WrapOperation(method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void chataddons$animateWidgets(ChatScreen instance, GuiGraphicsExtractor graphics, Operation<Void> original) {
        ChatAnimator.wrapField(graphics, this.minecraft, () -> original.call(instance, graphics));
    }
    //?} else if >=26.1 {
    /*@WrapOperation(method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void chataddons$animateWidgets(ChatScreen instance, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        ChatAnimator.wrapField(graphics, this.minecraft, () -> original.call(instance, graphics, mouseX, mouseY, delta));
    }
    *///?} else {
    /*@WrapOperation(method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    private void chataddons$animateBackground(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color, Operation<Void> original) {
        ChatAnimator.wrapField(graphics, this.minecraft, () -> original.call(graphics, x0, y0, x1, y1, color));
    }

    @WrapOperation(method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void chataddons$animateWidgets(ChatScreen instance, GuiGraphics graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        ChatAnimator.wrapField(graphics, this.minecraft, () -> original.call(instance, graphics, mouseX, mouseY, delta));
    }
    *///?}

    //? if <1.21.6 {
    /*@WrapOperation(method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void chataddons$animateInput(EditBox input, GuiGraphics graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        ChatAnimator.wrapField(graphics, this.minecraft, () -> original.call(input, graphics, mouseX, mouseY, delta));
    }

    @WrapOperation(method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderComponentHoverEffect(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Style;II)V"))
    private void chataddons$hideHoverWhileCopying(GuiGraphics graphics, Font font, Style style, int mouseX, int mouseY,
                                                  Operation<Void> original) {
        if (this.minecraft != null && ChatMessageCopier.isHintVisible(this.minecraft, mouseX, mouseY,
                this.minecraft.getWindow().getGuiScaledHeight())) {
            return;
        }
        original.call(graphics, font, style, mouseX, mouseY);
    }
    *///?}
}
