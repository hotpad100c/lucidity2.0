package ml.mypals.lucidity.gui.imageRendering;

import com.mojang.blaze3d.platform.InputConstants;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.GuiTextFieldGeneric;
import fi.dy.masa.malilib.gui.GuiTextInputFeedback;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.wrappers.TextFieldType;
import fi.dy.masa.malilib.gui.wrappers.TextFieldWrapper;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import ml.mypals.lucidity.config.ImageRendererConfigs;
import ml.mypals.lucidity.config.LucidityConfigs;
import ml.mypals.lucidity.features.imageRender.ImageConfigEditor;
import ml.mypals.lucidity.features.imageRender.ImageEntry;
import ml.mypals.lucidity.features.imageRender.ImageFileChooser;
import ml.mypals.lucidity.features.imageRender.ImagePreview;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.phys.Vec3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class ImageRenderingPanel {
    private static final String KEY = "lucidity.config.image_rendering.gui.";
    private static final String TRANSFER_KEY = "lucidity.config.selective_rendering.";
    private static final int MESSAGE_TIME = 4000;
    private static final int MAX_FIELD_LENGTH = 4096;
    private static final int ROW_HEIGHT = 20;
    private static final int FIELD_HEIGHT = 16;
    private static final int LABEL_COLOR = 0xFFE0E0E0;
    private static final int INFO_COLOR = 0xFFA0A0A0;
    private static final int FAILED_COLOR = 0xFFFF8080;
    private static final int PREVIEW_BACKGROUND = 0x70000000;
    private static final double SPAWN_DISTANCE = 3;

    private static int selected;

    private final GuiBase screen;
    private final Runnable refreshList;
    private final ImagePreview preview = new ImagePreview();
    private final List<FormField> fields = new ArrayList<>();
    private boolean active;
    private int x;
    private int y;
    private int width;
    private int previewHeight;

    private record FormField(TextFieldWrapper<GuiTextFieldGeneric> wrapper, String label, int labelY,
                             Function<ImageEntry, String> formatter,
                             BiFunction<ImageEntry, String, ImageEntry> parser, String[] applied) {
    }

    public ImageRenderingPanel(GuiBase screen, Runnable refreshList) {
        this.screen = screen;
        this.refreshList = refreshList;
    }

    static String text(String key, Object... args) {
        return StringUtils.translate(KEY + key, args);
    }

    public List<ConfigOptionWrapper> listEntries() {
        List<ConfigOptionWrapper> entries = new ArrayList<>(ConfigOptionWrapper.createFor(List.of(
                ImageRendererConfigs.IMAGER_RENDERING,
                ImageRendererConfigs.PIXELS_PER_BLOCK,
                new ImageToolbarConfig(this)
        )));
        List<String> strings = ImageRendererConfigs.IMAGES.getStrings();
        for (int i = 0; i < strings.size(); i++) {
            if (!strings.get(i).isEmpty()) {
                entries.add(new ConfigOptionWrapper(new ImageRowConfig(i, strings.get(i), this)));
            }
        }
        return entries;
    }

    public void init(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.active = true;
        this.fields.clear();
        this.previewHeight = height;
        this.clampSelection();

        if (ImageRendererConfigs.IMAGES.getStrings().stream().allMatch(String::isEmpty)) {
            this.preview.clear();
            return;
        }

        String browse = text("browse");
        int browseWidth = this.screen.getStringWidth(browse) + 10;
        String[] labels = {text("source"), text("position"), text("rotation"), text("scale")};
        int labelWidth = Arrays.stream(labels).mapToInt(this.screen::getStringWidth).max().orElse(0);
        int fieldX = x + labelWidth + 4;
        int fieldWidth = width - labelWidth - 4;
        int formTop = y + height - labels.length * ROW_HEIGHT;
        this.previewHeight = formTop - y - 12;

        this.addField(labels[0], fieldX, formTop, fieldWidth - browseWidth - 2, ImageEntry::path,
                (entry, value) -> value.isEmpty() || value.contains(";") ? null : entry.withPath(value));
        this.screen.addButton(new ButtonGeneric(x + width - browseWidth, formTop, browseWidth, FIELD_HEIGHT + 2, browse),
                (button, mouseButton) -> this.browseSource());
        this.addField(labels[1], fieldX, formTop + ROW_HEIGHT, fieldWidth,
                entry -> format(entry.pos()),
                (entry, value) -> {
                    double[] numbers = parseNumbers(value, 3);
                    return numbers == null ? null : entry.withPos(numbers);
                });
        this.addField(labels[2], fieldX, formTop + ROW_HEIGHT * 2, fieldWidth,
                entry -> format(entry.eulerDegrees()),
                (entry, value) -> {
                    double[] numbers = parseNumbers(value, 3);
                    return numbers == null ? null : entry.withEulerDegrees(numbers);
                });
        this.addField(labels[3], fieldX, formTop + ROW_HEIGHT * 3, fieldWidth,
                entry -> format(entry.scale()),
                (entry, value) -> {
                    double[] numbers = parseNumbers(value, 2);
                    return numbers == null ? null : entry.withScale(numbers);
                });

        this.syncForm();
    }

    private void addField(String label, int fieldX, int rowY, int fieldWidth, Function<ImageEntry, String> formatter,
                          BiFunction<ImageEntry, String, ImageEntry> parser) {
        GuiTextFieldGeneric field = new GuiTextFieldGeneric(fieldX, rowY + 1, fieldWidth, FIELD_HEIGHT, this.screen.font);
        field.setMaxLength(MAX_FIELD_LENGTH);
        TextFieldWrapper<GuiTextFieldGeneric> wrapper = this.screen.addTextField(field, null, TextFieldType.STRING.setMaxLength(MAX_FIELD_LENGTH));
        this.fields.add(new FormField(wrapper, label, rowY + 5, formatter, parser, new String[]{""}));
    }

    public void close() {
        this.active = false;
        this.fields.clear();
        this.preview.clear();
    }

    private void clampSelection() {
        List<String> strings = ImageRendererConfigs.IMAGES.getStrings();
        selected = Math.max(0, Math.min(selected, strings.size() - 1));
        for (int offset = 0; offset < strings.size(); offset++) {
            int candidate = (selected + offset) % strings.size();
            if (!strings.get(candidate).isEmpty()) {
                selected = candidate;
                return;
            }
        }
    }

    int selected() {
        return selected;
    }

    void select(int index) {
        if (index == selected) return;
        this.commit();
        selected = index;
        this.syncForm();
    }

    private void syncForm() {
        ImageEntry entry = ImageConfigEditor.get(selected);
        for (FormField field : this.fields) {
            String value = entry == null ? "" : field.formatter().apply(entry);
            GuiTextFieldGeneric textField = field.wrapper().textField();
            textField.setValue(value);
            textField.setEditable(entry != null);
            field.applied()[0] = textField.getValue();
        }
        if (entry == null) {
            this.preview.clear();
        } else {
            this.preview.show(entry.path());
        }
    }

    public void commit() {
        ImageEntry entry = ImageConfigEditor.get(selected);
        if (entry == null) return;

        ImageEntry updated = entry;
        for (FormField field : this.fields) {
            String value = field.wrapper().textField().getValue();
            if (value.equals(field.applied()[0])) continue;

            ImageEntry parsed = field.parser().apply(updated, value.trim());
            if (parsed == null) {
                field.wrapper().textField().setValue(field.applied()[0]);
                this.message(Message.MessageType.WARNING, "invalid_value", field.label());
            } else {
                updated = parsed;
            }
        }

        if (updated != entry) {
            ImageConfigEditor.set(selected, updated);
            this.syncForm();
            this.refreshList.run();
        }
    }

    public void commitUnlessEditing(double mouseX, double mouseY) {
        FormField focused = this.focusedField();
        if (focused == null || !focused.wrapper().textField().isMouseOver((int) mouseX, (int) mouseY)) {
            this.commit();
        }
    }

    private FormField focusedField() {
        for (FormField field : this.fields) {
            if (field.wrapper().isFocused()) return field;
        }
        return null;
    }

    public boolean onKeyTyped(KeyEvent input) {
        FormField focused = this.focusedField();
        if (focused == null) return false;

        int key = input.key();
        if (key == InputConstants.KEY_ESCAPE) return false;
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
            this.commit();
            return true;
        }
        if (key == InputConstants.KEY_TAB) {
            this.commit();
            int step = input.hasShiftDown() ? this.fields.size() - 1 : 1;
            int next = (this.fields.indexOf(focused) + step) % this.fields.size();
            focused.wrapper().setFocused(false);
            this.fields.get(next).wrapper().setFocused(true);
            return true;
        }
        return focused.wrapper().onKeyTyped(input);
    }

    public boolean onCharTyped(CharacterEvent input) {
        FormField focused = this.focusedField();
        return focused != null && focused.wrapper().onCharTyped(input);
    }

    public void draw(GuiContext ctx) {
        if (!this.active) return;

        RenderUtils.drawRect(ctx, this.x, this.y, this.width, this.previewHeight, PREVIEW_BACKGROUND);
        this.preview.draw(ctx, this.x + 1, this.y + 1, this.width - 2, this.previewHeight - 2);

        if (this.fields.isEmpty()) {
            this.drawStatus(ctx, text("empty"), INFO_COLOR);
            return;
        }

        switch (this.preview.status()) {
            case LOADING -> this.drawStatus(ctx, text("loading"), INFO_COLOR);
            case FAILED -> this.drawStatus(ctx, text("failed"), FAILED_COLOR);
            case EMPTY -> this.drawStatus(ctx, text("invalid_entry"), FAILED_COLOR);
            case READY -> this.screen.drawString(ctx, this.fit(this.previewInfo()), this.x, this.y + this.previewHeight + 2, INFO_COLOR);
        }

        for (FormField field : this.fields) {
            this.screen.drawString(ctx, field.label(), this.x, field.labelY(), LABEL_COLOR);
        }
    }

    private void drawStatus(GuiContext ctx, String status, int color) {
        String line = this.fit(status);
        int lineX = this.x + (this.width - this.screen.getStringWidth(line)) / 2;
        this.screen.drawString(ctx, line, lineX, this.y + (this.previewHeight - this.screen.fontHeight) / 2, color);
    }

    private String fit(String line) {
        return this.screen.font.plainSubstrByWidth(line, this.width);
    }

    private String previewInfo() {
        StringJoiner info = new StringJoiner("  ");
        info.add(this.preview.imageWidth() + " x " + this.preview.imageHeight());
        if (this.preview.frameCount() > 1) {
            info.add(text("frames", this.preview.frameCount()));
        }
        if (this.preview.fileSize() > 0) {
            info.add(formatSize(this.preview.fileSize()));
        }
        return info.toString();
    }

    void addFromFile() {
        boolean opened = ImageFileChooser.open(text("dialog_title"), text("dialog_filter"), true, selection -> {
            if (!selection.rejected().isEmpty()) {
                this.message(Message.MessageType.WARNING, "rejected", selection.rejected().size());
            }
            if (!selection.accepted().isEmpty()) {
                this.addSources(selection.accepted());
                this.message(Message.MessageType.SUCCESS, "added", selection.accepted().size());
            }
        });
        if (!opened) {
            this.message(Message.MessageType.WARNING, "busy");
        }
    }

    void addFromUrl() {
        GuiBase.openGui(new GuiTextInputFeedback(MAX_FIELD_LENGTH, KEY + "url_title", "", this.screen, value -> {
            String source = value.trim();
            if (source.isEmpty() || source.contains(";")) {
                this.message(Message.MessageType.WARNING, "invalid_value", text("source"));
                return false;
            }
            this.addSources(List.of(source));
            return true;
        }));
    }

    void exportToClipboard() {
        ImageRendererConfigs.EXPORT_SELECTED_AREAS.exportToClipboard();
        this.screen.addMessage(Message.MessageType.SUCCESS, MESSAGE_TIME, TRANSFER_KEY + "export_success");
    }

    void importFromClipboard() {
        if (ImageRendererConfigs.EXPORT_SELECTED_AREAS.importFromClipboard(null)) {
            LucidityConfigs.saveToFile();
            this.screen.initGui();
            this.screen.addMessage(Message.MessageType.SUCCESS, MESSAGE_TIME, TRANSFER_KEY + "import_success");
        } else {
            this.screen.addMessage(Message.MessageType.WARNING, MESSAGE_TIME, TRANSFER_KEY + "import_fail");
        }
    }

    private void browseSource() {
        this.commit();
        int index = selected;
        ImageEntry original = ImageConfigEditor.get(index);
        if (original == null) return;

        boolean opened = ImageFileChooser.open(text("dialog_title"), text("dialog_filter"), false, selection -> {
            if (!selection.accepted().isEmpty() && original.equals(ImageConfigEditor.get(index))) {
                ImageConfigEditor.set(index, original.withPath(selection.accepted().getFirst()));
                this.reloadIfOpen();
            } else if (!selection.rejected().isEmpty()) {
                this.message(Message.MessageType.WARNING, "rejected", selection.rejected().size());
            }
        });
        if (!opened) {
            this.message(Message.MessageType.WARNING, "busy");
        }
    }

    private void addSources(List<String> sources) {
        double[] position = spawnPosition();
        double[] facing = spawnFacing();
        List<ImageEntry> entries = sources.stream()
                .map(source -> ImageEntry.create(source, defaultName(source), position).withEulerDegrees(facing))
                .toList();
        selected = ImageConfigEditor.addAll(entries);
        this.reloadIfOpen();
    }

    void remove(int index) {
        ImageConfigEditor.remove(index);
        if (index < selected) {
            selected--;
        }
        this.screen.initGui();
    }

    private void reloadIfOpen() {
        if (this.active && Platform.screen(Minecraft.getInstance()) == this.screen) {
            this.screen.initGui();
        }
    }

    private void message(Message.MessageType type, String key, Object... args) {
        if (Platform.screen(Minecraft.getInstance()) instanceof GuiBase gui) {
            gui.addMessage(type, MESSAGE_TIME, KEY + key, args);
        }
    }

    void warnInvalidName() {
        this.message(Message.MessageType.WARNING, "invalid_name");
    }

    private static double[] spawnPosition() {
        var player = Minecraft.getInstance().player;
        if (player == null) return new double[]{0, 0, 0};
        Vec3 position = player.getEyePosition().add(player.getLookAngle().scale(SPAWN_DISTANCE));
        return new double[]{round(position.x), round(position.y), round(position.z)};
    }

    private static double[] spawnFacing() {
        var player = Minecraft.getInstance().player;
        return new double[]{0, player == null ? 0 : round(180 - player.getYRot()), 0};
    }

    private static double round(double value) {
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).doubleValue();
    }

    static String sourceFileName(String source) {
        String tail = source;
        if (isUrl(source)) {
            String path = URI.create(source.replace(" ", "%20")).getPath();
            tail = path == null ? "" : path;
        }
        Path fileName = Path.of(tail.replace('\\', '/').replaceAll("[<>:\"|?*]", "_")).getFileName();
        return fileName == null ? source : fileName.toString();
    }

    private static boolean isUrl(String source) {
        return source.startsWith("http://") || source.startsWith("https://");
    }

    private static String defaultName(String source) {
        String name;
        try {
            name = sourceFileName(source);
        } catch (IllegalArgumentException e) {
            name = "";
        }
        int dot = name.lastIndexOf('.');
        name = dot > 0 ? name.substring(0, dot) : name;
        return name.isEmpty() ? "image" : name;
    }

    private static String format(double[] values) {
        StringJoiner joiner = new StringJoiner(", ");
        for (double value : values) {
            joiner.add(BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString());
        }
        return joiner.toString();
    }

    private static double[] parseNumbers(String value, int count) {
        String[] parts = value.split(",");
        if (parts.length != count) return null;
        double[] numbers = new double[count];
        try {
            for (int i = 0; i < count; i++) {
                numbers[i] = Double.parseDouble(parts[i].trim());
                if (!Double.isFinite(numbers[i])) return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return numbers;
    }

    private static String formatSize(long bytes) {
        double megabytes = bytes / (1024.0 * 1024.0);
        if (megabytes >= 1) {
            return BigDecimal.valueOf(megabytes).setScale(1, RoundingMode.HALF_UP).toPlainString() + " MB";
        }
        return Math.max(1, bytes / 1024) + " KB";
    }
}
