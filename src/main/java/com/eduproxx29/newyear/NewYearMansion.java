package com.eduproxx29.newyear;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.util.Arrays;
import java.util.Random;

public class NewYearMansion extends JavaPlugin implements Listener, CommandExecutor {

    private static final double MANSION_X = -725.0;
    private static final double MANSION_Y = 138.0;
    private static final double MANSION_Z = 422.0;
    private static final double SAFE_RADIUS = 100.0;

    private boolean eventActive = false;
    private BukkitRunnable fireworkTask;
    private final Random random = new Random();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("anonuevo") != null) {
            getCommand("anonuevo").setExecutor(this);
        }
        getLogger().info("NewYearMansion v1.0.0 habilitado para Biodibujitos.");
    }

    @Override
    public void onDisable() {
        stopFireworks();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§eUso: §f/anonuevo <iniciar|ir|mensaje|stop|status>");
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "iniciar" -> {
                if (!sender.hasPermission("op") && sender instanceof Player p && !p.isOp()) {
                    p.sendMessage("§cSolo un operador puede iniciar el evento.");
                    return true;
                }
                startEvent();
            }
            case "ir" -> {
                if (sender instanceof Player p) {
                    World w = Bukkit.getWorld("world");
                    if (w != null) {
                        p.teleport(new Location(w, MANSION_X + 0.5, MANSION_Y + 1.0, MANSION_Z + 0.5));
                        p.playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.2f);
                        p.sendMessage("§a¡Bienvenido a la §6Mansión Celestial de Año Nuevo§a!");
                    }
                } else {
                    sender.sendMessage("Este comando es solo para jugadores.");
                }
            }
            case "mensaje" -> {
                if (!sender.hasPermission("op") && sender instanceof Player p && !p.isOp()) {
                    p.sendMessage("§cSolo un operador puede enviar anuncios en pantalla.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§eUso: §f/anonuevo mensaje <texto>");
                    return true;
                }
                String msg = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                Title title = Title.title(
                        Component.text("§6§lAÑO NUEVO 2027"),
                        Component.text("§f" + msg),
                        Title.Times.times(Duration.ofMillis(400), Duration.ofSeconds(4), Duration.ofMillis(600))
                );
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.showTitle(title);
                    p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
                }
                Bukkit.broadcast(Component.text("§6§l[AÑO NUEVO] §f" + msg));
            }
            case "stop" -> {
                if (!sender.hasPermission("op") && sender instanceof Player p && !p.isOp()) {
                    p.sendMessage("§cSolo un operador puede detener el evento.");
                    return true;
                }
                stopEvent();
                sender.sendMessage("§eEvento de Año Nuevo detenido.");
            }
            case "status" -> {
                sender.sendMessage("§6[Año Nuevo] §fEstado: " + (eventActive ? "§aACTIVO (Zona pacífica encendida)" : "§cINACTIVO"));
                sender.sendMessage("§6[Año Nuevo] §fUbicación: §eX:" + (int) MANSION_X + " Y:" + (int) MANSION_Y + " Z:" + (int) MANSION_Z);
            }
            default -> sender.sendMessage("§eUso: §f/anonuevo <iniciar|ir|mensaje|stop|status>");
        }
        return true;
    }

    private void startEvent() {
        eventActive = true;
        World w = Bukkit.getWorld("world");

        // Limpiar mobs hostiles ya existentes cerca de la mansión
        if (w != null) {
            Location center = new Location(w, MANSION_X, MANSION_Y, MANSION_Z);
            for (Entity e : w.getNearbyEntities(center, SAFE_RADIUS, 80, SAFE_RADIUS)) {
                if (e instanceof Monster) {
                    e.remove();
                }
            }
        }

        // Anuncio en pantalla para todos
        Title title = Title.title(
                Component.text("§e§l¡FELIZ AÑO NUEVO 2027!"),
                Component.text("§6La Mansión Celestial está abierta · Usa /anonuevo ir"),
                Title.Times.times(Duration.ofSeconds(1), Duration.ofSeconds(5), Duration.ofSeconds(1))
        );

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.showTitle(title);
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        }

        Bukkit.broadcast(Component.text("§b§l[AÑO NUEVO] §f¡Bienvenidos a §eBiodibujitos§f! Usa §a/anonuevo ir §fpara subir a la Mansión Celestial (zona pacífica) y participar en los sorteos."));

        startFireworks();
    }

    private void stopEvent() {
        eventActive = false;
        stopFireworks();
        Bukkit.broadcast(Component.text("§6§l[AÑO NUEVO] §7El evento ha concluido. ¡Gracias por celebrar en Biodibujitos!"));
    }

    private void startFireworks() {
        stopFireworks();
        fireworkTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!eventActive) {
                    cancel();
                    return;
                }
                World w = Bukkit.getWorld("world");
                if (w == null) return;

                double ox = (random.nextDouble() * 24) - 12;
                double oz = (random.nextDouble() * 24) - 12;
                Location loc = new Location(w, MANSION_X + ox, MANSION_Y + 2, MANSION_Z + oz);

                w.spawn(loc, Firework.class, fw -> {
                    FireworkMeta meta = fw.getFireworkMeta();
                    meta.setPower(1 + random.nextInt(2));
                    meta.addEffect(FireworkEffect.builder()
                            .withColor(Color.YELLOW, Color.AQUA, Color.RED)
                            .withFade(Color.WHITE)
                            .with(FireworkEffect.Type.BALL_LARGE)
                            .flicker(true)
                            .trail(true)
                            .build());
                    fw.setFireworkMeta(meta);
                });
            }
        };
        fireworkTask.runTaskTimer(this, 20L, 60L); // un fuego artificial cada 3 segundos
    }

    private void stopFireworks() {
        if (fireworkTask != null) {
            fireworkTask.cancel();
            fireworkTask = null;
        }
    }

    private boolean isInSafeZone(Location loc) {
        if (!eventActive || loc.getWorld() == null || !loc.getWorld().getName().equals("world")) return false;
        double dx = loc.getX() - MANSION_X;
        double dz = loc.getZ() - MANSION_Z;
        return (dx * dx + dz * dz) <= (SAFE_RADIUS * SAFE_RADIUS);
    }

    // Bloquea el spawn de mobs hostiles en la Mansión
    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getEntity() instanceof Monster && isInSafeZone(event.getLocation())) {
            event.setCancelled(true);
        }
    }

    // Bloquea el PvP en la Mansión
    @EventHandler
    public void onPvp(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            if (isInSafeZone(event.getEntity().getLocation())) {
                event.setCancelled(true);
            }
        }
    }
}
