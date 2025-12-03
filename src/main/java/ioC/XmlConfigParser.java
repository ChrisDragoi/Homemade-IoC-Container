package ioC;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class XmlConfigParser {
    public static Map<String, BeanDefinition> parse(String xmlPath) {
        Map<String, BeanDefinition> definitions = new HashMap<>();

        try {
            File xmlFile = new File(xmlPath);
            if (!xmlFile.exists()) {
                throw new RuntimeException("Config file not found: " + xmlPath);
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);

            doc.getDocumentElement().normalize();

            // <bean ...> nodes
            NodeList beanNodes = doc.getElementsByTagName("bean");

            for (int i = 0; i < beanNodes.getLength(); i++) {
                Node node = beanNodes.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) continue;

                Element beanElem = (Element) node;

                String id = beanElem.getAttribute("id");

                definitions.put(id, extractBeans(beanElem, id));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse XML config: " + xmlPath, e);
        }

        return definitions;
    }

    private static BeanDefinition extractBeans(Element beanElem, String id) {
        String className = beanElem.getAttribute("class");

        BeanDefinition def = new BeanDefinition(id, className);

        String interfaceName = beanElem.getAttribute("interface");
        if (!interfaceName.isEmpty()) {
            def.setInterfaceName(interfaceName);
        }

        String primaryAttr = beanElem.getAttribute("primary");
        if ("true".equalsIgnoreCase(primaryAttr)) {
            def.setPrimary(true);
        }

        // properties
        NodeList propNodes = beanElem.getElementsByTagName("property");
        for (int i = 0; i < propNodes.getLength(); i++) {
            Node pNode = propNodes.item(i);
            if (pNode.getNodeType() != Node.ELEMENT_NODE) continue;

            Element propElem = (Element) pNode;

            String name = propElem.getAttribute("name");
            String ref = propElem.getAttribute("ref");

            if (ref.isEmpty()) ref = null;

            PropertyValue pv = new PropertyValue(name, ref);
            def.addProperty(pv);
        }
        return def;
    }
}
