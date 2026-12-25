# Tadbir — Statut de la conception visuelle

L’[export Google Stitch](maquette/) est la référence visuelle officielle de
Tadbir. Ses compositions et styles guident l’implémentation Angular, PrimeNG et
SCSS. Les comportements et permissions suivent les sources fonctionnelles
ci-dessous. Les adaptations de design et les écrans manquants restent soumis
à l’approbation du propriétaire avant leur implémentation.

## Sources fonctionnelles validées

| Source | Autorité |
| --- | --- |
| [Règles métier](../business-rules.md) | Règles, invariants et transitions autorisées. |
| [User stories et critères d’acceptation](../user-stories.md) | Parcours, actions et résultats attendus. |
| [Sécurité](../architecture/security.md) | Rôles, permissions et périmètres d’accès. |
| [Contrat REST](../architecture/api-design.md) | Données, opérations, validations et erreurs. |
| [Architecture frontend](../architecture/frontend-architecture.md) | Contraintes d’intégration Angular et PrimeNG. |

Conserver les workflows, les actions par rôle et par état, les permissions et
les critères d’acceptation établis par ces sources. Soumettre toute incohérence
au Principal avant de concevoir le parcours concerné.

## Matériel visuel écarté

- `prototypes/` regroupait le shell, les demandes Manager, la revue Finance,
  la préparation Acheteur et leurs assets CSS et JavaScript. Le dossier est
  absent du répertoire de travail.
- `visual-direction.md`, `product-ux-overview.md`, `information-architecture.md`
  et `screen-inventory.md` étaient des documents de conception consultés avant
  le reset. Ils sont absents du répertoire de travail. Reconstituer les parcours
  et l’inventaire à partir des sources fonctionnelles validées ci-dessus.
- `wireframes.md`, `ui-guidelines.md` et les captures `login.png`,
  `login_etats.png`, `dashboard_finance.png` et `dashboard_employe.png`
  documentaient une maquette Figma antérieure. Ils sont absents du répertoire
  de travail. Écarter ces références historiques de la prochaine proposition.

Les [références Awesome DESIGN.md](references/README.md) restent disponibles
comme sources d’inspiration complémentaires.
