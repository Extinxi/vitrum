<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/logo-dark.svg">
    <img src="docs/assets/logo.svg" alt="Vitrum logo: a rounded pane of glass" width="96">
  </picture>
</p>

<h1 align="center">Vitrum</h1>
<p align="center">A new look for Minecraft: clear glass menus, smaller items and a clean screen. Made for <a href="https://polyfrost.org">OneClient</a>.</p>

![The crafting table as a clear glass menu with a diamond sword being made](docs/assets/crafting.jpg)

## What it is

*Vitrum* is Latin for glass. It changes how Minecraft looks and nothing about how it plays. It has two parts that belong together:

- **A resource pack** with new pictures for the menus, buttons, hearts and hunger.
- **A small mod** for what pictures can't do: smaller menus, your real armour above the hearts, a chat without boxes and a simple F3 page.

| Enchanting | A chest | A furnace |
| --- | --- | --- |
| ![The enchanting table with a sword and three choices](docs/assets/enchanting.jpg) | ![An open chest](docs/assets/chest.jpg) | ![A furnace that is smelting iron](docs/assets/furnace.jpg) |

- **Glass you can see through.** Every table, chest and trader is one clear pane with thin white lines. The world behind it is blurred, so text stays easy to read.
- **Smaller items with room around them.** An item never touches the line around its place. The numbers are Minecraft's own, with a dark edge, and stand beside the item and not on top of it.
- **Outlines that show what goes where.** Empty places have a white outline of the item they want, and arrows are drawn with the same clear line.
- **The hearts and hunger PvP players use.** Small bright red hearts and golden apples. The empty ones are hidden, so you see at once what you have left.
- **Your real armour.** The pieces you wear stand above the hearts. An enchanted piece has its moving shine.
- **A thin blue XP bar** that goes from dark to light, with your level above it.
- **A chat that stays out of the way.** Smaller text with air between the lines, no dark boxes, and it ends before the hearts and the hotbar. The emoji picker lies on dark glass.
- **One font.** The same smooth letters in menus, chat, titles and item descriptions. Item numbers and your level keep Minecraft's own, and so do signs and names in the world.
- **Calm full screens.** Titles have a thin soft edge and the score list lies on rounded glass. When you die, **Respawn** is the one blue button.
- **A clear view.** The crosshair is one dot, the item in your hand is half its usual size, and flames stay at the bottom of the screen when you burn.
- **A calm F3 page.** Position, direction, biome and FPS first. The rest opens when you ask for it.

![While playing: a title, a score list on rounded glass, the chat, the armour, hearts and hotbar](docs/assets/playing.jpg)

![Four pieces of armour, hearts, hunger, the blue XP bar and the hotbar](docs/assets/hotbar.jpg)

![The death screen with smooth letters and a blue Respawn button](docs/assets/death.jpg)

## Set it up

You need Minecraft 26.4.1 with Fabric. Vitrum was made for and tested with [OneClient](https://polyfrost.org), a free launcher that sets up Fabric and Fabric API for you.

1. Install OneClient, make a version with Minecraft 26.4.1 and Fabric, and start it once.
2. Download `vitrum-1.1.0.jar` and `Vitrum.zip` from [Releases](https://github.com/Extinxi/vitrum/releases/latest). Don't unpack them.
3. Open that version in OneClient and press the folder button next to **Launch**. The game's folder opens.
4. Put `vitrum-1.1.0.jar` in the folder `mods`, and `Vitrum.zip` in the folder `resourcepacks`.
5. Start the game. Open **Options > Resource Packs**, move Vitrum to the right side and put it at the top.
6. Set **GUI Scale** to 3 in **Video Settings** if your screen is 1920 x 1080. The pictures are drawn for that size.

Use both files. With only the pack there is no armour row, and dark text on the glass is hard to read.

**A tidier chat (if you like):** [Chatting](https://modrinth.com/mod/chatting) is made by the people behind OneClient and works with Vitrum. It lets new messages glide in and lets you choose how long they stay. For the look in the pictures, set its background colours to fully transparent and the fade time to 6 seconds.

**Another launcher?** The same two files go in the same two folders of any Fabric setup that has [Fabric API](https://modrinth.com/mod/fabric-api). That should work, but it has not been tested.

**The sky and colours in the pictures** come from a shader that is not part of Vitrum. Vitrum works with and without shaders.

## The F3 page

![The F3 page: position, direction, biome, FPS and four headings](docs/assets/f3.jpg)

Press F3 as usual. The up and down arrows choose a heading, right opens it and left closes it. **Show everything** has all the lines of the normal page, sorted into cards. The charts from F3 + 1, 2 and 3 have the same look.

## Is it fair?

Vitrum only changes how things look. It adds no map, no zoom and no information the game hides, and it changes nothing on the server. Lower flames and smaller items do leave more of the screen free, as many popular resource packs do. If a server turns off coordinates, the game's own short F3 page is shown. Servers make their own rules about mods, so check them if you are unsure.

## Update or remove

- **Update:** delete the old `vitrum-….jar` and put the new one in, then replace `Vitrum.zip`.
- **Remove:** delete both files. Vitrum leaves one tiny file behind, `config/vitrum.txt`, which remembers what you opened on the F3 page. Your worlds are never touched.

## What has been tested

All of it in Minecraft 26.4.1 in OneClient on Windows, at 1920 x 1080 and GUI scale 3.

| Checked | How |
| --- | --- |
| Crafting table, enchanting table, chest, furnace, villager, recipe book, death screen, F3 page, titles, score list, chat, crosshair, items in the hand and flames | Opened in the game with this version and looked at in full-size pictures |
| Inventory, advancements, statistics, crafter, brewing stand, anvil, smithing table, loom, stonecutter, grindstone, cartography table, hopper, dispenser, shulker box and large chest | The same way in an earlier build, before the new font. The menus themselves have not changed since |
| Beacon, and the menu of a horse or donkey | Opened in an earlier build |
| Clicking and moving items lands on the right place in the smaller menus | Tried in the game with this version |
| Emoji picker, and hiding the interface with F1 before opening a world again | Tried in the game |
| Other GUI scales and screen sizes, macOS, Linux, other launchers, other 26.4 versions | Not tested |

## Read more

- [How it works](docs/HOW-IT-WORKS.md): what each part does, and how to build it yourself
- [Why it looks this way](docs/DESIGN-CHOICES.md): the choices and what was tried first
- [Problems and fixes](docs/TROUBLESHOOTING.md)
- [Changelog](CHANGELOG.md)

## License

Vitrum is free to use and change for yourself. You may not upload it somewhere else, sell it, or present it as your own. The code is public so you can read it and learn from it, but this is a source-available license and not an open source one. The full text is in [LICENSE.md](LICENSE.md). The font and a few altered Minecraft drawings are not covered by it, see [CREDITS.md](CREDITS.md).

If you like this look, [Spatium](https://github.com/Extinxi/spatium-zen) gives the Zen browser a similar one.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT. Vitrum is also not connected to Polyfrost or OneClient.
