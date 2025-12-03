package ioC;

import java.util.HashMap;
import java.util.Map;

public class HomemadeIoCContainer implements IoCContainer{
    // toate definițiile de bean cunoscute de container
    private Map<String, BeanDefinition> definitions = new HashMap<>();

    // instanțele create (le tratăm ca SINGLETONS)
    private final Map<String, Object> singletons = new HashMap<>();

    public HomemadeIoCContainer(String xmlConfigPath) {
        this.definitions = XmlConfigParser.parse(xmlConfigPath);
    }

    @Override
    public Object getBean(String id) {
        // 1. dacă avem deja instanța creată → o returnăm
        if (singletons.containsKey(id)) {
            return singletons.get(id);
        }

        // 2. căutăm definiția
        BeanDefinition def = definitions.get(id);
        if (def == null) {
            throw new RuntimeException("No bean with id: " + id);
        }

        // 3. o creăm
        Object instance = createBean(def);

        // 4. o punem în cache (singleton)
        singletons.put(id, instance);

        return instance;
    }

    @Override
    public <T> T getBean(Class<T> type) {
        // căutăm toate definițiile care corespund tipului cerut
        BeanDefinition chosen = null;

        for (BeanDefinition def : definitions.values()) {
            boolean matchesClass = def.getClassName().equals(type.getName());
            boolean matchesInterface = type.getName().equals(def.getInterfaceName());

            if (matchesClass || matchesInterface) {
                if (chosen == null) {
                    chosen = def;
                }
                // dacă avem mai multe, alegem pe cel marcat primary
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
            // 1. creăm instanța cu reflection
            Class<?> clazz = Class.forName(def.getClassName());
            Object instance = clazz.getDeclaredConstructor().newInstance();

            // 2. parcurgem proprietățile (property-urile)
            for (PropertyValue pv : def.getProperties().values()) {
                injectProperty(instance, pv);
            }

            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bean: " + def.getId(), e);
        }
    }

    /**
     * Injectează o singură proprietate (un <property>) în obiectul dat.
     */
    private void injectProperty(Object instance, PropertyValue pv) throws Exception {
        Class<?> clazz = instance.getClass();
        String setterName = "set" + capitalize(pv.getName());

        // pv.getRef() = numele interfeței cerute, ex. "movies.MovieFinder"
        String requiredInterface = pv.getRef();
        if (requiredInterface == null) {
            return;
        }

        // Alegem implementarea potrivită pentru această interfață:
        BeanDefinition implDef = chooseImplementationForInterface(requiredInterface);

        // Luăm (sau creăm) instanța acelui bean (respectă și singleton cache-ul)
        Object dependency = getBean(implDef.getId());

        // Găsim setter-ul și injectăm
        java.lang.reflect.Method setter = findSetter(clazz, setterName, dependency.getClass());
        setter.invoke(instance, dependency);
    }

    /**
     * Găsește un setter cu numele dat și un singur parametru.
     * Încercăm mai întâi cu tipul exact, apoi orice metodă cu numele respectiv.
     */
    private java.lang.reflect.Method findSetter(Class<?> clazz, String setterName, Class<?> paramType) throws NoSuchMethodException {
        try {
            return clazz.getMethod(setterName, paramType);
        } catch (NoSuchMethodException e) {
            // fallback: căutăm orice metodă cu numele setterName și 1 parametru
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
                // primul canditat
                if (chosen == null) {
                    chosen = def;
                }
                // dacă e primary, îl preferăm clar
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
                def.getProperties().values().forEach(pv -> {
                    System.out.println("    " + pv.getName()
                            + " -> REQUIRES interface '" + pv.getRef() + "'");
                });
            }
            System.out.println();
        }
        System.out.println("=== End of container composition ===");
        System.out.println();
    }

}
