package net.tidal.client.api.font;

public record Glyph(int textureWidth, int textureHeight, int width, int height, char value, GlyphCache owner) {
}
