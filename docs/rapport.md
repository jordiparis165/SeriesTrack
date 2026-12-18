# Rapport de projet — SeriesTrack

**Binôme :** Jordi Paris et Armand Jurkowski

**Projet :** application Android en Jetpack Compose, alimentée par l’API EpisoDate.

## Objectif et organisation

SeriesTrack permet de découvrir les séries populaires, d’en rechercher une par son nom et de consulter ses informations et ses épisodes. Le projet a été mené principalement en binôme : analyse de l’énoncé, choix techniques, réalisation et revue des fonctionnalités, puis préparation de la démonstration. Les deux membres doivent pouvoir expliquer l’ensemble du fonctionnement.

## Fonctionnement

L’écran principal présente une grille adaptative de séries populaires sous un bandeau de recherche. Chaque carte indique son titre, sa chaîne, son pays et son statut. La recherche est lancée après une courte pause dans la saisie ; l’effacer ramène aux séries populaires. Les résultats sont chargés par pages. Le ViewModel évite les appels simultanés et s’arrête au nombre de pages indiqué par l’API.

Un appui sur une carte ouvre la fiche correspondante, avec un visuel principal et un résumé des informations de diffusion. Elle affiche le synopsis sans balises HTML, les genres, une galerie, le prochain épisode lorsqu’il est annoncé, et les épisodes regroupés par saison. Les en-têtes restent visibles pendant le défilement. Les écrans présentent des états de chargement et d’erreur, avec possibilité de réessayer ; les données et images absentes ont un affichage de remplacement.

## Architecture et choix techniques

L’application utilise une activité et Navigation Compose avec des routes typées. Chaque écran observe son propre ViewModel via `StateFlow` et `collectAsStateWithLifecycle()`. Les événements de navigation sont transmis par fonctions : les écrans ne dépendent pas directement du contrôleur de navigation.

La couche de données est organisée en modèles, service Retrofit et repository. Retrofit appelle les trois points d’accès EpisoDate (`most-popular`, `search` et `show-details`) avec des fonctions suspendues. Le repository transmet les résultats aux ViewModels et préserve l’annulation des coroutines. Gson convertit les réponses JSON et Coil charge les images. Hilt fournit les dépendances.

Le projet ne met en place ni base de données ni préférences. Le cache disque des images est désactivé ; un cache en mémoire existe pendant l’exécution. Les réponses réelles des trois points d’accès, notamment les champs facultatifs et les différents formats de date, sont documentées dans le [README](../README.md#étape-0--observations-de-lapi).

## Vérifications

La commande `lintDebug testDebugUnitTest assembleDebug` a réussi le 18 décembre 2026. Cinq tests unitaires couvrent la pagination, la fin de liste, la suppression des doublons, la recherche différée, l’annulation des anciennes recherches et la reprise de certains échecs.

Sur un émulateur Android 15, les parcours suivants ont été vérifiés : liste et fiche, recherche et résultat vide, effacement, chargement des pages 2 et 3, rafraîchissement, retour, rotation, consultation des épisodes et nouvelle tentative après coupure réseau. Les [captures](captures) et la [vidéo commentée](SeriesTrack-demo-narree.mp4) proviennent de l’émulateur. Un [script](script-presentation.md) accompagne la narration. La vidéo dure 1 min 47 : un complément oral est nécessaire pour atteindre les 2 à 3 minutes demandées.

La dernière page du catalogue complet et l’affichage sur une tablette physique n’ont pas été vérifiés manuellement. Les valeurs et la disponibilité de l’API peuvent évoluer.

## Fonctionnalités supplémentaires et livrables

Les fonctionnalités supplémentaires réalisées sont la recherche en direct avec délai, le rafraîchissement par geste, des animations de la liste et l’injection de dépendances avec Hilt.

Le dépôt contient le projet Android Studio, le Gradle Wrapper, les captures, la vidéo et son script. L’[APK de débogage](https://github.com/jordiparis165/SeriesTrack/releases/latest/download/SeriesTrack-debug.apk) est disponible dans la dernière release GitHub. Les instructions de compilation et les observations JSON figurent dans le [README](../README.md).
