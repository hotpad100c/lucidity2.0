package ml.mypals.lucidity.features.imageRender;

import ml.mypals.lucidity.Lucidity;
import net.minecraft.client.Minecraft;
//? if >=26.3 {
/*import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;
*///?} else {
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
//?}

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class ImageFileChooser {
    private static final String[] EXTENSIONS = {"png", "jpg", "jpeg", "gif", "bmp"};
    private static final AtomicBoolean OPEN = new AtomicBoolean();
    //? if >=26.3 {
    /*private static final SDL_DialogFileCallback CALLBACK = SDL_DialogFileCallback.create(ImageFileChooser::onDialogResult);
    private static Consumer<Selection> pending;
    private static SDL_DialogFileFilter.Buffer pendingFilter;
    *///?}

    public record Selection(List<String> accepted, List<String> rejected) {
    }

    private ImageFileChooser() {
    }

    public static boolean open(String title, String filterDescription, boolean multiple, Consumer<Selection> onSelected) {
        if (!OPEN.compareAndSet(false, true)) return false;

        //? if >=26.3 {
        /*showDialog(title, filterDescription, multiple, onSelected);
        *///?} else {
        Thread thread = new Thread(() -> {
            List<String> paths = null;
            try {
                String result = showDialog(title, filterDescription, multiple);
                if (result != null) paths = Arrays.asList(result.split("\\|"));
            } catch (Throwable throwable) {
                Lucidity.LOGGER.error("Failed to open the image file dialog", throwable);
            }
            OPEN.set(false);
            if (paths != null) deliver(paths, onSelected);
        }, "Lucidity image file dialog");
        thread.setDaemon(true);
        thread.start();
        //?}
        return true;
    }

    //? if >=26.3 {
    /*private static void showDialog(String title, String filterDescription, boolean multiple, Consumer<Selection> onSelected) {
        pending = onSelected;
        pendingFilter = SDL_DialogFileFilter.malloc(1);
        pendingFilter.get(0)
                .name(MemoryUtil.memUTF8(filterDescription))
                .pattern(MemoryUtil.memUTF8(String.join(";", EXTENSIONS)));

        int properties = SDLProperties.SDL_CreateProperties();
        SDLProperties.SDL_SetPointerProperty(properties, SDLDialog.SDL_PROP_FILE_DIALOG_FILTERS_POINTER, pendingFilter.address());
        SDLProperties.SDL_SetNumberProperty(properties, SDLDialog.SDL_PROP_FILE_DIALOG_NFILTERS_NUMBER, 1);
        SDLProperties.SDL_SetPointerProperty(properties, SDLDialog.SDL_PROP_FILE_DIALOG_WINDOW_POINTER, Minecraft.getInstance().getWindow().handle());
        SDLProperties.SDL_SetBooleanProperty(properties, SDLDialog.SDL_PROP_FILE_DIALOG_MANY_BOOLEAN, multiple);
        SDLProperties.SDL_SetStringProperty(properties, SDLDialog.SDL_PROP_FILE_DIALOG_TITLE_STRING, title);
        SDLDialog.SDL_ShowFileDialogWithProperties(SDLDialog.SDL_FILEDIALOG_OPENFILE, CALLBACK, 0L, properties);
        SDLProperties.SDL_DestroyProperties(properties);
    }

    private static void onDialogResult(long userdata, long fileList, int filter) {
        Consumer<Selection> onSelected = pending;
        List<String> paths = new ArrayList<>();
        if (fileList == 0L) {
            Lucidity.LOGGER.error("Failed to open the image file dialog: {}", SDLError.SDL_GetError());
        } else {
            for (int i = 0; ; i++) {
                long path = MemoryUtil.memGetAddress(fileList + (long) i * org.lwjgl.system.Pointer.POINTER_SIZE);
                if (path == 0L) break;
                paths.add(MemoryUtil.memUTF8(path));
            }
        }

        MemoryUtil.memFree(pendingFilter.get(0).name());
        MemoryUtil.memFree(pendingFilter.get(0).pattern());
        pendingFilter.free();
        OPEN.set(false);

        if (paths.isEmpty()) return;
        Thread thread = new Thread(() -> deliver(paths, onSelected), "Lucidity image file check");
        thread.setDaemon(true);
        thread.start();
    }
    *///?} else {
    private static String showDialog(String title, String filterDescription, boolean multiple) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer patterns = stack.mallocPointer(EXTENSIONS.length);
            for (String extension : EXTENSIONS) {
                patterns.put(stack.UTF8("*." + extension));
            }
            patterns.flip();
            return TinyFileDialogs.tinyfd_openFileDialog(title, null, patterns, filterDescription, multiple);
        }
    }
    //?}

    private static void deliver(List<String> paths, Consumer<Selection> onSelected) {
        List<String> accepted = new ArrayList<>();
        List<String> rejected = new ArrayList<>();
        for (String path : paths) {
            (isSupported(path) ? accepted : rejected).add(path);
        }
        Selection selection = new Selection(accepted, rejected);
        Minecraft.getInstance().execute(() -> onSelected.accept(selection));
    }

    private static boolean isSupported(String path) {
        if (path.contains(";")) return false;
        MediaTypeDetector.MediaType type = MediaTypeDetector.detectMediaType(path);
        if (type != MediaTypeDetector.MediaType.IMAGE && type != MediaTypeDetector.MediaType.GIF) return false;
        try (ImageInputStream stream = ImageIO.createImageInputStream(new File(path))) {
            return stream != null && ImageIO.getImageReaders(stream).hasNext();
        } catch (IOException e) {
            return false;
        }
    }
}
