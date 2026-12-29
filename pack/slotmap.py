"""Where the game puts every item in every menu (Minecraft 26.4.1). slots.json was read from the game's own menus; the lines below cover the ones that need a player."""
import json, os
M = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'slots.json')))
main = [(8 + 18 * i, 84 + 18 * j) for j in range(3) for i in range(9)] + [(8 + 18 * i, 142) for i in range(9)]
F = {'furnace': 'furnace', 'blast_furnace': 'furnace', 'smoker': 'furnace', 'brewing_stand': '', 'enchanting_table': '', 'loom': '', 'smithing': '', 'stonecutter': ''}
P = {'furnace': [(56, 17), (56, 53), (116, 35)], 'brewing_stand': [(56, 51), (79, 58), (102, 51), (79, 17), (17, 17)], 'enchanting_table': [(15, 47), (35, 47)], 'loom': [(13, 26), (33, 26), (23, 45), (143, 57)], 'smithing': [(8, 48), (26, 48), (44, 48), (98, 48)], 'stonecutter': [(20, 33), (143, 33)]}
SL = {n: ([tuple(s) for s in M[m][0]], [tuple(s) for s in M[m][1]]) for n, m in {'anvil': 'anvil', 'beacon': 'beacon', 'crafter': 'crafter_3x3', 'crafting_table': 'crafting', 'dispenser': 'generic_3x3', 'generic_54': 'generic_9x6', 'grindstone': 'grindstone', 'hopper': 'hopper', 'shulker_box': 'shulker_box', 'villager': 'merchant', 'cartography_table': 'cartography_table'}.items()}
for n, m in F.items(): SL[n] = (P[m or n], main)
SL['inventory'] = ([(98, 18), (116, 18), (98, 36), (116, 36), (154, 28), (8, 8), (8, 26), (8, 44), (8, 62), (77, 62)], main)
