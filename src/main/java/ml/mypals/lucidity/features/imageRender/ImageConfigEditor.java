package ml.mypals.lucidity.features.imageRender;

import ml.mypals.lucidity.config.LucidityConfigs;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static ml.mypals.lucidity.config.ImageRendererConfigs.IMAGES;

public final class ImageConfigEditor {
    private ImageConfigEditor() {
    }

    @Nullable
    public static ImageEntry get(int index) {
        List<String> strings = IMAGES.getStrings();
        return index >= 0 && index < strings.size() ? ImageEntry.parse(strings.get(index)) : null;
    }

    public static void set(int index, ImageEntry entry) {
        List<String> strings = new ArrayList<>(IMAGES.getStrings());
        strings.set(index, entry.serialize());
        write(strings);
    }

    public static void remove(int index) {
        List<String> strings = new ArrayList<>(IMAGES.getStrings());
        strings.remove(index);
        write(strings);
    }

    public static int addAll(List<ImageEntry> entries) {
        List<String> strings = new ArrayList<>(IMAGES.getStrings());
        for (ImageEntry entry : entries) {
            strings.add(entry.withName(uniqueName(strings, entry.name(), -1)).serialize());
        }
        write(strings);
        return strings.size() - 1;
    }

    public static String uniqueName(String desired, int exceptIndex) {
        return uniqueName(IMAGES.getStrings(), desired, exceptIndex);
    }

    private static String uniqueName(List<String> strings, String desired, int exceptIndex) {
        String name = desired;
        while (isTaken(strings, name, exceptIndex)) {
            name += "_";
        }
        return name;
    }

    private static boolean isTaken(List<String> strings, String name, int exceptIndex) {
        for (int i = 0; i < strings.size(); i++) {
            if (i == exceptIndex) continue;
            ImageEntry entry = ImageEntry.parse(strings.get(i));
            if (entry != null && entry.name().equals(name)) return true;
        }
        return false;
    }

    private static void write(List<String> strings) {
        IMAGES.setStrings(strings);
        LucidityConfigs.saveToFile();
    }
}
