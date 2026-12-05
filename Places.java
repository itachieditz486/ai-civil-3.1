package dev.unstablekingdoms.game;
public final class Places {
    public static final class Pos { public double x, y, z; Pos(double x, double z) { this.x = x; this.z = z; } }
    public static final class Place { public String name; public Pos pos; Place(String n, double x, double z) { name = n; pos = new Pos(x, z); } }
    public static Place byName(String n) { return switch (n.toLowerCase()) { case "sandercrest" -> new Place("Sandercrest", 400, -250); case "north council" -> new Place("North Council", -120, 900); default -> null; }; }
    public static String nearestName(double x, double z) { return "Sandercrest"; }
}
