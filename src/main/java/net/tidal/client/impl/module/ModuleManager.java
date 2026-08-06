package net.tidal.client.impl.module;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedCollection;
import java.util.function.Predicate;
import lombok.Generated;
import net.tidal.client.TidalMod;
import net.tidal.client.api.module.Module;
import net.tidal.client.impl.module.client.AnimationsModule;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.client.impl.module.client.BaritoneModule;
import net.tidal.client.impl.module.client.CapesModule;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.module.client.DiscordModule;
import net.tidal.client.impl.module.client.FontModule;
import net.tidal.client.impl.module.client.HeadlessMCModule;
import net.tidal.client.impl.module.client.HudGuiModule;
import net.tidal.client.impl.module.client.IRCModule;
import net.tidal.client.impl.module.client.InteractionsModule;
import net.tidal.client.impl.module.client.InventoryModule;
import net.tidal.client.impl.module.client.LatencyModule;
import net.tidal.client.impl.module.client.NotificationsModule;
import net.tidal.client.impl.module.client.RotationsModule;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.module.client.SoundsModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.client.TitleScreenModule;
import net.tidal.client.impl.module.combat.AnchorAuraModule;
import net.tidal.client.impl.module.combat.AntiCrystalModule;
import net.tidal.client.impl.module.combat.AutoArmorModule;
import net.tidal.client.impl.module.combat.AutoBowReleaseModule;
import net.tidal.client.impl.module.combat.AutoCrystalModule;
import net.tidal.client.impl.module.combat.AutoDisconnectModule;
import net.tidal.client.impl.module.combat.AutoMineModule;
import net.tidal.client.impl.module.combat.AutoPotModule;
import net.tidal.client.impl.module.combat.AutoTotemModule;
import net.tidal.client.impl.module.combat.AutoTrapModule;
import net.tidal.client.impl.module.combat.AutoXPModule;
import net.tidal.client.impl.module.combat.CriticalsModule;
import net.tidal.client.impl.module.combat.FeetTrapModule;
import net.tidal.client.impl.module.combat.FillerModule;
import net.tidal.client.impl.module.combat.ForceCrawlModule;
import net.tidal.client.impl.module.combat.KeepSprintModule;
import net.tidal.client.impl.module.combat.KeyPearlModule;
import net.tidal.client.impl.module.combat.KeyPotModule;
import net.tidal.client.impl.module.combat.KillAuraModule;
import net.tidal.client.impl.module.combat.MaceSpoofModule;
import net.tidal.client.impl.module.combat.OffhandGappleModule;
import net.tidal.client.impl.module.combat.PearlBlockerModule;
import net.tidal.client.impl.module.combat.PistonCrystalModule;
import net.tidal.client.impl.module.combat.PusherModule;
import net.tidal.client.impl.module.combat.ReplenishModule;
import net.tidal.client.impl.module.combat.SelfFillerModule;
import net.tidal.client.impl.module.combat.SelfTrapModule;
import net.tidal.client.impl.module.exploit.AntiHungerModule;
import net.tidal.client.impl.module.exploit.BacktrackModule;
import net.tidal.client.impl.module.exploit.ChorusControlModule;
import net.tidal.client.impl.module.exploit.FakeLagModule;
import net.tidal.client.impl.module.exploit.MountControlModule;
import net.tidal.client.impl.module.exploit.NoFallModule;
import net.tidal.client.impl.module.exploit.PhaseModule;
import net.tidal.client.impl.module.exploit.ProjectileBoostModule;
import net.tidal.client.impl.module.exploit.ReachModule;
import net.tidal.client.impl.module.hud.ArmorHudModule;
import net.tidal.client.impl.module.hud.ArrayListHudModule;
import net.tidal.client.impl.module.hud.BrandHudModule;
import net.tidal.client.impl.module.hud.CoordsHudModule;
import net.tidal.client.impl.module.hud.CountsHudModule;
import net.tidal.client.impl.module.hud.CrosshairHudModule;
import net.tidal.client.impl.module.hud.DurabilityHudModule;
import net.tidal.client.impl.module.hud.FPSHudModule;
import net.tidal.client.impl.module.hud.MediaHudModule;
import net.tidal.client.impl.module.hud.NotificationsHudModule;
import net.tidal.client.impl.module.hud.PacketsHudModule;
import net.tidal.client.impl.module.hud.PingHudModule;
import net.tidal.client.impl.module.hud.PotionsHudModule;
import net.tidal.client.impl.module.hud.ServerStatusHudModule;
import net.tidal.client.impl.module.hud.SpeedHudModule;
import net.tidal.client.impl.module.hud.TPSHudModule;
import net.tidal.client.impl.module.hud.TextRadarHudModule;
import net.tidal.client.impl.module.hud.WatermarkHudModule;
import net.tidal.client.impl.module.impl.hud.HudModule;
import net.tidal.client.impl.module.misc.AntiAimModule;
import net.tidal.client.impl.module.misc.AutoFishModule;
import net.tidal.client.impl.module.misc.AutoReconnectModule;
import net.tidal.client.impl.module.misc.AutoRespawnModule;
import net.tidal.client.impl.module.misc.BetterChatModule;
import net.tidal.client.impl.module.misc.BetterTabModule;
import net.tidal.client.impl.module.misc.ChestStealerModule;
import net.tidal.client.impl.module.misc.ChestSwapModule;
import net.tidal.client.impl.module.misc.FakePlayerModule;
import net.tidal.client.impl.module.misc.MiddleClickModule;
import net.tidal.client.impl.module.misc.NameProtectModule;
import net.tidal.client.impl.module.misc.NoLagModule;
import net.tidal.client.impl.module.misc.PacketSnifferModule;
import net.tidal.client.impl.module.misc.ShulkerceptionModule;
import net.tidal.client.impl.module.misc.SkinBlinkModule;
import net.tidal.client.impl.module.misc.SpammerModule;
import net.tidal.client.impl.module.misc.XCarryModule;
import net.tidal.client.impl.module.movement.AutoFireworkModule;
import net.tidal.client.impl.module.movement.AvoidModule;
import net.tidal.client.impl.module.movement.ElytraBoostModule;
import net.tidal.client.impl.module.movement.ElytraFlyModule;
import net.tidal.client.impl.module.movement.FakeFlyModule;
import net.tidal.client.impl.module.movement.FastFallModule;
import net.tidal.client.impl.module.movement.FastWebModule;
import net.tidal.client.impl.module.movement.FlightModule;
import net.tidal.client.impl.module.movement.JesusModule;
import net.tidal.client.impl.module.movement.LongJumpModule;
import net.tidal.client.impl.module.movement.NoAccelModule;
import net.tidal.client.impl.module.movement.NoJumpDelayModule;
import net.tidal.client.impl.module.movement.NoSlowModule;
import net.tidal.client.impl.module.movement.ParkourModule;
import net.tidal.client.impl.module.movement.PatherModule;
import net.tidal.client.impl.module.movement.PhaseSnapModule;
import net.tidal.client.impl.module.movement.SafeWalkModule;
import net.tidal.client.impl.module.movement.SpeedModule;
import net.tidal.client.impl.module.movement.SprintModule;
import net.tidal.client.impl.module.movement.StepModule;
import net.tidal.client.impl.module.movement.VelocityModule;
import net.tidal.client.impl.module.movement.YawModule;
import net.tidal.client.impl.module.render.AspectRatioModule;
import net.tidal.client.impl.module.render.BlockESPModule;
import net.tidal.client.impl.module.render.BlockHighlightModule;
import net.tidal.client.impl.module.render.ChamsModule;
import net.tidal.client.impl.module.render.ESPModule;
import net.tidal.client.impl.module.render.FreecamModule;
import net.tidal.client.impl.module.render.FullbrightModule;
import net.tidal.client.impl.module.render.HitFXModule;
import net.tidal.client.impl.module.render.HoleESPModule;
import net.tidal.client.impl.module.render.JumpCircleModule;
import net.tidal.client.impl.module.render.KillEffectModule;
import net.tidal.client.impl.module.render.LogoutPointsModule;
import net.tidal.client.impl.module.render.MineESPModule;
import net.tidal.client.impl.module.render.ModelsModule;
import net.tidal.client.impl.module.render.NametagsModule;
import net.tidal.client.impl.module.render.NoBobModule;
import net.tidal.client.impl.module.render.NoRenderModule;
import net.tidal.client.impl.module.render.NoWeatherModule;
import net.tidal.client.impl.module.render.PhaseESPModule;
import net.tidal.client.impl.module.render.ShadersModule;
import net.tidal.client.impl.module.render.SkyboxModule;
import net.tidal.client.impl.module.render.SwingModule;
import net.tidal.client.impl.module.render.TintModule;
import net.tidal.client.impl.module.render.TracersModule;
import net.tidal.client.impl.module.render.TrailsModule;
import net.tidal.client.impl.module.render.TrajectoriesModule;
import net.tidal.client.impl.module.render.ViewClipModule;
import net.tidal.client.impl.module.render.ViewModelModule;
import net.tidal.client.impl.module.render.ZoomModule;
import net.tidal.client.impl.module.world.AirPlaceModule;
import net.tidal.client.impl.module.world.AutoToolModule;
import net.tidal.client.impl.module.world.FastPlaceModule;
import net.tidal.client.impl.module.world.NoInteractModule;
import net.tidal.client.impl.module.world.NukerModule;
import net.tidal.client.impl.module.world.ScaffoldModule;
import net.tidal.client.impl.module.world.SpeedMineModule;
import net.tidal.client.impl.module.world.TimerModule;
import net.tidal.client.impl.module.world.XRayModule;

