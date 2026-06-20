package net.kastelcraft.wingsaddon.region;

import dev.espi.protectionstones.PSRegion;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class ProtectionStonesRegionChecker {

    public boolean canUseWings(Player player) {
        Location location = player.getLocation();
        PSRegion region = PSRegion.fromLocationGroup(location);
        if (region == null) {
            return false;
        }

        return region.isOwner(player.getUniqueId()) || region.isMember(player.getUniqueId());
    }
}
