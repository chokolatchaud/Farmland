package fr.kevyn.farmland.directives.bateau.course;

import fr.kevyn.farmland.FarmlandMain;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import fr.kevyn.farmland.directives.gameplay.commands.HubCommand;
import fr.kevyn.farmland.doonees.bateaux.BoatGameHashMap;
import fr.kevyn.farmland.doonees.bateaux.StatutBoatGame;
import fr.kevyn.farmland.doonees.regions.GameRegion;
import fr.kevyn.farmland.doonees.regions.GameRegionHashMap;
import fr.kevyn.farmland.doonees.regions.TypeRegion;
import fr.kevyn.farmland.persistance.bateaux.BoatTimeSave;
import fr.kevyn.farmland.persistance.bateaux.DailyBoatTimeSave;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ConfigStartEndZone {
    World world = Bukkit.getWorld("world");

    Location zonespawn1 = new Location(world, 83, 34, -36, 90f, 0f);
    Location zonespawn2 = new Location(world, 83, 34, -39, 90f, 0f);
    Location zonespawn3 = new Location(world, 83, 34, -42, 90f, 0f);
    Location zonespawn4 = new Location(world, 83, 34, -45, 90f, 0f);

    static final GameRegion Waypoint1 = new GameRegion(35,33,-5, 49,36,-3, 0,0,0,"Waypoint1",false,"world",TypeRegion.BoatraceWaypoint,null);
    static final GameRegion Waypoint2 = new GameRegion(78,33,26, 80,36,40, 0,0,0,"Waypoint2",false,"world",TypeRegion.BoatraceWaypoint,null);
    static final GameRegion Waypoint3 = new GameRegion(111,33,-8, 123,38,-6, 0,0,0,"Waypoint3",false,"world",TypeRegion.BoatraceWaypoint,null);

    static final GameRegion finishline = new GameRegion(86,33,-47, 88,38,-33, 0,0,0,"finishlineboat",false,"world",TypeRegion.Boatrace,null);

    HashMap<Integer, Player> playeringame = new HashMap<Integer, Player>();

    HashMap<Player, Integer> progression = new HashMap<Player, Integer>();

    /** Joueurs déjà prévenus qu'il leur manque des points de contrôle, tant qu'ils restent dans la zone d'arrivée. */
    final java.util.Set<java.util.UUID> avertisArrivee = new java.util.HashSet<>();

    /**
     * Vrai s'il faut prévenir le joueur : une seule fois par entrée dans la zone d'arrivée
     * (avant : le message partait tous les 4 ticks, 5 fois par seconde). Sortir de la zone
     * réarme l'avertissement.
     */
    static boolean avertirUneFois(java.util.Set<java.util.UUID> avertis, java.util.UUID joueur, boolean dansArriveeSansPoints) {
        if (!dansArriveeSansPoints) {
            avertis.remove(joueur);
            return false;
        }
        return avertis.add(joueur);
    }

    int timetolaunch = 30;
    int timegame = 0;
    int racestarttime = 0;
    StatutBoatGame status = StatutBoatGame.waitplayer;

    org.bukkit.scheduler.BukkitTask mainTask;
    org.bukkit.scheduler.BukkitTask raceDetectionTask;

    public ConfigStartEndZone(JavaPlugin plugin) {
        BoatGameHashMap.addListgameboat(this);
        fermerBarriere(this); // remet le verre en place pour cette nouvelle course
        starttime(plugin, this);
    }

    public GameRegion getWaypoint1() { return Waypoint1; }
    public GameRegion getWaypoint2() { return Waypoint2; }
    public GameRegion getWaypoint3() { return Waypoint3; }
    public GameRegion getFinishline() { return finishline; }

    public Location getZonespawn1() { return zonespawn1; }
    public Location getZonespawn2() { return zonespawn2; }
    public Location getZonespawn3() { return zonespawn3; }
    public Location getZonespawn4() { return zonespawn4; }

    /** Emplacement de spawn du bateau pour une piste donnee (1 a 4) */
    public Location getZonespawnByPiste(int piste) {
        switch (piste) {
            case 1: return zonespawn1;
            case 2: return zonespawn2;
            case 3: return zonespawn3;
            case 4: return zonespawn4;
            default: return null;
        }
    }

    public World getWorld() { return world; }
    public int getTimetolaunch() { return timetolaunch; }
    public int getTimegame() { return timegame; }
    public void add1secondeTimegame() { this.timegame++; }

    public HashMap<Integer, Player> getPlayeringame() { return playeringame; }
    public HashMap<Player, Integer> getProgression() { return progression; }

    public StatutBoatGame getStatus() { return status; }
    public void setStatus(StatutBoatGame status) { this.status = status; }

    public boolean isPisteLibre(int piste) {
        return !playeringame.containsKey(piste);
    }

    public void killgame(JavaPlugin plugin, ConfigStartEndZone game) {

        if (game.mainTask != null) game.mainTask.cancel();
        if (game.raceDetectionTask != null) game.raceDetectionTask.cancel();
        BoatGameHashMap.removeListgameboat(game);
    }

    public void addplayeringame(ConfigStartEndZone game, Player player, int piste) {
        game.getPlayeringame().put(piste, player);
        game.getProgression().put(player, 0);
    }

    public void removeplayeringame(ConfigStartEndZone game, Player player) {
        HashMap<Integer, Player> map = game.getPlayeringame();
        Iterator<Map.Entry<Integer, Player>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Player> entry = it.next();
            if (entry.getValue().equals(player)) {
                it.remove();
            }
        }
        game.getProgression().remove(player);
    }

    public void removeplayeringame(ConfigStartEndZone game, int piste) {
        Player removed = game.getPlayeringame().remove(piste);
        if (removed != null) {
            game.getProgression().remove(removed);
        }
    }

    public ArrayList<GameRegion> allgetWaypoint(ConfigStartEndZone waypoint) {
        ArrayList<GameRegion> allwaypoint = new ArrayList<GameRegion>();
        allwaypoint.add(Waypoint1);
        allwaypoint.add(Waypoint2);
        allwaypoint.add(Waypoint3);
        return allwaypoint;
    }

    public static int getWaypointIndex(GameRegion waypoint) {
        switch (waypoint.getName()) {
            case "Waypoint1": return 1;
            case "Waypoint2": return 2;
            case "Waypoint3": return 3;
            default: return -1;
        }
    }

    private static void setBarriere(ConfigStartEndZone game, org.bukkit.Material material) {
        World world = game.getWorld();
        for (int z = -48; z <= -34; z++) {
            world.getBlockAt(80, 34, z).setType(material);
        }
        for (int z = -48; z <= -33; z++) {
            world.getBlockAt(85, 34, z).setType(material);
        }
    }

    /** Pose le verre : bloque le passage (fait au demarrage d'une nouvelle course) */
    public static void fermerBarriere(ConfigStartEndZone game) {
        setBarriere(game, org.bukkit.Material.BLACK_STAINED_GLASS);
    }

    /** Retire le verre : laisse passer les bateaux (fait au vrai depart de la course) */
    public static void ouvrirBarriere(ConfigStartEndZone game) {
        setBarriere(game, org.bukkit.Material.AIR);
    }

    /** Annonce du vrai départ (avant : rien après « Départ dans 1 seconde »). */
    static final String MESSAGE_DEPART = "§a§lPARTEZ ! §fPasse les 3 points de contrôle puis la ligne d'arrivée.";

    /** Durée maximale d'une course (les meilleurs temps sont entre 45 et 90 s). Au-delà, la course s'arrête. */
    static final int DUREE_MAX_SECONDES = 5 * 60;

    /** Fin forcée : sans elle, un joueur immobile dans son bateau bloquait la course pour tout le monde. */
    static final String MESSAGE_TEMPS_ECOULE = "§cTemps écoulé ! La course est terminée (5 min maximum).";

    /** Vrai quand la course dure depuis DUREE_MAX_SECONDES (secondes comptées depuis le départ réel). */
    static boolean estTempsEcoule(int secondesDeCourse) {
        return secondesDeCourse >= DUREE_MAX_SECONDES;
    }

    /** Alerte « il reste 1 minute » puis « 10 secondes », ou null. */
    static String messageTempsRestant(int secondesDeCourse) {
        int reste = DUREE_MAX_SECONDES - secondesDeCourse;
        if (reste == 60) return "§eIl reste 1 minute pour finir la course !";
        if (reste == 10) return "§cIl reste 10 secondes pour finir la course !";
        return null;
    }

    /** Message envoyé à un joueur qui rejoint pendant le décompte (avant : rien jusqu'à la prochaine annonce). */
    public static String messageArrivee(int secondesRestantes) {
        return "§aTu as rejoint la course ! §eDépart dans " + secondesRestantes
                + (secondesRestantes == 1 ? " seconde." : " secondes.") + " §7(/joinboat pour quitter)";
    }

    /** Message du compte à rebours pour les secondes restantes,
     *  ou null s'il ne faut rien annoncer (annonces à 30, 20, 10, puis de 5 à 1). */
    static String messageDecompte(int secondes) {
        boolean annonce = secondes == 30 || secondes == 20 || secondes == 10
                || (secondes >= 1 && secondes <= 5);
        if (!annonce) return null;
        return "§eDépart dans " + secondes + (secondes == 1 ? " seconde" : " secondes");
    }

    public static void starttime(JavaPlugin plugin, ConfigStartEndZone game) {

        // boucle minuteur : 1x/seconde, gere le decompte, le depart et la sortie de bateau

        game.mainTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            game.add1secondeTimegame();
            HashMap<Integer, Player> playeringame = game.getPlayeringame();

            if (playeringame.isEmpty()) {
                game.killgame(plugin, game);
                return; // la partie n'existe plus, on stoppe ce tick
            }

            // retire les joueurs qui ont quitte leur bateau (via un iterator : safe pendant qu'on modifie)
            Iterator<Map.Entry<Integer, Player>> it = playeringame.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Integer, Player> entry = it.next();
                Player player = entry.getValue();
                if (!player.isInsideVehicle()) {
                    game.getProgression().remove(player);
                    it.remove();
                }
            }

            if (game.getStatus() == StatutBoatGame.waitplayer) {
                game.timetolaunch -= 1;
                String message = messageDecompte(game.timetolaunch);
                if (message != null) {
                    for (Player player : playeringame.values()) {
                        player.sendMessage(message);
                    }
                }

                if (game.timetolaunch <= 0) {
                    for (Player player : playeringame.values()) {
                        player.sendMessage(MESSAGE_DEPART);
                    }
                    ouvrirBarriere(game); // retire la barriere en verre pour laisser passer les bateaux
                    game.setStatus(StatutBoatGame.race);
                    game.racestarttime = game.getTimegame(); // depart reel, exclut les secondes du decompte
                }
            } else if (game.getStatus() == StatutBoatGame.race) {
                int secondesDeCourse = game.getTimegame() - game.racestarttime;
                String alerte = messageTempsRestant(secondesDeCourse);
                if (alerte != null) {
                    for (Player player : playeringame.values()) {
                        player.sendMessage(alerte);
                    }
                }
                if (estTempsEcoule(secondesDeCourse)) {
                    // copie : quitterPartie retire le joueur de la partie pendant la boucle
                    for (Player player : new ArrayList<>(playeringame.values())) {
                        player.sendMessage(MESSAGE_TEMPS_ECOULE);
                        JournalEvenements.enregistrer("course_temps_ecoule", player.getName(), secondesDeCourse + "s, "
                                + game.getProgression().getOrDefault(player, 0) + "/3 points");
                        boatgame.quitterPartie(player, game, plugin); // retire le bateau, renvoie au hub
                    }
                    // la partie, vide, est supprimée au tick suivant (début de cette boucle)
                }
            }
        }, 20L, 20L);

        game.raceDetectionTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (game.getStatus() != StatutBoatGame.race) return;

            HashMap<Integer, Player> playeringame = game.getPlayeringame();
            ArrayList<Player> vainqueurs = new ArrayList<>(); // traites APRES la boucle (pas de modif pendant l'iteration)

            for (Map.Entry<Integer, Player> entry : playeringame.entrySet()) {
                Player player = entry.getValue();

                GameRegion region = GameRegionHashMap.getInstance().Playerwhatistregion(player);
                boolean arriveeSansPoints = region != null && region.gettype() == TypeRegion.Boatrace
                        && game.getProgression().getOrDefault(player, 0) < 3;
                boolean avertir = avertirUneFois(game.avertisArrivee, player.getUniqueId(), arriveeSansPoints);
                if (region == null) continue;

                // --- passage d'un waypoint, dans l'ordre uniquement ---
                if (region.gettype() == TypeRegion.BoatraceWaypoint) {
                    int indexTouche = getWaypointIndex(region);
                    int deja = game.getProgression().getOrDefault(player, 0);

                    if (indexTouche == deja + 1) {
                        game.getProgression().put(player, indexTouche);
                        player.sendMessage("§aWaypoint " + indexTouche + "/3 validé !");
                    }

                }

                if (region.gettype() == TypeRegion.Boatrace) {
                    int deja = game.getProgression().getOrDefault(player, 0);

                    if (deja >= 3) {
                        int tempsCourse = game.getTimegame() - game.racestarttime;
                        boolean record = BoatTimeSave.recordTime(plugin, player.getName(), tempsCourse);
                        DailyBoatTimeSave.recordDailyTime(plugin, player.getName(), tempsCourse);
                        JournalEvenements.enregistrer("course_resultat", player.getName(), tempsCourse + "s" + (record ? ", record personnel" : ""));
                        fr.kevyn.farmland.directives.gameplay.missions.Missions.avancer(player, fr.kevyn.farmland.directives.gameplay.missions.TypeMission.COURSE, 1);

                        player.sendMessage("§6§lVICTOIRE ! §fTemps : §b" + tempsCourse + "s");
                        if (record) {
                            player.sendMessage("§d✦ Nouveau record personnel !");
                        }
                        Bukkit.broadcastMessage("§6" + player.getName() + " §ea remporté la course de bateaux en §b" + tempsCourse + "s§e !");

                        BoatRaceHologram.update(plugin);



                        vainqueurs.add(player);
                    } else {
                        // une seule fois par entrée dans la zone (avant : 5 messages par seconde)
                        if (avertir) player.sendMessage("§cTu dois passer tous les points de contrôle avant l'arrivée ! (" + deja + "/3)");
                    }
                }
            }

            for (Player winner : vainqueurs) {
                if (winner.getVehicle() != null) {
                    Entity boat = winner.getVehicle();
                    winner.leaveVehicle();
                    boat.remove();
                }
                game.removeplayeringame(game, winner);
                Location hub = plugin instanceof FarmlandMain main
                        ? HubCommand.getHubLocation(main) : null;
                winner.teleport(hub != null ? hub : game.getZonespawn1());
            }
        }, 20L, 4L);
    }
}
