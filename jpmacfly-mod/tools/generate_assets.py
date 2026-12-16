#!/usr/bin/env python3
"""Generates every texture, model, lang file, structure (.nbt) and data-pack JSON for the mod.
Run:  python3 tools/generate_assets.py .   (from the project root)"""
import os, sys, json, struct, zlib, gzip, math

ROOT = sys.argv[1] if len(sys.argv) > 1 else '.'
RES = os.path.join(ROOT, 'src/main/resources')
A = os.path.join(RES, 'assets/jpmacfly')
D = os.path.join(RES, 'data/jpmacfly')

def W(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        f.write(text)

def J(path, obj):
    W(path, json.dumps(obj, ensure_ascii=False, indent=2))

# ------------------------------------------------------------------ PNG
def hexc(c):
    if isinstance(c, tuple):
        return c if len(c) == 4 else c + (255,)
    c = c.lstrip('#')
    return (int(c[0:2], 16), int(c[2:4], 16), int(c[4:6], 16), 255)

def shade(c, f):
    r, g, b, a = hexc(c)
    return (min(255, int(r * f)), min(255, int(g * f)), min(255, int(b * f)), a)

class Img:
    def __init__(s, w=16, h=16):
        s.w, s.h = w, h
        s.p = [(0, 0, 0, 0)] * (w * h)
    def set(s, x, y, c):
        if 0 <= x < s.w and 0 <= y < s.h:
            s.p[y * s.w + x] = hexc(c)
    def rect(s, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                s.set(x, y, c)
    def outline(s, c):
        c = hexc(c); src = list(s.p)
        for y in range(s.h):
            for x in range(s.w):
                if src[y * s.w + x][3] == 0:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        nx, ny = x + dx, y + dy
                        if 0 <= nx < s.w and 0 <= ny < s.h and src[ny * s.w + nx][3] > 0:
                            s.p[y * s.w + x] = c
    def save(s, path):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        raw = b''.join(b'\x00' + b''.join(bytes(s.p[y * s.w + x]) for x in range(s.w)) for y in range(s.h))
        def chunk(t, d):
            return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
        png = (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', s.w, s.h, 8, 6, 0, 0, 0))
               + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))
        with open(path, 'wb') as f:
            f.write(png)

def frange(a, b, step):
    x = a
    while x <= b:
        yield x
        x += step

# ------------------------------------------------------------------ item textures
TI = os.path.join(A, 'textures/item')

# Espada Super Legal
i = Img()
for k in range(1, 9):
    i.set(5 + k, 10 - k, '#38BDF8'); i.set(6 + k, 10 - k, '#E0F7FF')
for j in range(-2, 3):
    i.set(5 + j, 10 + j, '#FBBF24')
i.set(4, 11, '#92400E'); i.set(3, 12, '#92400E'); i.set(2, 13, '#F43F5E')
i.outline('#1E293B')
for (x, y) in [(12, 0), (15, 3), (9, 3)]:
    i.set(x, y, '#FEF08A')
i.save(os.path.join(TI, 'super_sword.png'))

# Camera
i = Img()
i.rect(2, 5, 13, 12, '#475569'); i.rect(2, 5, 13, 6, '#64748B')
i.rect(4, 3, 6, 4, '#EF4444'); i.rect(9, 3, 12, 4, '#FDE047')
for y in range(16):
    for x in range(16):
        d = math.hypot(x + 0.5 - 8, y + 0.5 - 9)
        if d <= 3.2:
            i.set(x, y, '#0F172A' if d > 2.4 else '#0EA5E9')
i.set(7, 8, '#E0F2FE'); i.set(12, 7, '#EF4444'); i.set(3, 7, '#22C55E')
i.outline('#0F172A')
i.save(os.path.join(TI, 'camera.png'))

# Biscoito Turbo
i = Img()
for y in range(16):
    for x in range(16):
        d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
        if d <= 6.6:
            i.set(x, y, '#E0A458' if d <= 5.4 else '#C27C32')
for (x, y) in [(5, 5), (10, 4), (11, 9), (5, 10), (8, 11), (4, 8)]:
    i.set(x, y, '#5B3410'); i.set(x + 1, y, '#5B3410')
for (x, y) in [(9, 3), (8, 4), (7, 5), (8, 5), (7, 6), (6, 7), (7, 7), (5, 8), (6, 9)]:
    i.set(x, y, '#38BDF8')
i.outline('#5B3410')
i.save(os.path.join(TI, 'turbo_cookie.png'))

# Spawn egg
i = Img()
for y in range(16):
    for x in range(16):
        dx, dy = (x + 0.5 - 8) / 5.8, (y + 0.5 - 8.2) / 7.2
        if dx * dx + dy * dy <= 1:
            i.set(x, y, '#3B82F6' if y < 9 else '#34467F')
for (x, y) in [(6, 5), (9, 7), (7, 3)]:
    i.set(x, y, '#BFDBFE'); i.set(x + 1, y, '#BFDBFE')
for (x, y) in [(6, 11), (9, 12), (8, 10)]:
    i.set(x, y, '#6F86C9')
i.outline('#1E293B')
i.save(os.path.join(TI, 'macfly_spawn_egg.png'))

# Compass: 32 frames
def compass(k):
    im = Img(); th = math.radians(k * 360 / 32)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if d <= 7.6:
                im.set(x, y, '#FBBF24' if d > 5.6 else '#1E2A6B')
    im.outline('#7C4A03')
    for (x, y) in [(1, 2), (14, 3), (2, 14), (14, 13)]:
        im.set(x, y, '#FEF08A')
    for t in frange(-2.4, 5.4, 0.2):
        px = 8 + t * math.sin(th) - 0.001
        py = 8 - t * math.cos(th) - 0.001
        im.set(math.floor(px), math.floor(py), '#EF4444' if t > 1.4 else '#F8FAFC')
    return im
for k in range(32):
    compass(k).save(os.path.join(TI, 'studio_compass_%02d.png' % k))

# Trophy block texture
i = Img()
i.rect(0, 0, 15, 15, '#FACC15')
i.rect(3, 0, 4, 15, '#FDE68A'); i.rect(11, 0, 13, 15, '#CA8A04')
for x in range(16):
    i.set(x, 0, '#A16207'); i.set(x, 15, '#A16207')
for y in range(16):
    i.set(0, y, '#A16207'); i.set(15, y, '#A16207')
for (x, y) in [(8, 5), (7, 6), (8, 6), (9, 6), (8, 7)]:
    i.set(x, y, '#FFFFFF')
i.save(os.path.join(A, 'textures/block/trophy.png'))

# ------------------------------------------------------------------ entity skins (64x64)
def box(img, u, v, w, h, d, fn):
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h),
             'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    for name, (x0, y0, fw, fh) in faces.items():
        for yy in range(fh):
            for xx in range(fw):
                img.set(x0 + xx, y0 + yy, fn(name, xx, yy, fw, fh))

