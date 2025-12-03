package ioC;

import java.util.LinkedHashMap;
import java.util.Map;

public class BeanDefinition {
    private final String id;            // ex: "movieLister"
    private final String className;     // ex: "movies.MovieLister"
    private String interfaceName;       // ex: "movies.MovieFinder" (opțional)
    private boolean primary;            // ex: primary="true"
    // cheie = numele property-ului ("finder"), valoare = PropertyValue
    private final Map<String, PropertyValue> properties = new LinkedHashMap<>();

    public BeanDefinition(String id, String className) {
        this.id = id;
        this.className = className;
    }

    public String getId() {
        return id;
    }

    public String getClassName() {
        return className;
    }

    public String getInterfaceName() {
        return interfaceName;
    }

    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    public Map<String, PropertyValue> getProperties() {
        return properties;
    }

    public void addProperty(PropertyValue pv) {
        properties.put(pv.getName(), pv);
    }
}
