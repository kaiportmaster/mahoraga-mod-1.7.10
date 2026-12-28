package mahoraga;

import net.minecraft.entity.player.EntityPlayerMP;

public class Adaptation {
    /** Registers an exposure and returns the damage that gets through. */
    public static double apply(EntityPlayerMP p, State s, Damage type, double amount) {
        int i = type.ordinal();
        double result = s.percent(i) >= 100 ? amount * 0.05 : amount;
        // Continuous damage (fire, drowning) counts as one exposure every 3 seconds.
        boolean fresh = s.lastExposure[i] == 0 || p.ticksExisted - s.lastExposure[i] >= 60;
        if (s.exposures[i] < MahoragaConfig.exposuresNeeded && fresh) {
            s.exposures[i]++;
            s.lastExposure[i] = p.ticksExisted;
            int pct = s.percent(i);
            MahoragaMod.net.sendTo(Packets.Fx.notice(i, pct), p);
            if (pct >= 100) p.worldObj.playSoundAtEntity(p, "random.anvil_land", 1F, 0.6F);
            else p.worldObj.playSoundAtEntity(p, "random.orb", 0.6F, 0.5F);
            Transformation.sync(p, s);
        }
        return result;
    }
}
