# SeriesTrack

Application Android de découverte de séries, réalisée en Kotlin avec Jetpack Compose et l’API publique [EpisoDate](https://www.episodate.com/api). L’application utilise le réseau et ne prévoit pas de mode hors ligne.

## Binôme et livrables

- **Jordi Paris** et **Armand Jurkowski**.
- **Organisation du travail :** le projet a été mené principalement ensemble, de l’analyse de l’énoncé à la mise au point de l’application et de sa présentation. Les choix, les fonctionnalités et les vérifications ont été revus en binôme.
- [Rapport de projet](docs/rapport.md) : objectifs, architecture, fonctionnement et vérifications.
- Captures d’écran réalisées sur l’émulateur : [liste](docs/captures/liste.png), [recherche](docs/captures/recherche.png), [fiche](docs/captures/fiche.png).
- [Vidéo de démonstration avec repères visuels](docs/SeriesTrack-demo-amelioree.mp4) : capture silencieuse d’environ 2 min 04 sur émulateur présentant la nouvelle interface et les principaux parcours. Le [script de présentation synchronisé](docs/script-presentation.md) accompagne l’enregistrement des voix. La [capture précédente](docs/SeriesTrack-demo.mp4) reste disponible.
- [Télécharger l’APK de débogage](https://github.com/jordiparis165/SeriesTrack/releases/latest/download/SeriesTrack-debug.apk).
- Chaque membre doit pouvoir expliquer l’ensemble du code et ses contributions.

## Compilation

Ouvrir ce dossier dans Android Studio, installer un JDK 17 et le SDK Android 35, puis synchroniser Gradle. Depuis un terminal avec `JAVA_HOME` et `ANDROID_HOME` configurés :

```shell
./gradlew testDebugUnitTest assembleDebug
```

Sous Windows, utiliser `gradlew.bat` à la place de `./gradlew`. L’APK est produit dans `app/build/outputs/apk/debug/`. Un émulateur ou un appareil avec Android 7.0 (API 24) ou supérieur et une connexion Internet est nécessaire.

## Étape 0 — observations de l’API

Relevé le 18 décembre 2026 à partir des réponses HTTP 200 réelles suivantes ; il s’agit d’exemples observés, pas d’une garantie que l’API fournira toujours ces valeurs :

- `GET /most-popular?page=1` : objet contenant `total`, `page`, `pages` (nombres entiers observés), et `tv_shows` (tableau). Une entrée contient `id` (entier), `name`, `permalink`, `start_date`, `end_date`, `country`, `network`, `status`, `image_thumbnail_path` (textes ou null). La première page observée contenait 20 séries et 1 521 pages ; ces chiffres évoluent.
- `GET /search?q=arrow&page=1` : même enveloppe ; sept résultats observés. `start_date` et `end_date` peuvent être null et certaines dates anciennes sont au format `Sep/22/1977` plutôt qu’ISO.
- `GET /show-details?q=arrow` : enveloppe `tvShow` avec notamment `id`, `name`, `permalink`, `url`, `description` (peut contenir du HTML), `description_source`, dates, `country`, `status`, `runtime` (entier), `network`, `youtube_link`, `image_path`, `image_thumbnail_path`, `rating` (texte numérique, par exemple `"9.1052"`), `rating_count` (entier), `countdown` (null dans cet exemple), `genres` et `pictures` (tableaux de textes) et `episodes` (tableau d’objets `season`, `episode`, `name`, `air_date`). Les dates d’épisodes sont en GMT. Les champs non indispensables à l’affichage peuvent être absents des modèles ; les champs affichés optionnels sont traités comme tels.
- Les données externes peuvent contenir des URL d’image non valides. Une image indisponible ne doit pas empêcher la consultation de la série.

L’API annonce une mise en cache de 60 minutes côté serveur : la recherche attend 400 ms après la saisie et la pagination évite les appels en double. Les données ne sont pas enregistrées par l’application : ni base, ni préférences, ni DataStore, ni cache disque Coil ou cache HTTP configuré. Un cache d’images en mémoire reste disponible durant l’exécution.

## Architecture et fonctionnalités

Une activité héberge deux routes typées : `ShowList` et `ShowDetail(permalink)`. Chaque écran observe son ViewModel en respectant le cycle de vie ; les événements remontent par lambdas. Les ViewModels utilisent `ShowRepository`, qui seul communique avec Retrofit. Hilt fournit les dépendances. Les états scellés représentent chargement, succès et erreur.

La grille adaptative charge les séries populaires ou les résultats de recherche et ajoute les pages sans dépasser la dernière. La fiche présente les informations disponibles, le synopsis sans balises, les genres, la galerie et les épisodes par saison. Les erreurs peuvent être réessayées. Les bonus prévus sont la recherche en direct avec debounce, le rafraîchissement par geste, des animations et Hilt.

## Vérifications et limites

Le 18 décembre 2026, `lintDebug testDebugUnitTest assembleDebug` a réussi (cinq tests unitaires). Sur un émulateur Android 15 : affichage de la liste et de la fiche, recherche et recherche sans résultat, effacement, chargement des pages 2 et 3, rafraîchissement, retour, rotation, affichage des épisodes et reprise après coupure réseau ont été vérifiés. Les captures ci-dessus proviennent de cette exécution.

L’accès à la dernière page du catalogue complet et l’affichage sur une tablette physique n’ont pas été vérifiés manuellement. La vidéo est fournie sans narration ; le script permet au binôme d’enregistrer sa présentation.
