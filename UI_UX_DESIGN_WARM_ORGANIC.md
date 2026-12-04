# World Recipes Box — UI/UX Design (Theme: Warm Organic)

Visual direction chosen by client: **Warm Organic Culinary**.
Rules: **Solid colors only (NO gradients)**, **emojis + flat graphics** as icons,
rounded cards, clean spacing, real food photography as hero.

---

## 1. Color Tokens (Solid)

| Token | Hex | Use |
|-------|-----|-----|
| Cream White | `#FFF9F1` | App background |
| Terracotta | `#C96F4A` | Primary buttons, active states, heart |
| Sage Green | `#87977A` | Secondary accents, success, chips |
| Deep Olive | `#394B35` | Headings & body text |
| Warm Beige | `#EDE1D1` | Cards & surfaces |
| Soft Coral | `#E99A7B` | Highlights, badges |

Dark mode equivalents: bg `#2A2420`, surface `#3A322C`, text `#F3EADF`,
primary stays Terracotta `#C96F4A`.

## 2. Typography
- Font: clean sans (e.g. **Nunito / Poppins**).
- H1 24sp Bold Olive · H2 18sp Bold · Body 14sp Olive · Caption 12sp Sage.

## 3. Components
- **Cards**: radius 16dp, bg Beige, 1dp soft shadow, 4dp padding.
- **Buttons**: solid Terracotta, white text, radius 12dp. Secondary = Sage.
- **Chips (filters/categories)**: solid Beige with Olive text; active = Terracotta.
- **Icons**: emoji + simple flat line icons (no gradient fills).
- **Images**: natural food photography (Unsplash/food URLs), rounded 12–16dp.

---

## 4. Navigation (Bottom Bar — 4 tabs)
`🏠 Home` · `❤️ Saved` · `🍽️ Categories` · `👤 Profile`
(No History — Categories tab used instead.)

---

## 5. Screen Specifications

### A. Home (`🏠`)
1. Top app bar: "World Recipes" 🍲 + profile avatar.
2. Rounded search bar 🔍.
3. **Countries row** — horizontal chips with flag emojis 🇵🇰🇮🇹🇯🇵🇹🇷🇲🇽🇨🇳🇰🇷🇮🇳🇦🇫🇺🇿🇫🇷🇪🇸🇹🇭 → tap opens Country screen.
4. **Filter bar** (chips): Difficulty (Easy/Medium/Hard), Time (<15/<30/<60), Party 🎉, BBQ 🔥, Breakfast 🍳, Lunch 🍱, Dinner 🍽️.
5. **Info banner** (Terracotta card) with "View All →" button.
6. **Random Dishes** — horizontal carousel of food cards (reshuffle on refresh).

### B. Country (`🌍` on country tap)
- Header: country name + flag 🇵🇰 + banner image.
- **Category tabs** (left-to-right scroll): Breakfast, Lunch, Dinner, Healthy Diet,
  Fast Food, Sweets, Ice Cream, Lazy Foods, Street Foods, BBQ & Party, All.
- Each category = horizontally scrollable row of **≥10 dish cards**
  (photo + name + ⏱️ time + difficulty dot).
- Left swipe moves between category rows.

### C. Categories (`🍽️` nav tab)
- 3-column grid of category tiles: emoji + label + dish count.
- Tap → globally filtered recipe list for that category.

### D. Recipe Detail (tap any dish)
- Large **natural** food photo (NOT AI).
- Title + flag + ⏱️ cooking time + difficulty badge.
- ❤️ Save + 📤 Share buttons.
- **Ingredients** card (checklist).
- **Procedure** (numbered steps).
- **Tips & Tricks** 💡 card.
- **How to Make It Healthy** 🥗 card (healthier swaps).
- Optional ▶️ YouTube video link.

### E. Saved (`❤️` nav tab)
- 2-column grid of bookmarked recipes (photo, name, flag, time, filled heart).
- Persist with Room DB / DataStore.

### F. Profile / Settings (`👤` nav tab)
- Avatar 👤, username, saved count.
- **Theme section**: Light ☀️ / Dark 🌙 toggle + theme color swatches
  (Terracotta / Sage / Olive).
- Language: English 🇬🇧 / اردو 🇵🇰.
- Notifications 🔔, About ℹ️.

---

## 6. Global Filters (applied on Home/Search)
Difficulty · Time · Party · BBQ · Breakfast · Lunch · Dinner · Healthy · Street.

## 7. Design Rules (must follow)
- Solid colors only — **never use gradients**.
- Emojis + flat graphics for all icons.
- Real food photography as hero imagery.
- Consistent 16dp card radius, 8–16dp spacing grid.
- Subtle motion only (fade/slide), no heavy animation.

## 8. Mockups (in /mockups) — REAL food photography, no AI/cartoon/emoji on dishes
- `warm_home.png` — Home
- `warm_country.png` — Country categories
- `warm_recipe_detail.png` — Recipe detail
- `warm_categories.png` — Categories grid
- `warm_saved.png` — Saved
- `warm_profile_settings.png` — Profile / Theme settings

## 9. Implementation notes
- Dish images use **real internet photos** loaded via Coil `AsyncImage`.
- Seed catalog is **auto-generated = 13 countries × 12 categories × 10 dishes (≥10 each)** with real Unsplash photos.
- **TheMealDB live API** (Retrofit) layers on 100% real photos + real ingredients/steps for the 9 supported cuisines (Indian, Italian, Japanese, Chinese, Mexican, French, Spanish, Thai, Turkish) on Home Random, Country "Live" section, and Recipe Detail full lookup.
- **Room DB** persists Saved recipes across sessions.
- Solid colors only, no gradients; emojis used only as small UI labels (flags/category icons), never as dish imagery.
- See `README.md` for the full runnable Jetpack Compose project structure.
