---
name: compose-material3-expressive
description: Generates high-quality Jetpack Compose UI using Material 3 (Expressive) with animated content transitions, expressive motion, RTL-safe layouts, dark mode + dynamic color, and accessibility labels. Use when the user asks for Compose UI, Material 3 design, UI screens/components, animations, or modern Android UI polish.
---

# Compose Material 3 Expressive

## Core rules (always)

- **Kotlin + Jetpack Compose only**: never use XML, Views, or legacy UI toolkits.
- **Material 3 only**: use `androidx.compose.material3.*` components and theming.
- **Expressive motion by default**: subtle, springy, state-driven animations; no jarring fades-only UIs.
- **Animated content transitions**: screen state changes should transition with `AnimatedContent` or `Crossfade` (choose based on layout changes).
- **Large expressive surfaces**: prefer big surfaces with generous padding and clear hierarchy; avoid dense lists of tiny rows.
- **RTL-safe layouts**: use `start/end` (not `left/right`), respect `LayoutDirection`, and avoid assumptions about icon direction.
- **Dark mode + dynamic color**: ensure theme supports both; avoid hardcoded colors.
- **Accessibility**: set meaningful `contentDescription` and/or `semantics {}` labels for interactive elements; avoid empty click targets.

## UI philosophy

- **Minimal clutter**: show only what matters; progressive disclosure for secondary actions.
- **Strong hierarchy**: clear primary action, prominent title, consistent spacing.
- **Large spacing**: comfortable vertical rhythm; avoid cramped stacks.
- **Comfortable touch targets**: interactive elements should meet recommended minimums.
- **Modern Android design**: leverage Material 3 typography, shapes, and elevation.

## Preferred components (default choices)

- **Surfaces**: `ElevatedCard` (primary container), `Surface` for backgrounds.
- **App bars**: `LargeTopAppBar` (Expressive), with scroll behavior when appropriate.
- **Navigation**: `NavigationBar` for bottom destinations; keep labels clear.
- **Chips**: `AssistChip` for secondary actions/filters.
- **Lists**: `LazyColumn` with stable keys.
- **Wrap layouts**: `FlowRow` for chips/tags (use Accompanist/Compose Foundation version available in project).
- **Transitions**: `AnimatedContent`, `Crossfade`, `AnimatedVisibility`.

## Motion & animation defaults

Use these patterns unless the user asks otherwise:

- **State-driven animations**: derive UI from immutable state; animate between states.
- **Spring feel**: prefer `spring()` for size/position emphasis and playful motion.
- **Layout changes**: use `Modifier.animateContentSize()` for expanding/collapsing content.
- **Presence**: use `AnimatedVisibility` for appearing/disappearing sections, with matching enter/exit.
- **Content replacement**:
  - Use `AnimatedContent` when layout/size changes or you need directionality between states.
  - Use `Crossfade` when structure is similar and only the content changes.

## Implementation checklist (apply on every screen/component)

- [ ] **MaterialTheme**: typography, color scheme, shapes, dynamic color, dark theme support.
- [ ] **Hierarchy**: title + primary action visible; secondary actions de-emphasized.
- [ ] **Spacing**: consistent padding/margins; avoid dense UI.
- [ ] **Cards**: primary content in `ElevatedCard` with generous internal padding.
- [ ] **Motion**: at least one meaningful state animation or transition (not gratuitous).
- [ ] **Lists**: `LazyColumn` uses stable `key =`.
- [ ] **RTL**: use `start/end`, `Arrangement.spacedBy`, and avoid hardcoded alignments that break in RTL.
- [ ] **Accessibility**: labels/semantics for interactive elements; `contentDescription` for icons used as buttons.

## Never (hard prohibitions)

- **No XML layouts**
- **No Material 2** (`androidx.compose.material.*`)
- **No ConstraintLayout**
- **No old Android Views** (TextView/RecyclerView/etc.)

