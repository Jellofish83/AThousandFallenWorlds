package com.github.jellofish83.fallenworlds.core.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

import java.util.*;
import java.util.function.Function;

public final class JsonDefinitionLoader<T> extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().create();
    private final String directory;
    private final Function<JsonElement, T> parser;
    private volatile Map<ResourceLocation, T> definitions = Map.of();

    public JsonDefinitionLoader(String directory, Function<JsonElement, T> parser) {
        super(GSON, directory);

        this.directory = directory;
        this.parser = parser;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> pObject, ResourceManager pResourceManager, ProfilerFiller pProfiler) {
        Map<ResourceLocation, T> loadedDefinitions = new HashMap<>();
        List<String> errors = new ArrayList<>();

        for(Map.Entry<ResourceLocation, JsonElement> entry : pObject.entrySet()) {
            ResourceLocation id = entry.getKey();

            try {
                T definition = parser.apply(entry.getValue());

                if(definition == null) {
                    throw new IllegalArgumentException("Parser returned null");
                }

                loadedDefinitions.put(id, definition);
            } catch(RuntimeException exception) {
                errors.add(id + ": " + exception.getMessage());
                LOGGER.error("Failed to load ATFW definition {} from {}", id, directory, exception);
            }
        }

        if(!errors.isEmpty()) {
            throw new IllegalStateException("Failed to load: " + directory + " definitions:\n"
                    + String.join("\n", errors));
        }

        definitions = Map.copyOf(loadedDefinitions);
        LOGGER.info("Loaded {} ATFW definitions from {}", definitions.size(), directory);
    }

    public Optional<T> get(ResourceLocation id) {
        return Optional.ofNullable(definitions.get(id));
    }

    public boolean contains(ResourceLocation id) {
        return definitions.containsKey(id);
    }

    public Set<ResourceLocation> ids() {
        return definitions.keySet();
    }

    public int size() {
        return definitions.size();
    }
}
