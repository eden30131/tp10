package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MultiPlayerGameTest {

	private PartieMultiJoueur partie;
	private String[] joueurs;

	@BeforeEach
	public void setUp() {
		partie = new PartieMultiJoueur();
		joueurs = new String[] { "Pierre", "Paul" };
	}

	@Test
	void testDemarrePartieInvalide() {
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(null));
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(new String[] {}));
	}

	@Test
	void testDemarrePartieValide() {
		String message = partie.demarreNouvellePartie(joueurs);
		assertEquals("Prochain tir : joueur Pierre, tour numéro 1, boule numéro 1", message);
		assertEquals(0, partie.scorePour("Pierre"));
		assertEquals(0, partie.scorePour("Paul"));
	}

	@Test
	void testLancerAvantDemarrage() {
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(5));
	}

	@Test
	void testAlternanceBoulesEtJoueurs() {
		partie.demarreNouvellePartie(joueurs);

		// Pierre joue sa 1ère boule -> reste sur Pierre, boule 2
		assertEquals(
			"Prochain tir : joueur Pierre, tour numéro 1, boule numéro 2",
			partie.enregistreLancer(4)
		);

		// Pierre joue sa 2ème boule -> passe à Paul, tour 1, boule 1
		assertEquals(
			"Prochain tir : joueur Paul, tour numéro 1, boule numéro 1",
			partie.enregistreLancer(3)
		);

		// Paul fait un strike -> passe directement à Pierre, tour 2, boule 1
		assertEquals(
			"Prochain tir : joueur Pierre, tour numéro 2, boule numéro 1",
			partie.enregistreLancer(10)
		);
	}

	@Test
	void testScorePourJoueurInconnu() {
		partie.demarreNouvellePartie(joueurs);
		assertThrows(IllegalArgumentException.class, () -> partie.scorePour("Jacques"));
	}

	@Test
	void testCalculScoresMultiJoueurs() {
		partie.demarreNouvellePartie(joueurs);

		// Tour 1 : Pierre fait un spare (7 + 3), Paul fait 4 + 2
		partie.enregistreLancer(7);
		partie.enregistreLancer(3);
		partie.enregistreLancer(4);
		partie.enregistreLancer(2);

		// Tour 2 : Pierre fait 5 + 0 (bonus spare = 5 -> total Pierre = 20)
		partie.enregistreLancer(5);
		partie.enregistreLancer(0);

		assertEquals(20, partie.scorePour("Pierre"));
		assertEquals(6, partie.scorePour("Paul"));
	}

	@Test
	void testPartieCompleteEtFinDePartie() {
		partie.demarreNouvellePartie(joueurs);

		// 10 tours * 2 joueurs * 2 lancers = 40 lancers (on joue les 39 premiers)
		for (int i = 0; i < 39; i++) {
			partie.enregistreLancer(1);
		}

		// 40ème lancer : fin de partie
		assertEquals("Partie terminée", partie.enregistreLancer(1));
		assertEquals(20, partie.scorePour("Pierre"));
		assertEquals(20, partie.scorePour("Paul"));

		// Impossible de lancer après la fin de la partie
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(1));
	}

	@Test
	void testStrikeAuDernierTourAvecLancersBonus() {
		partie.demarreNouvellePartie(joueurs);

		// 9 premiers tours à 0 quille (9 tours * 2 joueurs * 2 lancers = 36 lancers)
		for (int i = 0; i < 36; i++) {
			partie.enregistreLancer(0);
		}

		// Tour 10 : Pierre fait 3 strikes (30 pts)
		assertEquals("Prochain tir : joueur Pierre, tour numéro 10, boule numéro 2", partie.enregistreLancer(10));
		assertEquals("Prochain tir : joueur Pierre, tour numéro 10, boule numéro 3", partie.enregistreLancer(10));
		assertEquals("Prochain tir : joueur Paul, tour numéro 10, boule numéro 1", partie.enregistreLancer(10));

		// Tour 10 : Paul fait un spare + 1 lancer bonus (15 pts)
		assertEquals("Prochain tir : joueur Paul, tour numéro 10, boule numéro 2", partie.enregistreLancer(6));
		assertEquals("Prochain tir : joueur Paul, tour numéro 10, boule numéro 3", partie.enregistreLancer(4));
		assertEquals("Partie terminée", partie.enregistreLancer(5));

		assertEquals(30, partie.scorePour("Pierre"));
		assertEquals(15, partie.scorePour("Paul"));
	}

	@Test
	void testRedemarrerNouvellePartie() {
		partie.demarreNouvellePartie(joueurs);
		partie.enregistreLancer(10);
		assertEquals(10, partie.scorePour("Pierre"));

		String message = partie.demarreNouvellePartie(new String[] { "Marie" });
		assertEquals("Prochain tir : joueur Marie, tour numéro 1, boule numéro 1", message);
		assertEquals(0, partie.scorePour("Marie"));
		assertThrows(IllegalArgumentException.class, () -> partie.scorePour("Pierre"));
	}
}