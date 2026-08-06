package net.tidal.client.impl;

import net.tidal.client.api.macro.MacroManager;
import net.tidal.client.impl.ac.AnticheatManager;
import net.tidal.client.impl.combat.KitManager;
import net.tidal.client.impl.combat.SafeHoleManager;
import net.tidal.client.impl.combat.TargetManager;
import net.tidal.client.impl.combat.TotemManager;
import net.tidal.client.impl.command.CommandManager;
import net.tidal.client.impl.file.ResourceManager;
import net.tidal.client.impl.interact.InteractManager;
import net.tidal.client.impl.inventory.InventoryManager;
import net.tidal.client.impl.media.MediaManager;
import net.tidal.client.impl.mining.MiningManager;
import net.tidal.client.impl.module.ModuleManager;
import net.tidal.client.impl.movement.MovementManager;
import net.tidal.client.impl.network.NetworkManager;
import net.tidal.client.impl.render.manager.BloomManager;
import net.tidal.client.impl.render.manager.RenderManager;
import net.tidal.client.impl.rotation.RotationManager;
import net.tidal.client.impl.social.SocialManager;
import net.tidal.client.impl.sound.SoundManager;
import net.tidal.client.impl.world.FallDistManager;
import net.tidal.client.impl.world.TickManager;

public class Managers {
   public static NetworkManager NETWORK;
   public static MacroManager MACROS;
   public static ModuleManager MODULES;
   public static CommandManager COMMANDS;
   public static AnticheatManager ANTICHEAT;
   public static RotationManager ROTATION;
   public static InventoryManager INVENTORY;
   public static MovementManager MOVEMENT;
   public static FallDistManager FALL_DIST;
   public static InteractManager INTERACT;
   public static TickManager TICK;
   public static MiningManager MINING;
   public static SafeHoleManager HOLE;
   public static TotemManager TOTEM;
   public static KitManager KIT;
   public static TargetManager TARGETING;
   public static RenderManager RENDER;
   public static BloomManager BLOOM;
   public static MediaManager MEDIA;
   public static SocialManager SOCIAL;
   public static ResourceManager RESOURCE_PACK;
   public static SoundManager SOUND;

   public static void init() {
      NETWORK = new NetworkManager();
      MACROS = new MacroManager();
      MODULES = new ModuleManager();
      COMMANDS = new CommandManager();
      ANTICHEAT = new AnticheatManager();
      ROTATION = new RotationManager();
      INVENTORY = new InventoryManager();
      MOVEMENT = new MovementManager();
      FALL_DIST = new FallDistManager();
      INTERACT = new InteractManager();
      TICK = new TickManager();
      MINING = new MiningManager();
      HOLE = new SafeHoleManager();
      TOTEM = new TotemManager();
      KIT = new KitManager();
      TARGETING = new TargetManager();
      RENDER = new RenderManager();
      BLOOM = new BloomManager();
      MEDIA = new MediaManager();
      SOCIAL = new SocialManager();
      RESOURCE_PACK = new ResourceManager();
      SOUND = new SoundManager();
   }
}
