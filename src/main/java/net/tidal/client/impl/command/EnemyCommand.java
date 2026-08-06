package net.tidal.client.impl.command;

import net.tidal.client.impl.command.abstracts.AbstractSocialCommand;
import net.tidal.client.impl.social.SocialManager;

public class EnemyCommand extends AbstractSocialCommand {
   public EnemyCommand() {
      super(SocialManager.SocialType.ENEMY);
   }
}
