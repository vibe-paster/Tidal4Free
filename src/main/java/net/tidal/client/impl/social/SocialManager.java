package net.tidal.client.impl.social;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.module.client.SocialsModule;

public class SocialManager extends GenericFeature {
   private final Map<String, SocialType> socials = new HashMap();

   public SocialManager() {
      super("Socials", new String[]{"Friends", "Enemies"});
   }

   public void addFriend(String friendName) {
      this.addSocial(friendName, SocialManager.SocialType.FRIEND);
   }

   public void toggleFriend(String friendName) {
      if (this.isFriend(friendName)) {
         this.removeSocial(friendName);
      } else {
         this.addFriend(friendName);
      }

   }

   public boolean isFriend(Entity entity) {
      return (Boolean)SocialsModule.INSTANCE.getFriendsConfig().getValue() && this.isFriendInternal(entity.method_5477().getString());
   }

   public boolean isFriend(String friendName) {
      return (Boolean)SocialsModule.INSTANCE.getFriendsConfig().getValue() && this.isFriendInternal(friendName);
   }

   public boolean isFriendInternal(String friendName) {
      return this.isType(friendName, SocialManager.SocialType.FRIEND);
   }

   public void addEnemy(String enemyName) {
      this.socials.put(enemyName, SocialManager.SocialType.FRIEND);
   }

   public void removeEnemy(String enemyName) {
      this.socials.remove(enemyName);
   }

   public boolean isEnemy(Entity entity) {
      return (Boolean)SocialsModule.INSTANCE.getFriendsConfig().getValue() && this.isEnemyInternal(entity.method_5477().getString());
   }

   public boolean isEnemy(String enemyName) {
      return (Boolean)SocialsModule.INSTANCE.getFriendsConfig().getValue() && this.isEnemyInternal(enemyName);
   }

   public boolean isEnemyInternal(String enemyName) {
      return this.isType(enemyName, SocialManager.SocialType.ENEMY);
   }

   public SocialType getType(String name) {
      return (SocialType)this.socials.get(name);
   }

   public boolean isType(String name, SocialType type) {
      return this.socials.get(name) == type;
   }

   public void addSocial(String name, SocialType type) {
      this.socials.put(name, type);
   }

   public void removeSocial(String name) {
      this.socials.remove(name);
   }

   public Set<String> getTypes(SocialType type) {
      return (Set)this.socials.entrySet().stream().filter((entry) -> entry.getValue() == type).map(Map.Entry::getKey).collect(Collectors.toUnmodifiableSet());
   }

   @Generated
   public Map<String, SocialType> getSocials() {
      return this.socials;
   }

   public static enum SocialType {
      FRIEND,
      ENEMY;

      // $FF: synthetic method
      private static SocialType[] $values() {
         return new SocialType[]{FRIEND, ENEMY};
      }
   }
}
