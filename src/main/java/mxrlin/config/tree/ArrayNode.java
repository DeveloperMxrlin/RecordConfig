package mxrlin.config.tree;

import mxrlin.config.namemaps.NameMaps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ArrayNode extends ConfigNode {

    private final List<ConfigNode> items = new ArrayList<>();

    public ArrayNode(ConfigNode parent, String segment) {
        super(parent, segment);
    }

    public void add(ConfigNode item) {
        if (item != null) {
            item.setParent(this);
        }
        items.add(item);
    }

    public ConfigNode get(int index) {
        return items.get(index);
    }

    public int size() {
        return items.size();
    }

    public List<ConfigNode> getItems() {
        return Collections.unmodifiableList(items);
    }

    @Override
    protected ConfigNode findChild(String part, NameMaps nameMap) {
        try {
            int idx = Integer.parseInt(part);
            if (idx >= 0 && idx < size()) {
                return get(idx);
            }
        } catch (NumberFormatException ignored) {
        }
        return null;
    }
}