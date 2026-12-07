package fr.kevyn.farmland.directives.gameplay.commands;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;

/**
 * /classement           - top 3 de chaque metier (bouton « Classements » du guide)
 * /classement <metier>  - top 10 des joueurs par niveau (puis XP en cas
 * d'egalite) pour le metier donne.
 *
 * ATTENTION : ne reflete que les joueurs actuellement connus en memoire
 * (deja connectes cette session) - pas un historique persistant apres
 * redemarrage.
 */
public class ClassementCommand implements CommandExecutor {

    /** Métiers dans l'ordre d'affichage du résumé. */
    static final List<String> METIERS = List.of("mineur", "farmeur", "pecheur", "agriculteur", "tueur");

    record Entree(String nom, int niveau, int xp) {}

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            // Avant : seulement le message d'usage (le bouton du guide n'affichait rien d'utile).
            sender.sendMessage("§6═══ Classements des métiers ═══");
            for (String metier : METIERS) {
                List<Entree> top = premiers(entrees(metier), 3);
                StringBuilder ligne = new StringBuilder("§e" + capitalize(metier) + " §7: ");
                if (top.isEmpty()) {
                    ligne.append("§8aucun joueur");
                }
                for (int i = 0; i < top.size(); i++) {
                    if (i > 0) ligne.append("§7, ");
                    ligne.append("§f").append(top.get(i).nom()).append(" §7(niv §b").append(top.get(i).niveau()).append("§7)");
                }
                sender.sendMessage(ligne.toString());
            }
            sender.sendMessage("§7Détail : §f/classement <mineur|farmeur|pecheur|agriculteur|tueur>");
            return true;
        }

        String metier = args[0].toLowerCase();
        if (!METIERS.contains(metier)) {
            sender.sendMessage("§cMétier inconnu ! (mineur, farmeur, pecheur, agriculteur, tueur)");
            return true;
        }

        List<Entree> top = premiers(entrees(metier), 10);
        sender.sendMessage("§6═══ Classement " + capitalize(metier) + " ═══");
        int rang = 1;
        for (Entree e : top) {
            sender.sendMessage("§e#" + rang + " §f" + e.nom() + " §7- niveau §b" + e.niveau() + " §7(" + e.xp() + " XP)");
            rang++;
        }
        if (top.isEmpty()) {
            sender.sendMessage("§7Aucun joueur connu pour l'instant.");
        }

        return true;
    }

    private List<Entree> entrees(String metier) {
        List<Entree> entrees = new ArrayList<>();
        for (PlayerServer ps : PlayerserverHashMap.getInstance().getHashMapPlayer().values()) {
            entrees.add(new Entree(ps.getName(), getNiveau(ps, metier), ps.getXp(capitalize(metier))));
        }
        return entrees;
    }

    /** Les n premiers : niveau décroissant, puis XP décroissante. */
    static List<Entree> premiers(List<Entree> entrees, int n) {
        List<Entree> tri = new ArrayList<>(entrees);
        tri.sort(Comparator.comparingInt(Entree::niveau).reversed()
            .thenComparing(Comparator.comparingInt(Entree::xp).reversed()));
        return tri.subList(0, Math.min(n, tri.size()));
    }

    public int getNiveau(PlayerServer ps, String metier) {
        return switch (metier) {
            case "mineur" -> ps.getCobblestonegeneratorlevel();
            case "farmeur" -> ps.getHoueLevel();
            case "pecheur" -> ps.getCanneLevel();
            case "agriculteur" -> ps.getHacheLevel();
            case "tueur" -> ps.getEpeeLevel();
            default -> -1;
        };
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}
