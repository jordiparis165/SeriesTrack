# Script de présentation — SeriesTrack

Durée : environ 2 min 08. La vidéo est volontairement silencieuse : lancez-la, puis enregistrez votre voix par-dessus. Les temps sont des repères ; parlez naturellement et marquez des pauses pour suivre les images. Les rôles peuvent être intervertis.

## 0:00–0:09 — Présentation · Intervenant 1

Bonjour, nous allons vous présenter SeriesTrack, notre application Android de découverte de séries. Elle est développée en Kotlin avec Jetpack Compose et utilise les données de l’API publique EpisoDate.

## 0:09–0:34 — Catalogue · Intervenant 1

Au lancement, l’écran principal affiche les séries populaires dans une grille adaptable. Chaque carte indique le titre, la chaîne, le pays et le statut de la série. En faisant défiler la liste, l’application charge progressivement les pages suivantes, sans dépasser la dernière page disponible.

## 0:34–0:50 — Recherche · Intervenant 2

La barre de recherche permet de trouver une série par son nom. Ici, nous saisissons « Arrow ». La recherche se lance automatiquement après une courte pause pour éviter les requêtes inutiles. Les résultats utilisent aussi la pagination, et la croix permet de revenir aux séries populaires.

## 0:50–1:02 — Fiche détaillée · Intervenant 2

En sélectionnant une série, nous ouvrons sa fiche. Elle présente notamment son image, sa chaîne, son pays, son statut, ses dates de diffusion, la durée de ses épisodes et sa note.

## 1:02–1:13 — Genres et synopsis · Intervenant 1

Plus bas, on retrouve les genres et le synopsis. La description provenant de l’API est nettoyée pour ne pas afficher les balises HTML. Lorsqu’un prochain épisode est annoncé, un encart dédié apparaît également.

## 1:13–1:26 — Galerie et épisodes · Intervenant 1

La fiche contient ensuite une galerie d’images et la liste des épisodes, regroupés par saison. Les en-têtes de saison restent visibles pendant le défilement pour faciliter la navigation.

## 1:26–1:36 — Retour · Intervenant 2

Le bouton de retour permet de retrouver la liste. Nous effaçons ensuite la recherche pour afficher de nouveau les séries populaires.

## 1:36–1:50 — Erreur réseau · Intervenant 2

Nous simulons maintenant une perte de connexion. Au lieu de fermer l’application, l’écran affiche un message d’erreur et propose un bouton « Réessayer ».

## 1:50–2:08 — Reprise et conclusion · Intervenant 1

Après avoir rétabli la connexion, nous réessayons et les séries s’affichent à nouveau. L’application suit une architecture MVVM : les écrans observent leurs ViewModels, qui passent par un repository pour communiquer avec l’API. Merci pour votre attention.
