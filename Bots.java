package dev.unstablekingdoms.bots;
import fakes.World;
public final class Bots {
    public static boolean isOurs(String n) { return !World.notOurs.contains(n); }
    public static void follow(String bot, String player) { World.calls.add("uk.follow " + bot + "->" + player); }
    public static void attack(String bot, String target) { World.calls.add("uk.attack " + bot + "->" + target); }
}
