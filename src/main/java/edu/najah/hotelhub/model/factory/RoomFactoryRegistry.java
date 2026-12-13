package edu.najah.hotelhub.model.factory;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Looks up the factory for a TYPE code. New room types are registered in Main only. */
public class RoomFactoryRegistry {

    private final Map<String, RoomFactory> factories = new LinkedHashMap<>();

    public RoomFactoryRegistry(Collection<? extends RoomFactory> factories) {
        factories.forEach(f -> this.factories.put(f.typeCode().toUpperCase(Locale.ROOT), f));
    }

    public Optional<RoomFactory> forType(String typeCode) {
        return Optional.ofNullable(factories.get(typeCode.trim().toUpperCase(Locale.ROOT)));
    }

    public Collection<RoomFactory> all() {
        return Collections.unmodifiableCollection(factories.values());
    }
}
