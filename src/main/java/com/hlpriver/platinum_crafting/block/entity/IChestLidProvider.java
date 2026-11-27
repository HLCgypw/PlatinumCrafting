package com.hlpriver.platinum_crafting.block.entity;

/**
 * Implemented by chest-like block entities that can animate a lid.
 * <p>
 * This is deliberately a mod-owned interface (instead of vanilla's client-only
 * {@code IChestLid}) so that the tile entity can still be loaded on a
 * dedicated server.
 */
public interface IChestLidProvider {
    /**
     * @param partialTicks partial tick time supplied by the renderer
     * @return a value between 0 (closed) and 1 (fully open)
     */
    float getLidAngle(float partialTicks);
}
