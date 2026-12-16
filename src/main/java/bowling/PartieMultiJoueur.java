package bowling;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class PartieMultiJoueur implements IPartieMultiJoueurs {

    private final Map<String, PartieMonoJoueur> partie;
    private boolean partieDemarree = false;
    private String joueurCourant;
    private Iterator<String> nomsDesJoueursIterator;
    private PartieMonoJoueur partieMonoJoueurCourante;

    public PartieMultiJoueur() {
       partie = new LinkedHashMap<>();
    }
    
    @Override
    public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
        if(nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
            throw new IllegalArgumentException("Le tableau de noms de joueurs ne peut pas être vide ou null.");
        }
        partie.clear();

        for (String nom : nomsDesJoueurs) {
            partie.put(nom, new PartieMonoJoueur());
        }
        nomsDesJoueursIterator = partie.keySet().iterator();
        joueurCourant = nomsDesJoueursIterator.next();
        partieMonoJoueurCourante = partie.get(joueurCourant);

        partieDemarree = true;
        return "Prochain tir : joueur " + joueurCourant + ", tour numéro 1, boule numéro 1";
    }
    public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
        if (!partieDemarree) {
            throw new IllegalStateException("La partie n'est pas démarrée.");
        }
        boolean encoreUneBoule = partieMonoJoueurCourante.enregistreLancer(nombreDeQuillesAbattues);
        if (!encoreUneBoule || partieMonoJoueurCourante.estTerminee()) {
            if (nomsDesJoueursIterator.hasNext()) {
                joueurCourant = nomsDesJoueursIterator.next();
            } else {
                if (partieMonoJoueurCourante.estTerminee()) {
                    partieDemarree = false;
                    return "Partie terminée";
                }
                nomsDesJoueursIterator = partie.keySet().iterator();
                joueurCourant = nomsDesJoueursIterator.next();
            }
            partieMonoJoueurCourante = partie.get(joueurCourant);
        }
        return "Prochain tir : joueur " + joueurCourant
        + ", tour numéro " + partieMonoJoueurCourante.numeroTourCourant()
        + ", boule numéro " + partieMonoJoueurCourante.numeroProchainLancer();
        
    }
    public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
        PartieMonoJoueur partieMonoJoueur = partie.get(nomDuJoueur);
        if (partieMonoJoueur == null) {
            throw new IllegalArgumentException("Joueur inconnu au bataillon");
        }
        return partieMonoJoueur.score();
    }
}
