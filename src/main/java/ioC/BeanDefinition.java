package ioC;

import java.util.LinkedHashMap;
import java.util.Map;

public class BeanDefinition {
    private final String id;
    private final String className;
    private String interfaceName;
    private boolean primary;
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
