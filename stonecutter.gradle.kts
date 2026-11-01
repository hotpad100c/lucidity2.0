plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.19.3" apply false
    id("me.modmuss50.mod-publish-plugin") version "1.0.+" apply false
}

stonecutter active "26.1"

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
        "BlockEntityType.CALIBRATED_SCULK_SENSOR" to "net.minecraft.world.level.block.entity.BlockEntityTypes.CALIBRATED_SCULK_SENSOR",
        "BlockEntityType.SCULK_SENSOR" to "net.minecraft.world.level.block.entity.BlockEntityTypes.SCULK_SENSOR",
        "BlockEntityType.SCULK_SHRIEKER" to "net.minecraft.world.level.block.entity.BlockEntityTypes.SCULK_SHRIEKER",
        "EntityType.BREEZE_WIND_CHARGE" to "net.minecraft.world.entity.EntityTypes.BREEZE_WIND_CHARGE",
        "EntityType.WIND_CHARGE" to "net.minecraft.world.entity.EntityTypes.WIND_CHARGE",
        "import fi.dy.masa.malilib.util.JsonUtils;" to "import fi.dy.masa.malilib.util.data.json.JsonUtils;"
    ).forEach { (old, new) ->
        replacements.string {
            direction = eval(current.version, ">=26.2")
            replace(old, new)
        }
    }
}
