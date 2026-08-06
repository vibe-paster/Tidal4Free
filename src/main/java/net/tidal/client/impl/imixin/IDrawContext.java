package net.tidal.client.impl.imixin;

import net.minecraft.client.render.VertexConsumerProvider;

@IMixin
public interface IDrawContext {
   VertexConsumerProvider.Immediate getVertexConsumerProvider();
}
