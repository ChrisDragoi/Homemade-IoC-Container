package ioC;

import java.util.HashMap;
import java.util.Map;

public class HomemadeIoCContainer implements IoCContainer{
    private final Map<String, BeanDefinition> definitions;
    private final Map<String, Object> singletons = new HashMap<>();

    public HomemadeIoCContainer(String xmlConfigPath) {
        this.definitions = XmlConfigParser.parse(xmlConfigPath);
    }

    @Override
    public Object getBean(String id) {
        if (singletons.containsKey(id)) {
            return singletons.get(id);
        }

        BeanDefinition def = definitions.get(id);
        if (def == null) {
            throw new RuntimeException("No bean with id: " + id);
        }

        Object instance = createBean(def);

        singletons.put(id, instance);

        return instance;
    }

    @Override
    public <T> T getBean(Class<T> type) {
        BeanDefinition chosen = null;

        for (BeanDefinition def : definitions.values()) {
            boolean matchesClass = def.getClassName().equals(type.getName());
            boolean matchesInterface = type.getName().equals(def.getInterfaceName());

            if (matchesClass || matchesInterface) {
                if (chosen == null) {
                    chosen = def;
                }
                if (def.isPrimary()) {
                    chosen = def;
                    break;
                }
            }
        }
        if (chosen == null) {
            throw new RuntimeException("No bean for type: " + type.getName());
        }
        return type.cast(getBean(chosen.getId()));
    }

    private Object createBean(BeanDefinition def) {
        try {
            Class<?> clazz = Class.forName(def.getClassName());
            Object instance = clazz.getDeclaredConstructor().newInstance();

            for (PropertyValue pv : def.getProperties().values()) {
                injectProperty(instance, pv);
            }

            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bean: " + def.getId(), e);
        }
    }

    private void injectProperty(Object instance, PropertyValue pv) throws Exception {
        Class<?> clazz = instance.getClass();
        String setterName = "set" + capitalize(pv.getName());

        String requiredInterface = pv.getRef();
        if (requiredInterface == null) {
            return;
        }

        BeanDefinition implDef = chooseImplementationForInterface(requiredInterface);

        //Recursion to find all dependencies.
        Object dependency = getBean(implDef.getId());

        java.lang.reflect.Method setter = findSetter(clazz, setterName, dependency.getClass());
        setter.invoke(instance, dependency);
    }

    private java.lang.reflect.Method findSetter(Class<?> clazz, String setterName, Class<?> paramType) throws NoSuchMethodException {
        try {
            return clazz.getMethod(setterName, paramType);
        } catch (NoSuchMethodException e) {
            for (java.lang.reflect.Method m : clazz.getMethods()) {
                if (m.getName().equals(setterName) && m.getParameterCount() == 1) {
                    return m;
                }
            }
            throw e;
        }
    }

    private BeanDefinition chooseImplementationForInterface(String requiredInterface) {
        BeanDefinition chosen = null;

        for (BeanDefinition def : definitions.values()) {
            if (requiredInterface.equals(def.getInterfaceName())) {
                if (chosen == null) {
                    chosen = def;
                }
                if (def.isPrimary()) {
                    chosen = def;
                    break;
                }
            }
        }

        if (chosen == null) {
            throw new RuntimeException("No bean provides interface: " + requiredInterface);
        }

        return chosen;
    }


    private String capitalize(String name) {
        if (name == null || name.isEmpty()) return name;
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    public void printComposition() {
        System.out.println("=== Container composition ===");
        for (BeanDefinition def : definitions.values()) {
            System.out.println("Bean id = " + def.getId()
                    + ", class = " + def.getClassName());

            if (def.getInterfaceName() != null) {
                System.out.println("  PROVIDES interface = " + def.getInterfaceName());
            }

            if (def.isPrimary()) {
                System.out.println("  (primary implementation)");
            }

            if (def.getProperties().isEmpty()) {
                System.out.println("  (no dependencies)");
            } else {
                System.out.println("  dependencies:");
                def.getProperties().values().forEach(pv -> System.out.println("    " + pv.getName()
                        + " -> REQUIRES interface '" + pv.getRef() + "'"));
            }
            System.out.println();
        }
        System.out.println("=== End of container composition ===");
        System.out.println();
    }

}
