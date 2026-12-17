# RiceCraft — Realistic Rice Farming & Cooking for Minecraft 26.3

**RiceCraft** brings an authentic, from-paddy-to-plate rice experience to **Minecraft 26.3** (NeoForge `26.3.0.119`, Java `25`). Scout wild marsh rice in wetlands, build flooded mud paddies with ratoon regrowth, thresh and mill your grain with a mortar and pestle, and simmer hearty rice bowls over an open flame in a water-filled Cooking Pot.

---

## Requirements & Installation

- **Minecraft:** `26.3`
- **Mod Loader:** NeoForge `26.3.0.119` or newer
- **Java:** Java `25`

### Installing
1. Install **NeoForge `26.3.0.119`** for Minecraft `26.3`.
2. Download or build `ricecraft-1.0.0.jar` and place it inside your `.minecraft/mods/` folder (and the server's `mods/` folder for multiplayer).
3. Launch the game. All mod items can also be browsed in the **RiceCraft** Creative Mode tab.

---

## 1. Finding Your First Rice

You can obtain starter rice in two ways:

### Wild Rice (World Generation)
Look for tall, pale-headed **Wild Rice** growing along muddy banks and standing in 1-block-deep shallow water in:
- **Swamp** & **Mangrove Swamp**
- **River**
- **Jungle**, **Bamboo Jungle**, & **Sparse Jungle**

Breaking Wild Rice drops:
- **2–3× Paddy Rice**
- **45% chance** of **1× Rice Panicle**

### Chest Loot
Exploring structures can also reward starter grain in:
- **Plains Village Houses**
- **Savanna Village Houses**
- **Shipwreck Supply Chests**

*(Rolls for **2–6× Paddy Rice** or **2–5× White Rice**.)*

---

## 2. Growing Rice (Flooded Paddies & Ratoon Regrowth)

Unlike wheat, rice thrives in **shallow flooded paddies**, though it can also be grown as slower dry upland rice.

### Valid Soils & How to Plant
Hold **Paddy Rice** and plant it on:
- **Flooded Paddy (Recommended):** Plant directly underwater in a **1-block-deep water source** with **open air above** on any of these soils:
  - **Mud** or **Muddy Mangrove Roots** *(fastest growth)*
  - **Clay**, **Farmland**, **Dirt**, **Grass Block**, **Coarse Dirt**, **Rooted Dirt**, or **Podzol**
- **Dry Upland Farming:** Plant on unsubmerged **Farmland** *(grows significantly slower, especially if dry)*.

> **Tip:** Flooded paddies on **Mud** grow fastest, and each adjacent waterlogged/water block around the rice gives an extra growth speed boost!

### Growth Stages (0–7)
1. **Stages 0–3 (Submerged Seedlings):** Grow inside the 1-block water layer as a single block.
2. **Stages 4–7 (Emerging Stalks & Panicles):** At stage 4, the stalk emerges into the air block above as a **2-block-tall plant**, flowering at stage 6 and ripening into heavy, drooping golden **Rice Panicles** at stage 7.
3. **Bone Meal:** Works at any stage below 7 (ensure the air block above is clear before advancing past stage 3).
4. **Light Requirement:** Needs light level **8+** to survive and **9+** to grow naturally.

### Two Ways to Harvest Mature Rice (Stage 7)
- **Ratoon Harvest (Right-Click — Recommended):**
  Right-click either half of a mature (`age 7`) rice plant to harvest the tops while keeping the paddy intact:
  - Drops **2–3× Rice Panicle** + **1–2× Rice Straw**
  - Flooded paddies yield **+1 bonus Paddy Rice**
  - Trims the plant back to **Stage 2** so the stubble regrows into a second harvest without replanting or breaking the water!
- **Full Break (Left-Click):**
  - Mature (`age 7`): Drops **2–3× Rice Panicle**, **Paddy Rice** (scales with **Fortune**), **1–2× Rice Straw**, and **50% chance** of **1× Rice Husk**.
  - Immature (`age 0–6`): Returns **1× Paddy Rice**.
  - Preserves your paddy's water source block when broken.

---

## 3. Threshing & Milling Grain

Freshly harvested **Rice Panicles** must be threshed and milled before cooking:

### Step 1: Craft a Mortar and Pestle
- **Recipe (Shaped):**
  ```text
  [   ] [   ] [ S ]
  [   ] [ C ] [   ]
  [ C ] [ C ] [ C ]
  ```
  `S` = Stick, `C` = Cobblestone *(64 durability)*

### Step 2: Process Your Harvest
1. **Threshing:** `1× Rice Panicle` *(shapeless)* → **3× Paddy Rice**
2. **Hulling (Brown Rice):**
   - `1× Mortar and Pestle` + `1× Paddy Rice` → **1× Brown Rice**
   - **Bulk Hulling:** `1× Mortar and Pestle` + `4× Paddy Rice` → **4× Brown Rice**
3. **Polishing (White Rice):**
   - `1× Mortar and Pestle` + `1× Brown Rice` → **1× White Rice**
   - **Bulk Polishing:** `1× Mortar and Pestle` + `4× Brown Rice` → **4× White Rice**

> **Tip:** Both single and bulk milling consume only **1 durability** on the Mortar and Pestle, which stays in your crafting grid until all 64 uses are spent. **Brown Rice** is heartier when steamed, while **White Rice** cooks faster and is required for Sushi Rolls and Golden Rice Bowls.

---

## 4. The Cooking Pot

The **Cooking Pot** lets you steam rice and simmer multi-ingredient meals using water and heat.

### Crafting the Cooking Pot
- **Recipe (Shaped):**
  ```text
  [ I ] [   ] [ I ]
  [ B ] [   ] [ B ]
  [ B ] [ B ] [ B ]
  ```
  `I` = Iron Ingot, `B` = Brick

### Setting Up Heat & Water
1. **Place Over a Heat Source:** The pot only cooks when placed directly above one of:
   - **Lit Campfire** or **Lit Soul Campfire**
   - **Fire** or **Soul Fire**
   - **Magma Block** or **Lava**
   - **Lit Furnace**, **Lit Smoker**, or **Lit Blast Furnace**
2. **Fill With Water (Max 3/3):**
   - Right-click the pot with a **Water Bucket** → fills to **3/3** (returns empty Bucket).
   - Right-click the pot with a **Water Bottle** → adds **+1 water** (returns Glass Bottle).
   - **Shift + Right-click** a full (`3/3`) pot with an empty **Bucket** → scoops the water back out.

### Using the Cooking Pot GUI
Right-click the pot to open its menu:
- **Left Gauge (Blue):** Current water level (`0/3` to `3/3`).
- **2×2 Grid (Top-Left):** Add **1 to 4 ingredients** in any arrangement (shapeless).
- **Bowl Slot (Bottom-Left):** Place **Bowls** here for bowl-served dishes.
- **Flame Icon:** Lights up orange when the block below is actively providing heat.
- **Progress Arrow & Output Slot:** Shows simmering progress and holds finished meals; taking finished dishes awards cooking XP.
- **Visual Cues & Containers:** Heated pots with water visibly bubble and emit steam. Crafting remainders from ingredients (such as an empty **Bucket** after using a **Milk Bucket**) are preserved automatically.
- **Hopper Automation:** Hoppers pointing into the **top** feed ingredients; **sides** feed bowls or ingredients; a hopper **below** extracts finished meals.

---

## 5. Complete Food & Recipe Guide

### Cooking Pot Meals
*(All meals stack to **16**, require a **Bowl** in the bowl slot, and return the empty **Bowl** when eaten. Recipes accepting **Raw Rice** work with either **White Rice** or **Brown Rice**.)*

| Dish | Ingredients | Water | Time | Nutrition | Saturation | Special Effect |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| **Steamed White Rice** | White Rice | 1 | 7s | 5 | 0.60 | Also used to craft Onigiri & Sushi |
| **Steamed Brown Rice** | Brown Rice | 1 | 9s | 6 | 0.80 | Also used to craft Onigiri |
| **Rice Porridge** | 2× Raw Rice | 2 | 10s | 5 | 0.70 | **Regeneration I** (4s) |
| **Chicken and Rice** | Raw Rice + Raw Chicken | 1 | 10s | 10 | 0.85 | — |
| **Chicken Curry Rice** | Raw Rice + Raw Chicken + Carrot + Potato | 1 | 13s | 13 | 0.95 | **Regeneration I** (6s) |
| **Salmon Rice Bowl** | Raw Rice + Raw Salmon + Dried Kelp | 1 | 10s | 11 | 0.85 | — |
| **Cod and Rice** | Raw Rice + Raw Cod | 1 | 9s | 9 | 0.80 | — |
| **Egg Fried Rice** | Raw Rice + Egg + Carrot | 1 | 9s | 9 | 0.80 | — |
| **Pork Rice Bowl** | Raw Rice + Raw Porkchop | 1 | 10s | 12 | 0.90 | — |
| **Beef Rice Bowl** | Raw Rice + Raw Beef | 1 | 10s | 12 | 0.90 | — |
| **Mushroom Risotto** | Raw Rice + Brown Mushroom + Red Mushroom | 2 | 11s | 11 | 0.90 | — |
| **Rice Pudding** | Raw Rice + Milk Bucket + Sugar | 1 | 10s | 8 | 0.75 | **Speed I** (10s); returns empty Bucket |
| **Golden Rice Bowl** | White Rice + Golden Carrot + Gold Nugget | 1 | 12s | 14 | 1.00 | Edible when full; **Regen I** (8s) + **Absorption I** (30s) |

*(Note: 10 nutrition = 5 full hunger drumsticks; 14 nutrition = 7 drumsticks.)*

### Hand-Formed & Grilled Rice Snacks
*(Portable foods that do not require a bowl to eat, stack to **16**, and eat faster than normal food. Crafting with **Steamed White Rice** or **Steamed Brown Rice** automatically returns the empty **Bowl** to your crafting grid!)*

| Snack | How to Craft / Cook | Yield | Nutrition | Saturation | Eat Speed |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **Onigiri** | Steamed Rice (White or Brown) + Dried Kelp *(Crafting)* | 2× | 6 | 0.65 | 1.1s |
| **Grilled Onigiri** | Cook **Onigiri** in Furnace (`10s`), Smoker (`5s`), or Campfire (`30s`) | 1× | 8 | 0.85 | 1.2s |
| **Salmon Onigiri** | Steamed Rice (White or Brown) + Cooked Salmon + Dried Kelp *(Crafting)* | 2× | 8 | 0.80 | 1.1s |
| **Sushi Roll** | Steamed White Rice + Raw Salmon + Dried Kelp *(Crafting)* | 3× | 5 | 0.70 | 0.8s |

---

## 6. Storage Blocks, Byproducts, & Animal Care

### Storage Blocks
- **Rice Straw Bale:**
  - Craft with `9× Rice Straw` in a 3×3 grid (reversible back to `9× Rice Straw`).
  - Place in any axis orientation (`X`, `Y`, `Z`).
  - **Reduces fall damage by 80%** when landed on, just like a vanilla Hay Bale!
  - Works as long-burning **furnace fuel** and high-value **compost**.
- **Rice Bag:**
  - Craft with `9× White Rice` in a 3×3 grid (reversible back to `9× White Rice`).
  - Decorative burlap storage sack; also **compostable**.

### Byproducts & Vanilla Interactions
- **Composter:** `Paddy Rice`, `Brown Rice`, `White Rice`, `Rice Husk`, `Rice Straw`, `Rice Panicle`, `Wild Rice`, `Rice Straw Bale`, and `Rice Bag` are all compostable.
- **Furnace Fuel:** `Rice Husk`, `Rice Straw`, and `Rice Straw Bale` can be burned as fuel in Furnaces, Smokers, and Blast Furnaces.
- **Animal Feeding & Breeding:**
  - **Chickens** can be bred and lured with **Paddy Rice**, **Brown Rice**, and **White Rice**.
  - **Parrots** can be tamed and fed with **Paddy Rice**.

---

## Quick Progression Summary

```text
Wild Rice (Swamp / River / Jungle) ──► Paddy Rice
                                          │
                                          ▼  Plant in 1-block flooded Mud/Farmland
                                    Growing Rice (Stages 0–7)
                                          │
                                          ▼  Right-click at Stage 7 (Ratoon Regrowth!)
                                    Rice Panicle ──► 3× Paddy Rice
                                          │
                                          ▼  + Mortar & Pestle
                                     Brown Rice  ──►  White Rice
                                          │                │
                                          ▼                ▼
                              Cooking Pot (Water + Heat + Chicken/Fish/Meat/Egg)
                                          │
                                          ▼
                   Steamed Rice ──► Onigiri / Sushi / Grilled Onigiri
                   & 10 Hearty Rice Bowls (Chicken, Curry, Salmon, Cod, Risotto, etc.)
```

---

## Building From Source (Developers)

```bash
# Compile, package JAR (build/libs/ricecraft-1.0.0.jar), and run JUnit + EphemeralServer tests
./gradlew build

# Launch Minecraft 26.3 client with RiceCraft loaded
./gradlew runClient

# Launch dedicated server
./gradlew runServer
```