SKIN, HAIR, SHIRT, JEANS, SHOE = '#F1C27D', '#5A3A1E', '#3B82F6', '#34467F', '#F8FAFC'

def macfly_skin():
    im = Img(64, 64)
    def head(f, x, y, w, h):
        if f in ('top', 'back'): return HAIR
        if f in ('right', 'left'): return HAIR if y < 3 else SKIN
        if f == 'bottom': return SKIN
        if y < 2: return HAIR
        if (x, y) in ((1, 4), (6, 4)): return '#FFFFFF'
        if (x, y) in ((2, 4), (5, 4)): return '#1D4ED8'
        if (x, y) in ((1, 5), (6, 5)): return '#F59E9E'
        if (x, y) in ((2, 6), (5, 6)): return '#B45309'
        if (x, y) in ((3, 7), (4, 7)): return '#B45309'
        return SKIN
    def body(f, x, y, w, h):
        if f == 'front' and 3 <= x <= 4 and 3 <= y <= 4: return '#FDE047'
        if y == h - 1 and f not in ('top', 'bottom'): return '#1E293B'
        return SHIRT if (x + y) % 5 else shade(SHIRT, 0.93)
    def arm(f, x, y, w, h):
        if f == 'bottom': return SKIN
        if f == 'top': return SHIRT
        return SKIN if y >= 9 else SHIRT
    def leg(f, x, y, w, h):
        if f == 'top': return JEANS
        if f == 'bottom': return '#CBD5E1'
        return SHOE if y >= 10 else (JEANS if (x + y) % 4 else shade(JEANS, 1.15))
    box(im, 0, 0, 8, 8, 8, head); box(im, 16, 16, 8, 12, 4, body)
    box(im, 40, 16, 4, 12, 4, arm); box(im, 32, 48, 4, 12, 4, arm)
    box(im, 0, 16, 4, 12, 4, leg); box(im, 16, 48, 4, 12, 4, leg)
    return im
