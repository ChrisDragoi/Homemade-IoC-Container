package ioC;

public class PropertyValue {
    private final String name;
    private final String ref;

    public PropertyValue(String name, String ref) {
        this.name = name;
        this.ref = ref;
    }

    public String getName() {
        return name;
    }

    public String getRef() {
        return ref;
    }

    public boolean isRef() {
        return ref != null;
    }

}
