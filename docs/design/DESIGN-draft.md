# ProcureFlow — Draft Design System (`DESIGN-draft.md`)

> **Statut :** Brouillon soumis à validation du propriétaire du projet avant promotion vers `docs/design/DESIGN.md`. Ne pas modifier `docs/design/DESIGN.md` ni implémenter le frontend avant validation explicite.
>
> **Référence visuelle approuvée :** [`references/screenshots/Tableau.png`](references/screenshots/Tableau.png) · **Prototype interactif :** [`previews/purchase-requests.html`](previews/purchase-requests.html)

---

## 1. Identité visuelle et raffinements approuvés

ProcureFlow adopte une esthétique **calme, lumineuse, institutionnelle et haute lisibilité**, centrée sur la décision financière et opérationnelle d'achat. Par rapport à la capture brute approuvée, les raffinements suivants sont normatifs :

1. **Suppression du titre dupliqué :** `<h1>Demandes d’achat</h1>` vit uniquement dans la topbar (`48px`) avec son compteur et le contexte rôle ; la section KPI démarre immédiatement sous la topbar.
2. **Sélection neutre (pas d'orange dans la navigation/pagination/onglets) :** L'item actif de la barre latérale, la pastille de compteur d'onglet actif et le bouton de page active utilisent un gris neutre `#E9EAEC` avec texte `#202124` ; le soulignement d'onglet actif est un trait arrondi `2px` en `#202124`.
3. **Orange retenu (`#C77B40` / `#FCF1E7`) strictement rationné :** Marque ProcureFlow, icônes KPI d'attention, badge de compteur topbar (avec texte accessible `#8A4B1B` sur `#FCF1E7`) et micro-badge `Hausse`.
4. **Vert pétrole (`#08695E`) réservé à l'action métier principale :** Bouton `Nouvelle demande` (`MANAGER` uniquement) et action métier principale du panneau de détail (`Examiner la demande`, `Examiner la hausse`, `Modifier le brouillon`, `Préparer les commandes`, `Suivre les commandes`).
5. **Zéro ornement superflu :** Aucun dégradé (`linear-gradient` / `radial-gradient`), aucun `backdrop-filter` / glassmorphism, aucune ombre lourde, aucun graphique décoratif / sparkline / pourcentage inventé dans les KPI, aucun emoji.

---

## 2. Tokens de couleurs et règles de contraste (WCAG 2.1 AA)

| Token CSS | Hex | Usage | Contraste vérifié |
| --- | --- | --- | --- |
| `--pf-bg` | `#FFFFFF` | Toile principale, topbar, cartes KPI, tableau, panneau de détail | Surface de base |
| `--pf-sidebar-bg` | `#F7F8FA` | Barre latérale gauche (`220px`), cellules d'icône neutres | Surface secondaire |
| `--pf-neutral-active` | `#E9EAEC` | Item actif sidebar, bouton pagination actif, pastille onglet actif | `#202124` sur `#E9EAEC` = `13.5:1` |
| `--pf-ink` | `#202124` | Titres, valeurs KPI, texte primaire, soulignement d'onglet actif | `16.2:1` sur `#FFFFFF` |
| `--pf-ink-secondary` | `#6B7280` | Libellés KPI, références, en-têtes de colonnes, métadonnées | `4.83:1` sur `#FFFFFF`, `4.55:1` sur `#F7F8FA` *(ne jamais poser `#6B7280` sur `#E9EAEC`)* |
| `--pf-border` | `#E5E7EB` | Filets structurels `1px` (topbar, sidebar, KPI, tableau, détail) | Séparateur subtil |
| `--pf-border-control` | `#D1D5DB` | Bordure par défaut des champs et boutons secondaires (`#9CA3AF` au survol) | Esthétique fidèle à la capture approuvée |

> **Décision ouverte — Contraste des bordures de champs (WCAG 1.4.11) :** Les bordures `#D1D5DB` conservent l'aspect léger fidèle à la capture approuvée ; lors de la validation finale, le propriétaire peut choisir de conserver `#D1D5DB` ou d'adopter `#8E95A2` (`>= 3:1` sur `#FFFFFF`) spécifiquement pour les champs de formulaire interactifs (`--pf-border-control`).
| `--pf-orange` | `#C77B40` | Marque ProcureFlow, icônes KPI d'attention, point de notification | Accent graphique |
| `--pf-orange-soft` | `#FCF1E7` | Fond doux des icônes KPI d'attention, badge compteur topbar, badge `Hausse` | Surface teintée |
| `--pf-orange-ink` | `#8A4B1B` | Texte sur `--pf-orange-soft` (avatar, badge compteur, badge `Hausse`) | `6.02:1` sur `#FCF1E7` |
| `--pf-action` | `#08695E` | Action métier principale (`hover`: `--pf-action-hover: #06544B`) | `#FFFFFF` sur `#08695E` = `6.55:1` |
| `--pf-row-selected` | `#EAF3F0` | Ligne sélectionnée du tableau (master-detail) | `#202124` sur `#EAF3F0` = `14.3:1` |

### Badges de statut (rayon `4px`, bordure `1px`, icône SVG + libellé — jamais la couleur seule)

| Statut métier | Fond | Bordure | Texte | Contraste |
| --- | --- | --- | --- | --- |
| **Brouillon** (`DRAFT`) | `#F3F4F6` | `#D1D5DB` | `#374151` | `9.5:1` *(gris neutre, jamais orange)* |
| **Soumise** (`SUBMITTED`) | `#EAF4F2` | `#B7DAD4` | `#0B5C52` | `7.1:1` *(sarcelle doux)* |
| **Approuvée** (`APPROVED`) | `#EDF7F0` | `#B9DEC4` | `#1F6338` | `6.7:1` *(vert doux)* |
| **Refusée** (`REJECTED`) | `#FDF1F1` | `#EBC3C3` | `#9B2C2C` | `6.7:1` *(rouge doux)* |
| **Annulée** (`CANCELLED`) | `#F3F4F6` | `#D1D5DB` | `#4B5563` | `6.9:1` *(gris neutre)* |
| **Clôturée** (`CLOSED`) | `#EEF2F6` | `#C6D2DF` | `#334E68` | `7.6:1` *(bleu-gris doux)* |

---

## 3. Échelle typographique (`Inter` uniquement)

- **Police unique :** `Inter` (graisses **`400`**, **`500`**, **`600`** uniquement). **Interdiction stricte d'utiliser `font-weight: 700`, `800` ou `bold`.**
- **Interlignage :** `1.4` pour le corps et les contrôles ; `1.25` pour les titres et valeurs KPI.
- **Montants et dates :** `font-variant-numeric: tabular-nums` obligatoire ; montants en MAD formatés à 2 décimales avec espace insécable avant la devise (`23 000,00\u00A0MAD`).

| Rôle typographique | Taille / Graisse | Usage |
| --- | --- | --- |
| Marque `ProcureFlow` | `18px / 600` | Cellule marque de la topbar / en-tête tiroir |
| Titre topbar (`<h1>`) | `18px / 500` | `Demandes d’achat` (unique `<h1>` de l'écran) |
| Valeurs KPI | `20px / 500` | Chiffres clés (`3 dossiers`, `143 600,00 MAD`, `+7 000,00 MAD`) |
| Titre panneau de détail | `16px / 500` | Référence du dossier sélectionné (`DA-2026-0048`) |
| Navigation / Onglets / Boutons / Titres de demande / Montants | `13px / 400–500` | Nav `400` (`500` actif), titres de ligne & montants `500`, boutons `500` |
| Libellés KPI / Filtres / En-têtes tableau / Références / Statuts | `12px / 400–500` | Libellés KPI, descriptions, références et filtres `400` ; en-têtes tableau et statuts `500` |

---

## 4. Échelle d'espacement et dimensions normatives

- **Échelle d'espacement :** `4, 8, 12, 16, 20, 24, 32px`.
- **Rayons :** `4px` (badges de statut et pastilles), `6px` (boutons, champs, icônes KPI, items nav), `8px` (cartes KPI et menus flottants).
- **Transitions :** `150ms ease` uniquement sur couleurs/bordures ; désactivées sous `prefers-reduced-motion: reduce`.
- **Icônes :** Famille SVG filaire homogène de style Lucide (`18px` navigation, `16px` contrôles/KPI, `aria-hidden="true"` à côté d'un texte, `aria-label` explicite sur tout bouton icône seule).
- **Mise en page :** CSS Grid et Flexbox exclusivement (aucun positionnement absolu pour la grille de page).

| Zone | Dimension exacte | Notes |
| --- | --- | --- |
| Topbar | Hauteur `48px` | Fixée en haut (`position: sticky; top: 0`), bordure basse `1px solid #E5E7EB` |
| Barre latérale gauche | Largeur `220px` | Items `36px`, icônes `18px`, avatar `32px`, fond `#F7F8FA` |
| Padding horizontal principal | `20px` | Marge intérieure gauche/droite du `<main>` |
| Section KPI | Hauteur min. `88px`, gouttière `12px` | 4 cartes horizontales égales immédiatement sous la topbar |
| Onglets | Hauteur `44px` | Trait bas `1px`, soulignement actif `2px` `#202124` |
| Barre de filtres | Hauteur min. `48px` | Contrôles `32px` de haut, rayon `6px` |
| Tableau | En-tête `36px`, lignes `40–44px` | Sélection `#EAF3F0`, menu contextuel `...` par ligne |
| Pagination | Hauteur min. `48px` | Bouton actif `#E9EAEC`, masquée hors état `Données` |
| Panneau de détail contextuel | Largeur `280px` | Colonne droite fixe `> 1080px`, tiroir superposé `<= 1080px` |

---

## 5. Règles métier, master-detail et responsive (`/purchase-requests`)

### 5.1 Conformité aux sources validées
- **Création (`RG-V2-DEM-01`, `S06`) :** Le bouton `Nouvelle demande` (`#08695E`) est visible et actif **uniquement pour `MANAGER`**.
- **Aucune approbation en un clic (`RG-V2-FIN-01`, `S07`) :** Aucun bouton `Approuver` n'existe ni dans le tableau, ni dans le menu `...`, ni dans le panneau de détail. `FINANCE` dispose de `Examiner la demande →` (sur `Soumise`) ou `Examiner la hausse →` (sur hausse en attente) pour consulter la projection budgétaire complète sur `/purchase-requests/:id`.
- **Périmètres par rôle (`RG-V2-ORG-04`, `RG-V2-ORG-07`, `RG-V2-ORG-08`, `S16`) :**
  - `FINANCE` voit tous les départements et tous les statuts (`14` dossiers), avec KPI `À examiner` (`3`), `Montant à décider` (`143 600,00 MAD`), `Hausses en attente` (`+7 000,00 MAD`), `Dossiers approuvés` (`4`).
  - `MANAGER` voit uniquement son département (`Informatique & SI`, `6` dossiers) ; le filtre `Département` est masqué (`[hidden]`).
  - `BUYER` voit uniquement `Approuvée`, `Clôturée` et `Annulée` avec commandes confirmées (`7` dossiers ; `DA-2026-0033` annulée avant commande est strictement exclue) et **aucun solde budgétaire départemental ni projection FINANCE**.
- **Timeline V2 dans le panneau de détail :** Reflète exclusivement le circuit V2 (`Soumise` → `Examen Finance` → `Décision`, hausse de plafond `S09`, préparation/confirmation groupée `S08`/`S10`, clôture `S15`), sans aucune étape hiérarchique V1 retirée.
- **Pagination par défaut :** Le prototype utilise `pageSize = 10` par défaut sur les 14 dossiers afin de démontrer la pagination `1 | 2` interactive. En production, `GET /api/purchase-requests` utilise `page=0, size=20` par défaut (`api-design.md`, ligne 53) avec sélecteur `10 / 20 / 50`.

### 5.2 Comportement responsive
- **`1920 × 1080` et `1440 × 900` :** Sidebar `220px` + table + panneau de détail `280px` visibles simultanément, zéro débordement horizontal et zéro troncature.
- **Desktop compact (`<= 1280px`) :** La barre latérale se replie en tiroir via le bouton menu de la topbar (piège de focus `Tab`/`Shift+Tab`, `inert` sur le contenu, fermeture `Escape` avec restauration du focus).
- **Tablette (`<= 1080px`) :** Les KPI passent en grille `2 × 2` ; le panneau de détail devient un tiroir latéral droit superposé (`width: min(320px, 92vw)`, backdrop + focus trap + `Escape`), ouvert au clic sur une ligne ou via `...` → `Afficher le panneau détail`.
- **Mobile (`375 × 812`) :** Navigation en tiroir, KPI empilés, liste de cartes structurées plein écran (sans tableau horizontal compressé) et tiroir de détail pleine largeur ; barre d'aperçu repliée par défaut en pilule compacte.

---

## 6. Correspondance Angular `21.2.27` + PrimeNG `21.1.10`

| Zone | Composants PrimeNG `21.1.10` | Intégration Angular (`frontend-architecture.md`) |
| --- | --- | --- |
| Shell + sidebar responsive | CSS Grid (`220px / 1fr`) + `p-drawer` (`<= 1280px`) | `layout/` standalone, menu dérivé du `Signal` `CurrentActor`. |
| KPI (`88px`) | Cartes CSS légères (`8px` radius, `1px` border) | Alimentées par `GET /api/purchase-requests/summary` (filtré par rôle serveur). |
| Onglets & filtres (`44px` / `48px`) | Onglets `<button>` sémantiques + `input[pInputText]` + `p-select` + `<input type="date">` | `FormGroup` typé + `dateRangeValidator` (`Du <= Au`) + `switchMap` RxJS. |
| Tableau & menu contextuel `...` | `p-table` (`[lazy]="true"`) + `p-menu` (`[popup]="true"`, `appendTo="body"`) + `p-tag` | Sélection de ligne via `Signal<PurchaseRequestSummary \| null>`. |
| Pagination partagée (`48px`) | **`p-paginator` autonome** partagé entre table desktop et cartes mobile | `page=0, size=20` par défaut (`10 / 20 / 50`), masqué hors état `ready`. |
| Panneau de détail (`280px`) | Colonne CSS Grid (`> 1080px`) + `p-drawer` (`position="right"`, `<= 1080px`) + `p-timeline` / liste ordonnée + `p-button` | Action principale `#08695E` filtrée selon rôle et état du dossier. |
| États `Chargement` / `Vide` / `Erreur` & retours | `p-skeleton` (animation opaque sans dégradé), panneau vide `shared/ui/`, `p-message` (`severity="error"`), `p-toast` | `role="alert"` persistant pour la validation de dates, séparé du `role="status"` des toasts. |

---

## 7. Critères d'acceptation observables (QA)

1. Conformité fidèle à la capture approuvée + tous les raffinements : aucun titre dupliqué sous la topbar, sidebar/pagination/onglet actifs neutres (`#E9EAEC` + `#202124`), zéro graisse `700`/`800`/`bold`, zéro dégradé/glassmorphism/charte décorative/emoji.
2. Sécurité métier : `Nouvelle demande` uniquement pour `MANAGER`, zéro `Approuver` en un clic dans le tableau ou le détail, `BUYER` isolé de `Brouillon`/`Soumise`/`Refusée`/`DA-2026-0033` et sans soldes budgétaires globaux.
3. Interaction master-detail : clic sur une ligne → surbrillance `#EAF3F0` + mise à jour immédiate du panneau droit `280px` (`DA-2026-0048` par défaut) ; bouton `...` → menu contextuel non tronqué, fermé par `Escape` ou clic extérieur ; `×` ferme le panneau (réouverture en cliquant une ligne).
4. États `Chargement` / `Vide` / `Erreur` cohérents (KPI, onglets, table et détail synchronisés ; pagination masquée et vidée) ; validation `Du > Au` accessible (`aria-invalid="true"`, `aria-describedby`, `role="alert"`).
5. Zéro débordement horizontal à `1920×1080`, `1440×900`, `1280×800`, `1024×768` et `375×812` ; navigation clavier complète et piège de focus sur les tiroirs.

---

## 8. Résumé des décisions principales (Darija)

- **Reproduction fidèle + raffinements dyal l-owner :** T-tab3na la capture approuvée `Tableau.png` b exactitude f l-dimensions (`220px` sidebar, `48px` topbar, `88px` KPI, `280px` détail, `44px` tabs, `48px` filtres/pagination) w zedna ga3 les raffinements li tleb l-owner:
  - Haydna titre `Demandes d’achat` li kan m-3awed taht topbar, w bdat section KPI directement taht topbar.
  - Rje3na l-sélection dyal sidebar, onglet actif (soulignement `2px` `#202124` + badge `#E9EAEC`), w bouton pagination actif b gris neutre `#E9EAEC` + texte `#202124` (machy orange).
  - Khallina l-orange `#C77B40` / `#FCF1E7` ghi b ihtiraz (logo, icônes KPI, compteur topbar b contraste `#8A4B1B`, badge `Hausse`), w l-vert pétrole `#08695E` ghi l-actions métier principales (`Nouvelle demande` l-`MANAGER`, w bouton principal f panneau détail).
  - Typographie `Inter` b graisses `400` / `500` / `600` w zéro `700`/`bold`, zéro dégradés (hatta f skeletons khdemna b opacity fade plate), zéro graphiques décoratifs.
- **Ihtiram kamil dyal ProcureFlow V2 :** Timeline dyal panneau détail kat-tabba3 circuit V2 l-haqiqi (bla étape validation hiérarchique V1), 0 bouton `Approuver` direct (`RG-V2-FIN-01`), w `BUYER` ma kay-chofch brouillons wla `DA-2026-0033` wla soldes budget (`RG-V2-ORG-07`/`08`).
- **Khatwa jaya :** L-Principal w QA y-vérifiw `purchase-requests.html` f `1440×900`, `1920×1080`, `1280×800` w `375×812` bach l-owner y-valider promotion dyal `DESIGN-draft.md` l-`DESIGN.md`.