macfly_skin().save(os.path.join(A, 'textures/entity/macfly.png'))

def robot_skin():
    im = Img(64, 64)
    def edge(fn):
        def g(f, x, y, w, h):
            c = fn(f, x, y, w, h)
            return shade(c, 0.78) if (x in (0, w - 1) or y in (0, h - 1)) else c
        return g
    def head(f, x, y, w, h):
        if f == 'top': return '#FACC15' if (x, y) not in ((3, 3), (4, 4)) else '#EF4444'
        if f == 'front':
            if (x, y) in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4)): return '#FFFFFF'
            if (x, y) in ((2, 4), (5, 4)): return '#111827'
            if y == 6 and 2 <= x <= 5: return '#111827' if x % 2 == 0 else '#F87171'
            return '#F97316'
        return '#F97316'
    def body(f, x, y, w, h):
        if f == 'front':
            if (x, y) in ((2, 3), (3, 3)): return '#EF4444'
            if (x, y) in ((4, 3), (5, 3)): return '#22C55E'
            if (x, y) in ((2, 5), (3, 5)): return '#FACC15'
            if (x, y) in ((4, 5), (5, 5)): return '#38BDF8'
        return '#8B5CF6'
    def arm(f, x, y, w, h):
        return '#FACC15' if y >= 9 else '#22C55E'
    def leg(f, x, y, w, h):
        return '#F97316' if y >= 10 else '#06B6D4'
    box(im, 0, 0, 8, 8, 8, edge(head)); box(im, 16, 16, 8, 12, 4, edge(body))
    box(im, 40, 16, 4, 12, 4, edge(arm)); box(im, 32, 48, 4, 12, 4, edge(arm))
    box(im, 0, 16, 4, 12, 4, edge(leg)); box(im, 16, 48, 4, 12, 4, edge(leg))
    return im
robot_skin().save(os.path.join(A, 'textures/entity/robo_bagunceiro.png'))

# ------------------------------------------------------------------ models / blockstates
MI = os.path.join(A, 'models/item')
J(os.path.join(MI, 'super_sword.json'), {"parent": "minecraft:item/handheld", "textures": {"layer0": "jpmacfly:item/super_sword"}})
J(os.path.join(MI, 'camera.json'), {"parent": "minecraft:item/generated", "textures": {"layer0": "jpmacfly:item/camera"}})
J(os.path.join(MI, 'turbo_cookie.json'), {"parent": "minecraft:item/generated", "textures": {"layer0": "jpmacfly:item/turbo_cookie"}})
J(os.path.join(MI, 'macfly_spawn_egg.json'), {"parent": "minecraft:item/generated", "textures": {"layer0": "jpmacfly:item/macfly_spawn_egg"}})
J(os.path.join(MI, 'trophy.json'), {"parent": "jpmacfly:block/trophy"})
overrides = [{"predicate": {"angle": 0.0}, "model": "jpmacfly:item/studio_compass_00"}]
for k in range(1, 32):
    overrides.append({"predicate": {"angle": (k - 0.5) / 32}, "model": "jpmacfly:item/studio_compass_%02d" % k})
overrides.append({"predicate": {"angle": 31.5 / 32}, "model": "jpmacfly:item/studio_compass_00"})
J(os.path.join(MI, 'studio_compass.json'), {"parent": "minecraft:item/generated",
   "textures": {"layer0": "jpmacfly:item/studio_compass_00"}, "overrides": overrides})
for k in range(32):
    J(os.path.join(MI, 'studio_compass_%02d.json' % k), {"parent": "minecraft:item/generated",
       "textures": {"layer0": "jpmacfly:item/studio_compass_%02d" % k}})

