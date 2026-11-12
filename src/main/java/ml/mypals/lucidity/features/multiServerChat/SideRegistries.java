package ml.mypals.lucidity.features.multiServerChat;

import net.minecraft.client.multiplayer.ClientRegistryLayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class SideRegistries {
    private final Map<ResourceKey<? extends Registry<?>>, List<RegistrySynchronization.PackedRegistryEntry>> entries = new HashMap<>();
    private final Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags = new HashMap<>();

    void appendContents(ResourceKey<? extends Registry<?>> registry, List<RegistrySynchronization.PackedRegistryEntry> elements) {
        this.entries.computeIfAbsent(registry, key -> new ArrayList<>()).addAll(elements);
    }

    void appendTags(Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags) {
        this.tags.putAll(tags);
    }

    RegistryAccess.Frozen load() {
        LayeredRegistryAccess<ClientRegistryLayer> base = ClientRegistryLayer.createRegistryAccess();
        RegistryAccess.Frozen context = base.getAccessForLoading(ClientRegistryLayer.REMOTE);
        Map<ResourceKey<? extends Registry<?>>, RegistryDataLoader.NetworkedRegistryData> toLoad = new HashMap<>();
        this.entries.forEach((key, elements) -> toLoad.put(key, new RegistryDataLoader.NetworkedRegistryData(elements, TagNetworkSerialization.NetworkPayload.EMPTY)));
        List<Registry.PendingTags<?>> staticTags = new ArrayList<>();
        this.tags.forEach((key, payload) -> {
            if (payload.isEmpty()) {
                return;
            }
            if (RegistrySynchronization.isNetworkable(key)) {
                RegistryDataLoader.NetworkedRegistryData previous = toLoad.get(key);
                toLoad.put(key, new RegistryDataLoader.NetworkedRegistryData(previous != null ? previous.elements() : List.of(), payload));
            } else {
                staticTags.add(prepareTags(context, key, payload));
            }
        });

        List<HolderLookup.RegistryLookup<?>> lookups = TagLoader.buildUpdatedLookups(context, staticTags);
        RegistryAccess.Frozen received = RegistryDataLoader.load(toLoad, ResourceProvider.EMPTY, lookups,
                RegistryDataLoader.SYNCHRONIZED_REGISTRIES, Util.backgroundExecutor()).join();
        RegistryAccess.Frozen registries = base.replaceFrom(ClientRegistryLayer.REMOTE, received).compositeAccess().freeze();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries).forEach(pending -> {
            if (RegistrySynchronization.isNetworkable(pending.key())) {
                pending.apply();
            }
        });
        return registries;
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry.PendingTags<T> prepareTags(RegistryAccess.Frozen context, ResourceKey<? extends Registry<?>> key,
                                                           TagNetworkSerialization.NetworkPayload payload) {
        Registry<T> registry = context.lookupOrThrow((ResourceKey<? extends Registry<? extends T>>) key);
        return registry.prepareTagReload(payload.resolve(registry));
    }
}
