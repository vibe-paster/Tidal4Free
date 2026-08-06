package net.tidal.client.util.text;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.Generated;
import net.minecraft.text.OrderedText;
import net.minecraft.util.Formatting;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.module.client.ThemeModule;

public final class TextUtil {
   static final Map<Integer, Formatting> COLOR_TO_FORMATTING = (Map)Stream.of(Formatting.values()).filter(Formatting::isColor).collect(ImmutableMap.toImmutableMap(Formatting::getColorValue, Function.identity()));

   public static String parseString(OrderedText text) {
      StringBuilder builder = new StringBuilder();
      text.accept((index, style, codePoint) -> {
         if (style.getColor() != null) {
            builder.append('§');
            int rgb = style.getColor().getRgb();
            int clientColor = ThemeModule.INSTANCE.getPrimaryColor().getRGB();
            int friendsColor = SocialsModule.INSTANCE.getFriendsColor().getRGB();
            if (rgb == (clientColor & 16777215)) {
               builder.append("g");
            } else if (rgb == (friendsColor & 16777215)) {
               builder.append("h");
            } else {
               Formatting formatting = (Formatting)COLOR_TO_FORMATTING.get(rgb);
               if (formatting != null) {
                  builder.append(formatting.getCode());
               }
            }
         } else if (style.isObfuscated()) {
            builder.append('§').append("k");
         } else if (style.isBold()) {
            builder.append('§').append("l");
         } else if (style.isStrikethrough()) {
            builder.append('§').append("m");
         } else if (style.isUnderlined()) {
            builder.append('§').append("n");
         } else if (style.isItalic()) {
            builder.append('§').append("o");
         } else {
            builder.append('§').append("r");
         }

         builder.appendCodePoint(codePoint);
         return true;
      });
      return builder.toString();
   }

   @Generated
   private TextUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
