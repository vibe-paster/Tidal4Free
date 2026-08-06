package net.tidal.client.impl.command;

import net.tidal.client.impl.command.abstracts.AbstractSocialCommand;
import net.tidal.client.impl.social.SocialManager;

public class FriendCommand extends AbstractSocialCommand {
   public FriendCommand() {
      super(SocialManager.SocialType.FRIEND);
   }
}
