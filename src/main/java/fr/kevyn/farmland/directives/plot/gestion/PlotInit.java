package fr.kevyn.farmland.directives.plot.gestion;

import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import fr.kevyn.farmland.doonees.plots.PlotData;
import org.bukkit.GameRules;
import org.bukkit.World;

import java.util.UUID;

public class PlotInit {

    public static void init(World world) {
            // Le monde d'un plot porte l'UUID du joueur. Avant, ce nom était cherché comme
            // un pseudo : jamais trouvé, donc ni bordure ni météo appliquées au chargement
            // (un nouveau joueur restait sans bordure jusqu'à sa reconnexion).
            UUID uuid = uuidDuMonde(world.getName());
            if (uuid == null) {
                return;
            }
            PlayerServer playerServer = PlayerserverHashMap.getInstance().getplayerHaspMaps(uuid);
            if(playerServer == null) {
                return;
            }
            PlotData plotData = playerServer.getPlotdata();
            if(plotData == null) {
                return;
            }

            if(plotData.getMeteoActive() == Meteo.TIMETRUE){
                world.setGameRule(GameRules.ADVANCE_TIME, true);
            }else if(plotData.getMeteoActive() == Meteo.TIMEFALSE){
                world.setGameRule(GameRules.ADVANCE_TIME, false);
            }

            if(plotData.getMeteoRain() == Meteo.RAINSTOP){
                world.setClearWeatherDuration(Integer.MAX_VALUE);
            }else if(plotData.getMeteoRain() == Meteo.RAIN){
                world.setWeatherDuration(Integer.MAX_VALUE);
        }
            if(plotData.getMeteoTime() == Meteo.DAY){
                world.setTime(1000);
            }else if (plotData.getMeteoTime() == Meteo.NIGHT) {
                world.setTime(13000);  // Pleine nuit
            }
        if (plotData.getWorldborder() >= 1) { // une taille < 1 ferait planter setSize
            world.getWorldBorder().setSize(plotData.getWorldborder());
        }

    }

    /** UUID du joueur à partir du nom du monde de son plot, ou null si ce n'est pas un plot. */
    static UUID uuidDuMonde(String nomMonde) {
        if (nomMonde == null) {
            return null;
        }
        try {
            return UUID.fromString(nomMonde);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
