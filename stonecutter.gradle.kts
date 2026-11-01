plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.19.3" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.19.3" apply false
    id("me.modmuss50.mod-publish-plugin") version "1.0.+" apply false
}

stonecutter active "1.21.11"

// 多版本一起发时，让新版本最后发布
stonecutter tasks {
    order("publishModrinth")
}

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    swaps["mod_version"] = "\"" + property("mod.version") + "\";"
    swaps["minecraft"] = "\"" + node.metadata.version + "\";"
    constants["release"] = property("mod.id") != "template"
    dependencies["fapi"] = node.project.property("deps.fabric_api") as String

    listOf(
        "context.drawString(" to "context.text(",
        "super.render(drawContext, mouseX, mouseY, partialTicks)" to "super.extractRenderState(drawContext, mouseX, mouseY, partialTicks)",
        "super.renderBackground(" to "super.extractBackground(",
        ".renderPanorama(" to ".extractPanorama(",
        ".renderMenuBackground(" to ".extractMenuBackground(",
        "import net.minecraft.client.gui.GuiGraphics;" to "import net.minecraft.client.gui.GuiGraphicsExtractor;",
        "GuiGraphics " to "GuiGraphicsExtractor ",
        "GuiGraphics." to "GuiGraphicsExtractor.",
        "net.minecraft.world.level.BlockAndTintGetter" to "net.minecraft.client.renderer.block.BlockAndTintGetter",
        "net.minecraft.client.renderer.state.CameraRenderState" to "net.minecraft.client.renderer.state.level.CameraRenderState",
        "net.minecraft.client.renderer.block.model.BlockStateModel" to "net.minecraft.client.renderer.block.dispatch.BlockStateModel",
        "net.minecraft.client.renderer.block.model.BakedQuad" to "net.minecraft.client.resources.model.geometry.BakedQuad",
        "import net.minecraft.client.renderer.LightTexture;" to "import net.minecraft.util.LightCoordsUtil;",
        "LightTexture.FULL_BRIGHT" to "LightCoordsUtil.FULL_BRIGHT",
        "LightTexture.FULL_BLOCK" to "LightCoordsUtil.pack(15, 0)",
        "net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper" to "net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper",
        "KeyBindingHelper.registerKeyBinding(" to "KeyMappingHelper.registerKeyMapping(",
        "FabricDataOutput" to "FabricPackOutput",
        "DefaultVertexFormat.NEW_ENTITY" to "DefaultVertexFormat.ENTITY",
        "new ChunkPos(trace.initial)" to "ChunkPos.containing(trace.initial)"
    ).forEach { (old, new) ->
        replacements.string {
            direction = eval(current.version, ">=26.1")
            replace(old, new)
        }
    }
}