def cube(f, t):
    face = {"texture": "#t"}
    return {"from": f, "to": t, "faces": {s: dict(face) for s in ("down", "up", "north", "south", "west", "east")}}
J(os.path.join(A, 'models/block/trophy.json'), {
    "parent": "minecraft:block/block",
    "textures": {"t": "jpmacfly:block/trophy", "particle": "jpmacfly:block/trophy"},
    "elements": [cube([4, 0, 4], [12, 2, 12]), cube([7, 2, 7], [9, 6, 9]), cube([5, 6, 5], [11, 8, 11]),
                 cube([4, 8, 4], [12, 13, 12]), cube([2, 8, 7], [4, 12, 9]), cube([12, 8, 7], [14, 12, 9])]})
J(os.path.join(A, 'blockstates/trophy.json'), {"variants": {"": {"model": "jpmacfly:block/trophy"}}})

# ------------------------------------------------------------------ language (pt_br + fallback en_us, both Brazilian Portuguese)
L = {
 "itemGroup.jpmacfly": "Aventuras do JP e Macfly",
 "item.jpmacfly.super_sword": "Espada Super Legal do JP",
 "item.jpmacfly.camera": "Câmera de Gravação do Canal",
 "item.jpmacfly.turbo_cookie": "Biscoito Turbo do Macfly",
 "item.jpmacfly.studio_compass": "Bússola do Estúdio do JP",
 "item.jpmacfly.super_cape": "Capa de Super Aventureiro",
 "item.jpmacfly.macfly_spawn_egg": "Ovo de Macfly",
 "block.jpmacfly.trophy": "Troféu de Ouro do JP e Macfly",
 "entity.jpmacfly.macfly": "Macfly",
 "entity.jpmacfly.robo_bagunceiro": "Robô Bagunceiro",
 "tooltip.jpmacfly.super_sword": "Corre rápido, pula alto e faz estrelinhas!",
 "tooltip.jpmacfly.camera": "Clique com o botão direito para brilhar!",
 "tooltip.jpmacfly.compass": "Clique com o botão direito para achar o Estúdio do JP!",
 "message.jpmacfly.hello": "Oi! Eu sou o Macfly! Me dá um biscoito ou uma maçã para ficarmos amigos!",
 "message.jpmacfly.befriend": "Oba! Agora somos melhores amigos! Clique em mim para começar as missões!",
 "message.jpmacfly.q1": "Missão 1: Estou com fome! Me traz 3 Maçãs ou Biscoitos?",
 "message.jpmacfly.q2": "Missão 2: Precisamos gravar um vídeo! Me traz 1 Tocha e 1 Bloco de Vidro!",
 "message.jpmacfly.q3": "Missão 3: Vamos achar um tesouro brilhante! Me traz 3 Barras de Ouro ou 1 Diamante!",
 "message.jpmacfly.q4": "Missão 4: Aperte o botão direito com os fogos na mão para fazer festa no céu!",
 "message.jpmacfly.q5": "Missão 5: O Robô Bagunceiro apareceu! Vamos derrotar ele juntos!",
 "message.jpmacfly.done1": "Nham nham! Que delícia! Toma a Espada Super Legal do JP!",
 "message.jpmacfly.done2": "Uhuu! Agora podemos gravar! Toma a Câmera de Gravação do Canal!",
 "message.jpmacfly.done3": "Uau, que tesouro brilhante! Toma 5 Biscoitos Turbo e a Bússola do Estúdio do JP!",
 "message.jpmacfly.done4": "Que festa linda no céu! Toma a Capa de Super Aventureiro!",
 "message.jpmacfly.robot_alive": "O Robô Bagunceiro está por perto! Vamos derrotar ele!",
 "message.jpmacfly.robot_back": "O Robô Bagunceiro voltou! Vamos pegar ele juntos!",
 "message.jpmacfly.robot_defeated": "Você derrotou o Robô Bagunceiro! Fale com o Macfly!",
 "message.jpmacfly.finale": "Parabéns, super herói! Você terminou a aventura! Toma o Troféu de Ouro do JP e Macfly!",
 "message.jpmacfly.mini": "Missão extra: me traz uma flor ou um peixe e eu te dou um presente surpresa!",
 "message.jpmacfly.treat": "Obrigado! Aqui está um presente surpresa para você!",
 "message.jpmacfly.camera": "Clique! Que foto linda! Você está brilhando!",
 "message.jpmacfly.compass_found": "Achei o Estúdio do JP! Siga a seta!",
 "message.jpmacfly.compass_none": "Ainda não achei o Estúdio... Explore mais por perto!",
}
J(os.path.join(A, 'lang/pt_br.json'), L)
J(os.path.join(A, 'lang/en_us.json'), L)

