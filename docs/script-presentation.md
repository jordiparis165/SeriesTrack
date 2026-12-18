# Présentation orale — SeriesTrack

**Jordi Paris et Armand Jurkowski · Vidéo commentée : environ 1 min 47**

Ce texte est un guide : la narration enregistrée peut différer. Les repères ci-dessous correspondent à la version visuelle initiale de 2 min 04 ; la version commentée a été raccourcie à 1 min 47. Les rôles peuvent être intervertis.

## 0:00–0:12 · Introduction — Intervenant 1

Bonjour, nous allons vous présenter SeriesTrack, une application Android de découverte de séries. Elle est développée en Kotlin avec Jetpack Compose et utilise les données de l’API publique EpisoDate.

## 0:12–0:36 · Catalogue — Intervenant 1

L’écran d’accueil présente les séries populaires dans une grille qui s’adapte à la largeur de l’écran. Chaque carte indique le titre, la chaîne, le pays et le statut. En descendant dans la liste, l’application charge progressivement les pages suivantes, dans la limite indiquée par l’API.

## 0:36–0:57 · Recherche — Intervenant 2

La barre de recherche permet de retrouver une série par son nom. Ici, nous saisissons « Arrow ». La recherche se lance après une courte pause pour limiter les appels réseau. Les résultats peuvent eux aussi être paginés, et la croix permet de revenir aux séries populaires.

## 0:57–1:14 · Fiche détaillée — Intervenant 2

Un appui sur une série ouvre sa fiche. On y retrouve son image, sa chaîne, son pays, son statut, ses dates de diffusion, la durée de ses épisodes et sa note. Quand une information manque, l’interface affiche une valeur de remplacement.

## 1:14–1:30 · Synopsis — Intervenant 1

La fiche présente ensuite les genres et le synopsis. Le texte provenant de l’API est nettoyé pour ne pas afficher les balises HTML. Lorsqu’un prochain épisode est annoncé, un encart dédié apparaît également.

## 1:30–1:47 · Galerie et épisodes — Intervenant 1

Plus bas se trouvent une galerie d’images et la liste des épisodes regroupés par saison. Les en-têtes restent visibles pendant le défilement pour faciliter le repérage.

## 1:47–2:04 · Retour et conclusion — Intervenant 2

Le bouton retour permet de retrouver la liste et d’effacer la recherche. Côté technique, l’application suit l’architecture MVVM : chaque écran observe son ViewModel, qui communique avec l’API par l’intermédiaire d’un repository. Les états de chargement et les erreurs sont pris en charge. Merci pour votre attention.

## Complément proposé pour atteindre deux minutes

« Nous avons aussi prévu le rafraîchissement par geste et une reprise en cas de problème réseau. Enfin, les images indisponibles et les informations manquantes disposent d’un affichage de remplacement. Ces choix rendent l’application plus agréable et plus robuste au quotidien. »

Ce complément reste à enregistrer et à intégrer à la vidéo ; sa durée doit être vérifiée après montage.
