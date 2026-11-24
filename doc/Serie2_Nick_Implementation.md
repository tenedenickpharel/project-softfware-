# Nick - Implémentation des tâches de Serie 2

## Réalisé dans cette tranche

- S1-05 : BikeQuery construit une requête Flux pour Ergometer/bike_data, filtre pulses et Bike L/M/R, lit les points bruts dans un intervalle [start, stop) et n'utilise pas aggregateWindow.
- S1-06 : BikeRecord mappe les impulsions, l'horodatage et l'identifiant du vélo. BikeService fournit l'accès aux données avec une dépendance injectable.
- S1-07 : readMinute complète chaque fenêtre par seconde ; les mesures absentes ou nulles sont traitées comme zéro.
- S2-03 : readNextMinute ne demande pas les données d'un trajet démarré par « now » avant qu'une minute complète soit écoulée depuis la fin de l'intervalle précédent. Pour un départ à heure fixe, une fenêtre entièrement nulle renvoie NO_TRAINING_DATA et n'est pas appliquée au trajet.

Les intervalles sont demi-ouverts [début, fin), conformément à range(start:, stop:) d'InfluxDB. Chaque minute contient donc 60 secondes échantillonnées et le point à l'instant stop appartient à l'intervalle suivant. Cette convention évite de compter deux fois une mesure de frontière.

## Configuration InfluxDB

Le token n'est pas enregistré dans le code ou dans application.properties. Fournir localement la variable d'environnement INFLUX_TOKEN avant de lancer l'application. L'accès institutionnel requiert le VPN. Ne pas enregistrer le token dans Git, une capture ou une archive partagée. Le token figurant dans l'archive source fournie doit être renouvelé.

## Limites de cette tranche

Le service de données n'est pas encore branché à une vue, un modèle de vélo ou un contrôleur Update, car ces composants n'existaient pas dans le ZIP fourni et sont attribués à d'autres membres dans le planning. S2-08 (intégration commune), D-05 (UML final), D-08 (merge/tag/déploiement) et D-07 (rétrospective d'équipe) ne peuvent pas être terminés à partir du snapshot seul.

Aucun build ni test n'a été exécuté dans cette tranche.
