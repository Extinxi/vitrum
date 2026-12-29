# How it works

Vitrum is a resource pack and a mod. The pack holds pictures, and the mod changes how a few things are drawn. Both only run on your own computer.

## The resource pack

`pack/make.py` draws every picture with code. It reads the game's own menus to find each place, arrow and button, and draws a glass version in the same spot. That is why items still land where they should.

| File | What it draws |
| --- | --- |
| `pack/make.py` | Buttons, sliders, text fields and boxes, and it writes `Vitrum.zip` |
| `pack/menus.py` | The panes behind the menus, the hotbar and the thin bars |
| `pack/items.py` | Frames around the places, arrows, outlines, and the finer pictures for the smaller menus |
| `pack/symbols.py` | Hearts, hunger and air bubbles |
| `pack/slotmap.py`, `pack/slots.json` | Where the item places are in each menu |

The pictures are three times as detailed as the game's. At GUI scale 3 one pixel in the picture is one pixel on the screen, which keeps the thin lines sharp.

## The mod

The mod uses Fabric's mixins: small additions to the game's own drawing code. They are in `mod/src/vitrum/mixin`.

| Part | What it does |
| --- | --- |
| `Small`, `SmallScreenMixin`, `SmallDrawMixin`, `SmallMouseMixin` | Draw menus with items one GUI size smaller, and make the mouse point at the right place in them. At GUI scale 1 and 2 menus keep their size |
| `SlotMixin`, `CountMixin`, `AtlasMixin` | Items at 87.5 percent in their place, numbers beside them, and smooth scaling |
| `Lower` and the mixins that start with `Tall` | Make menus 6 pixels taller, so the headings have the same space above and below |
| `ChestMixin` | The frame around the places in a chest, which can have one to six rows |
| `BookMixin`, `BannerMixin` | Place the enchanting book and the loom's banner correctly in the smaller menu |
| `TitleMixin` | Dark text becomes white with a shadow, so it can be read on glass |
| `TextMixin`, `FontMixin`, `ShadowMixin` | One smooth font in the whole interface, drawn sharp at the size it is shown, with a thinner and darker shadow |
| `WorldMixin`, `WorldDrawMixin` | Keep Minecraft's letters on signs and names while the world is drawn |
| `DeathMixin`, `ButtonMixin`, `ListMixin`, `AdvancementMixin` | The full screens: the blue button, dark glass behind the statistics and cleaner lines between advancements |
| `ScreenMixin` | Blurs the world behind a menu |
| `ChatMixin`, `ChatFillMixin`, `ChatTagMixin`, `ChatLiftMixin`, `ChatSizeMixin`, `WrapMixin` | A smaller chat without boxes, with more air and straight lines. Messages move up while a list is open, so nothing overlaps |
| `Bars`, `HudMixin`, `XpMixin`, `LevelMixin` | The armour you wear, the XP bar, your level, the score list and the big titles |
| `Glass` | Rounded glass behind things the game draws as hard boxes |
| `HandMixin`, `FireMixin` | Smaller items in your hand, and lower flames when you burn |
| `HiddenMixin` | F1 hides the interface only until you leave the world, so the next one never looks broken |
| `Page`, `Cards`, `Charts`, `Ui`, `OverlayMixin`, `MouseMixin` | The F3 page and its charts |

The font works at the last step before text is drawn. By then the mod knows how large the letters will be on the screen, and picks a version of the font made for that size. That keeps small text sharp and big titles smooth.

The armour row draws your real items. That is why a piece with an enchantment has the moving shine and other kinds of armour look right too.

The F3 page asks the game for the same lines the normal page shows. If another mod's line fails, that line is left out and the game goes on.

## Build it yourself

You need Python 3 with [Pillow](https://pypi.org/project/pillow/), and OneClient with Minecraft 26.4.1 started at least once. There is no Gradle: the script uses the Java kit and the game files OneClient has already downloaded.

```
pip install pillow
python mod/build.py
python pack/make.py path/to/26.4.1-0.20.1.jar
```

`mod/build.py` makes `vitrum-1.1.0.jar`. On Windows it finds OneClient by itself. Otherwise, add the path to OneClient's `metadata` folder. The jar for `make.py` is in `metadata/versions/26.4.1-0.20.1`, and the result is `Vitrum.zip`.

## When Minecraft updates

The mod names exact parts of the game's code, so a new version can stop it from starting. The pack is less fragile, but new menus will have the old look until they are drawn.