# ------------------------------------------------------------------ data: loot, tags, worldgen, biome modifier
def count(lo, hi):
    return [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
def pool(item, lo, hi):
    return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": count(lo, hi)}]}

J(os.path.join(D, 'loot_tables/entities/robo_bagunceiro.json'),
  {"type": "minecraft:entity", "pools": [pool("minecraft:diamond", 2, 4), pool("minecraft:emerald", 3, 6)]})
J(os.path.join(D, 'loot_tables/chests/studio.json'), {"type": "minecraft:chest", "pools": [
  pool("jpmacfly:turbo_cookie", 3, 5), pool("minecraft:golden_apple", 2, 4),
  pool("jpmacfly:macfly_spawn_egg", 1, 1), pool("minecraft:cookie", 4, 8)]})
J(os.path.join(D, 'loot_tables/blocks/trophy.json'), {"type": "minecraft:block", "pools": [
  {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "jpmacfly:trophy"}],
   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

J(os.path.join(D, 'tags/worldgen/biome/has_studio.json'), {"values": [
  "minecraft:plains", "minecraft:sunflower_plains", "minecraft:meadow", "minecraft:forest",
  "minecraft:flower_forest", "minecraft:birch_forest"]})
J(os.path.join(D, 'tags/worldgen/structure/studio.json'), {"values": ["jpmacfly:studio"]})
J(os.path.join(D, 'worldgen/template_pool/studio.json'), {"fallback": "minecraft:empty", "elements": [
  {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": "jpmacfly:studio",
                            "processors": "minecraft:empty", "projection": "rigid"}}]})
J(os.path.join(D, 'worldgen/structure/studio.json'), {
  "type": "minecraft:jigsaw", "biomes": "#jpmacfly:has_studio", "step": "surface_structures",
  "spawn_overrides": {}, "terrain_adaptation": "beard_thin", "start_pool": "jpmacfly:studio", "size": 1,
  "max_distance_from_center": 80, "use_expansion_hack": False, "start_height": {"absolute": 0},
  "project_start_to_heightmap": "WORLD_SURFACE_WG"})
J(os.path.join(D, 'worldgen/structure_set/studio.json'), {
  "structures": [{"structure": "jpmacfly:studio", "weight": 1}],
  "placement": {"type": "minecraft:random_spread", "spacing": 20, "separation": 8, "salt": 1947231}})
J(os.path.join(D, '../../data/forge/biome_modifier/placeholder_do_not_use.json') if False else os.path.join(D, 'forge/biome_modifier/macfly_spawns.json'), {
  "type": "forge:add_spawns",
  "biomes": ["minecraft:plains", "minecraft:sunflower_plains", "minecraft:meadow", "minecraft:savanna",
             "minecraft:taiga", "minecraft:snowy_plains", "minecraft:desert", "minecraft:forest"],
  "spawners": {"type": "jpmacfly:macfly", "weight": 4, "minCount": 1, "maxCount": 1}})

# ------------------------------------------------------------------ structure: Estúdio do JP (.nbt)
ID = {'end': 0, 'byte': 1, 'int': 3, 'string': 8, 'list': 9, 'compound': 10}
def nstr(s):
    b = s.encode('utf-8'); return struct.pack('>H', len(b)) + b
def payload(t, v):
    if t == 'int': return struct.pack('>i', v)
    if t == 'string': return nstr(v)
    if t == 'list':
        et, items = v
        return struct.pack('>b', ID[et]) + struct.pack('>i', len(items)) + b''.join(payload(et, x) for x in items)
    if t == 'compound':
        return b''.join(struct.pack('>b', ID[tt]) + nstr(n) + payload(tt, vv) for n, (tt, vv) in v.items()) + b'\x00'
    raise ValueError(t)

SX, SY, SZ = 11, 8, 11
B = {}
def put(x, y, z, name, props=None, nbt=None):
    B[(x, y, z)] = (name, props, nbt)
for x in range(SX):
    for z in range(SZ):
        put(x, 0, z, 'minecraft:white_concrete' if (x + z) % 2 == 0 else 'minecraft:light_blue_concrete')
        for y in range(1, 4):
            put(x, y, z, 'minecraft:air')
        put(x, 4, z, 'minecraft:purple_concrete')
for y in range(1, 4):
    for x in range(SX):
        for z in range(SZ):
            if x in (0, SX - 1) or z in (0, SZ - 1):
                if x in (0, SX - 1) and z in (0, SZ - 1): c = 'red_concrete'
                elif x == 0: c = 'lime_concrete'
                elif x == SX - 1: c = 'orange_concrete'
                elif z == 0: c = 'yellow_concrete'
                else: c = 'pink_concrete'
                if y == 2 and ((z in (0, SZ - 1) and x in (2, 8)) or (x in (0, SX - 1) and z in (3, 7))):
                    c = 'light_blue_stained_glass'
                put(x, y, z, 'minecraft:' + c)
put(5, 1, 0, 'minecraft:air'); put(5, 2, 0, 'minecraft:air'); put(5, 3, 0, 'minecraft:purple_concrete')
for (x, z) in ((3, 3), (7, 3), (3, 7), (7, 7), (5, 5)):
    put(x, 4, z, 'minecraft:sea_lantern')
for x in range(1, 10):
    for z in range(1, 10):
        put(x, 5, z, 'minecraft:yellow_concrete')
for x in range(3, 8):
    for z in range(3, 8):
        put(x, 6, z, 'minecraft:orange_concrete')
for x in range(4, 7):
    for z in range(4, 7):
        put(x, 7, z, 'minecraft:red_concrete')
put(5, 7, 5, 'minecraft:glowstone')
for x in range(3, 8):
    for z in range(3, 8):
        put(x, 1, z, 'minecraft:light_blue_carpet')
put(1, 1, 1, 'minecraft:jukebox'); put(2, 1, 1, 'minecraft:note_block')
put(9, 1, 1, 'minecraft:crafting_table'); put(1, 1, 9, 'minecraft:cake'); put(8, 1, 9, 'minecraft:potted_poppy')
put(5, 1, 9, 'minecraft:chest', {'facing': 'north', 'type': 'single', 'waterlogged': 'false'},
    {'id': ('string', 'minecraft:chest'), 'LootTable': ('string', 'jpmacfly:chests/studio')})

palette, pidx = [], {}
for (name, props, nbt) in B.values():
    k = (name, tuple(sorted(props.items())) if props else None)
    if k not in pidx:
        pidx[k] = len(palette)
        entry = {'Name': ('string', name)}
        if props:
            entry['Properties'] = ('compound', {a: ('string', b) for a, b in props.items()})
        palette.append(entry)
blocks = []
for (x, y, z), (name, props, nbt) in sorted(B.items()):
    k = (name, tuple(sorted(props.items())) if props else None)
    e = {'pos': ('list', ('int', [x, y, z])), 'state': ('int', pidx[k])}
    if nbt:
        e['nbt'] = ('compound', nbt)
    blocks.append(e)
root = {
    'DataVersion': ('int', 3465),
    'size': ('list', ('int', [SX, SY, SZ])),
    'palette': ('list', ('compound', palette)),
    'blocks': ('list', ('compound', blocks)),
    'entities': ('list', ('end', [])),
}
data = b'\x0a' + nstr('') + payload('compound', root)
os.makedirs(os.path.join(D, 'structures'), exist_ok=True)
with gzip.open(os.path.join(D, 'structures/studio.nbt'), 'wb') as f:
    f.write(data)
print('assets generated; structure blocks:', len(blocks), 'palette:', len(palette))
