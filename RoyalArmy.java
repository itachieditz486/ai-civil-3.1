package dev.unstablekingdoms.game;
import fakes.World;
public final class RoyalArmy {
    public static String[] ORDERS = {"follow", "hold", "charge"}; public static String[] CATS = {"infantry", "archers"}; public static Object[] RECRUITERS = new Object[2];
    public static boolean ours(String n) { return World.royal.contains(n); }
}
