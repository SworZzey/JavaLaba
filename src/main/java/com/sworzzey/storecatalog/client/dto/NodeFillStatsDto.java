package com.sworzzey.storecatalog.client.dto;

public record NodeFillStatsDto(int nodeCount, int leafCount, int height, int[] distribution, double averageFillPercent) {
}
