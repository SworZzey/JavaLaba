package com.sworzzey.storecatalog.client.dto;

public record NodeView(long[] keys, NodeView[] children, boolean hasHiddenChildren, int id) {
}