public class ModuleManager {
   private final LinkedHashMap<String, Module> allModules = new LinkedHashMap();
   private final List<String> moduleNames = new ArrayList();
   private final List<Module> modules = new ArrayList();
   private final List<HudModule> hudModules = new ArrayList();

   public ModuleManager() {
      if (TidalMod.isBaritonePresent()) {
         this.registerModule(new BaritoneModule());
      }

      this.registerModules(new AnimationsModule(), new AntiCheatModule(), new CapesModule(), new ClickGuiModule(), new DiscordModule(), new FontModule(), new HeadlessMCModule(), new HudGuiModule(), new InteractionsModule(), new InventoryModule(), new IRCModule(), new LatencyModule(), new NotificationsModule(), new RotationsModule(), new SocialsModule(), new SoundsModule(), new ThemeModule(), new TitleScreenModule(), new AnchorAuraModule(), new AntiCrystalModule(), new AutoArmorModule(), new AutoBowReleaseModule(), new AutoCrystalModule(), new AutoDisconnectModule(), new AutoMineModule(), new AutoPotModule(), new AutoTotemModule(), new AutoTrapModule(), new AutoXPModule(), new CriticalsModule(), new FeetTrapModule(), new FillerModule(), new ForceCrawlModule(), new KeepSprintModule(), new KeyPearlModule(), new KeyPotModule(), new KillAuraModule(), new MaceSpoofModule(), new OffhandGappleModule(), new PearlBlockerModule(), new PistonCrystalModule(), new PusherModule(), new ReplenishModule(), new SelfFillerModule(), new SelfTrapModule(), new AntiHungerModule(), new BacktrackModule(), new ChorusControlModule(), new FakeLagModule(), new MountControlModule(), new NoFallModule(), new PhaseModule(), new ProjectileBoostModule(), new ReachModule(), new AntiAimModule(), new AutoFishModule(), new AutoReconnectModule(), new AutoRespawnModule(), new BetterChatModule(), new BetterTabModule(), new ChestSwapModule(), new ChestStealerModule(), new FakePlayerModule(), new MiddleClickModule(), new NameProtectModule(), new NoLagModule(), new PacketSnifferModule(), new ShulkerceptionModule(), new SkinBlinkModule(), new SpammerModule(), new XCarryModule(), new AutoFireworkModule(), new AvoidModule(), new ElytraBoostModule(), new ElytraFlyModule(), new FakeFlyModule(), new FastFallModule(), new FastWebModule(), new FlightModule(), new JesusModule(), new LongJumpModule(), new NoAccelModule(), new NoJumpDelayModule(), new NoSlowModule(), new ParkourModule(), new PatherModule(), new PhaseSnapModule(), new SafeWalkModule(), new SpeedModule(), new SprintModule(), new StepModule(), new VelocityModule(), new YawModule(), new AspectRatioModule(), new BlockESPModule(), new BlockHighlightModule(), new ChamsModule(), new ESPModule(), new FreecamModule(), new FullbrightModule(), new HitFXModule(), new HoleESPModule(), new JumpCircleModule(), new KillEffectModule(), new LogoutPointsModule(), new MineESPModule(), new ModelsModule(), new NametagsModule(), new NoBobModule(), new NoRenderModule(), new NoWeatherModule(), new PhaseESPModule(), new ShadersModule(), new SkyboxModule(), new SwingModule(), new TintModule(), new TracersModule(), new TrailsModule(), new TrajectoriesModule(), new ViewClipModule(), new ViewModelModule(), new ZoomModule(), new AirPlaceModule(), new AutoToolModule(), new FastPlaceModule(), new NoInteractModule(), new NukerModule(), new ScaffoldModule(), new SpeedMineModule(), new TimerModule(), new XRayModule(), new ArmorHudModule(), new ArrayListHudModule(), new BrandHudModule(), new CoordsHudModule(), new CountsHudModule(), new CrosshairHudModule(), new DurabilityHudModule(), new FPSHudModule(), new MediaHudModule(), new NotificationsHudModule(), new PacketsHudModule(), new PingHudModule(), new PotionsHudModule(), new ServerStatusHudModule(), new SpeedHudModule(), new TextRadarHudModule(), new TPSHudModule(), new WatermarkHudModule());

      for(Module module : this.getAllModules()) {
         module.reflectConfigs();
      }

   }

   private void registerModule(Module module) {
      if (module instanceof HudModule hudModule) {
         this.hudModules.add(hudModule);
      } else {
         this.modules.add(module);
         this.moduleNames.add(module.getName());
      }

      this.allModules.put(module.getId(), module);
   }

   private void registerModules(Module... modules) {
      Arrays.stream(modules).forEach(this::registerModule);
   }

   public Module getModule(String id) {
      return (Module)this.allModules.get(id);
   }

   public SequencedCollection<Module> getAllModules() {
      return this.allModules.sequencedValues();
   }

   public List<Module> getModules(Predicate<Module> tester) {
      List<Module> result = new ArrayList();

      for(Module module : this.getAllModules()) {
         if (tester.test(module)) {
            result.add(module);
         }
      }

      return result;
   }

   @Generated
   public List<String> getModuleNames() {
      return this.moduleNames;
   }

   @Generated
   public List<Module> getModules() {
      return this.modules;
   }

   @Generated
   public List<HudModule> getHudModules() {
      return this.hudModules;
   }
}
