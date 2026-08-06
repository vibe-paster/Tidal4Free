package net.tidal.client.impl.command.util;

import net.tidal.client.api.config.Config;

public interface IConfigParser<T, C extends Config<T>> {
   boolean parseString(C var1, String var2);
}
